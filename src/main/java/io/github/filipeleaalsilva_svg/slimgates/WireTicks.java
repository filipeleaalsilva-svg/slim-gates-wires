package io.github.filipeleaalsilva_svg.slimgates;

import com.google.common.collect.HashMultimap;
import io.github.filipeleaalsilva_svg.slimgates.Connections.Node;
import io.github.filipeleaalsilva_svg.slimgates.WireSignal.Mode;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;
import java.util.*;
@Mod.EventBusSubscriber(modid = SlimGates.ID)
public final class WireTicks {
    private static final boolean DEBUG_ROUNDS = Boolean.getBoolean("slimgates.debug");
    private static long rounds, signals, notifications, totalNs;

    static String stats() {
        return "rounds=" + rounds + " signals=" + signals + " external=" + notifications
                + " elapsedNs=" + totalNs + " debug=" + DEBUG_ROUNDS;
    }

    private static final Map<World, PartScheduler> deadlines = new IdentityHashMap<>();

    static void schedule(World world, BlockPos pos, EnumFacing face, FacePart part) {
        PartScheduler queue = deadlines.get(world);
        if (queue == null) {
            if (part == null || part.deadline() < 0) return;
            queue = new PartScheduler();
            deadlines.put(world, queue);
        }
        queue.schedule(pos, face, part);
        if (queue.isEmpty()) deadlines.remove(world);
    }

    private static final Map<World, WireTicks> pending = new IdentityHashMap<>();
    // Dust can stay at 15 from our own output when its independent source disappears.
    // Observe only the dust actually sampled by a loaded wire, even when POWER stays equal.
    private static final Map<World, DustWatch> watches = new IdentityHashMap<>();

    private static final class DustWatch {
        final HashMultimap<BlockPos, BlockPos> byDust = HashMultimap.create();
        final HashMultimap<BlockPos, BlockPos> byWire = HashMultimap.create();
    }

    static void watch(World world, BlockPos wire, BlockPos dust) {
        DustWatch watch = watches.computeIfAbsent(world, w -> new DustWatch());
        watch.byDust.put(dust, wire);
        watch.byWire.put(wire, dust);
    }

    static void forget(World world, BlockPos wire) {
        DustWatch watch = watches.get(world);
        if (watch == null) return;
        for (BlockPos dust : watch.byWire.removeAll(wire)) watch.byDust.remove(dust, wire);
        if (watch.byDust.isEmpty()) watches.remove(world);
    }

    @SubscribeEvent
    public static void neighborNotify(BlockEvent.NeighborNotifyEvent event) {
        World world = event.getWorld();
        if (world.isRemote) return;
        DustWatch watch = watches.get(world);
        if (watch == null) return;
        WireWorld view = new WireWorld(world);
        for (EnumFacing side : event.getNotifiedSides()) {
            for (BlockPos pos : watch.byDust.get(event.getPos().offset(side))) {
                FaceTile tile = view.tile(pos);
                if (tile != null) enqueue(world, pos, tile.snapshot(), false);
            }
        }
    }

    private final Map<BlockPos, FaceSnapshot> before = new LinkedHashMap<>();
    private final Map<BlockPos, Integer> notifySides = new LinkedHashMap<>();

    static void orientationChanged(World world, BlockPos pos, EnumFacing face) {
        int mask = 63 ^ (3 << (face.getIndex() & ~1));
        pending.computeIfAbsent(world, w -> new WireTicks()).notifySides.merge(pos, mask, (a, b) -> a | b);
    }

    static void counterChanged(World world, BlockPos pos, EnumFacing face, int rotation) {
        int front = FaceRules.tangent(face.getIndex(), FaceRules.absolute(0,rotation));
        pending.get(world).notifySides.merge(pos, 3 << (front & ~1), (a,b) -> a | b);
    }

    private final Set<BlockPos> forced = new HashSet<>();

    static void enqueue(World world, BlockPos pos, FaceSnapshot snapshot, boolean force) {
        WireTicks batch = pending.computeIfAbsent(world, w -> new WireTicks());
        batch.before.putIfAbsent(pos.toImmutable(), snapshot);
        if (force) batch.forced.add(pos.toImmutable());
    }

    @SubscribeEvent
    public static void unload(WorldEvent.Unload event) {
        if (event.getWorld().isRemote) return;
        pending.remove(event.getWorld());
        watches.remove(event.getWorld());
        deadlines.remove(event.getWorld());
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote || event.phase != TickEvent.Phase.END) return;
        PartScheduler queue = deadlines.get(event.world);
        if (queue != null) {
            WireWorld view = new WireWorld(event.world);
            queue.runDue(event.world.getTotalWorldTime(), n -> view.part(n.pos(), n.face()),
                    (n, part) -> view.tile(n.pos()).expire(n.face(), part));
            if (queue.isEmpty()) deadlines.remove(event.world, queue);
        }
        // Detach first. Callbacks during delivery belong to the next tick.
        WireTicks batch = pending.remove(event.world);
        if (batch == null) return;
        WireTicks rest = drain(batch, current -> {
            current.flush(event.world);
            return current.immediate;
        });
        if (rest != null) {
            // Reentrant changes already waiting for next tick must keep their earlier snapshots.
            WireTicks next = pending.computeIfAbsent(event.world, w -> new WireTicks());
            rest.before.forEach(next.before::putIfAbsent);
            LogManager.getLogger(SlimGates.ID).warn(
                    "dim={} immediate contact limit {} reached, deferring {} positions",
                    event.world.provider.getDimension(), MAX_ROUNDS, rest.before.size());
        }
    }

    static final int MAX_ROUNDS = 10_000;

    static WireTicks drain(WireTicks batch, java.util.function.UnaryOperator<WireTicks> step) {
        for (int i = 0; batch != null && i < MAX_ROUNDS; i++) batch = step.apply(batch);
        return batch;
    }

    // Only Pulse rising and RS clearing can change output while sampling.
    // Drain their contacts in this tick, keeping reentrant vanilla notifications detached.
    private WireTicks immediate;

    void immediate(WireWorld view, Node node, FaceSnapshot old, int connections) {
        if (immediate == null) immediate = new WireTicks();
        immediate.before.putIfAbsent(node.pos(), old);
        for (Node wire : Connections.wires(view, node, connections)) {
            immediate.before.putIfAbsent(wire.pos(), view.tile(wire.pos()).snapshot());
        }
    }

    private void flush(World world) {
        long start = System.nanoTime();
        WireWorld view = new WireWorld(world);
        Map<Node, Mode> seeds = new LinkedHashMap<>();
        for (BlockPos pos : before.keySet()) {
            FaceTile tile = view.tile(pos);
            if (tile == null) {
                forget(world, pos);
                continue;
            }
            for (FaceSnapshot.Slot slot : tile.snapshot().slots()) {
                if (slot.part().wire()) {
                    seeds.put(new Node(pos, slot.face()), forced.contains(pos) ? Mode.FORCE : Mode.RISING);
                }
            }
        }
        Map<Connections.Node,java.lang.Integer> changes = new WireSignal<>(view).settle(seeds);
        long solveNs = System.nanoTime() - start;
        Map<BlockPos, FaceSnapshot> replacements = new HashMap<>();
        Set<FaceTile> dirty = new LinkedHashSet<>();
        changes.forEach((node, signal) -> {
            FaceTile tile = view.tile(node.pos());
            FaceSnapshot old = before.putIfAbsent(node.pos(), tile.snapshot());
            // A replacement in the same tick can have new consumers that saw the new tile
            // before it was powered, even if the previous tile emitted the same final level.
            if (old != null && old != tile.snapshot()) replacements.put(node.pos(), tile.snapshot());
            tile.setSignal(node.face(), signal);
            dirty.add(tile);
        });
        dirty.forEach(FaceTile::commitSignals);

        Map<BlockPos, BlockPos> targets = new LinkedHashMap<>();
        before.forEach((pos, old) -> {
            FaceTile tile = view.tile(pos);
            if (tile != null && tile.hasGate()) view.gateListeners.add(pos);
            FaceSnapshot now = tile == null ? FaceSnapshot.EMPTY : tile.snapshot();
            FaceSnapshot replaced = replacements.get(pos);
            for (EnumFacing direction : EnumFacing.values()) {
                int level = now.power(direction);
                int diff = old.power(direction) ^ level;
                if (replaced != null) diff |= replaced.power(direction) ^ level;
                if ((notifySides.getOrDefault(pos, 0) & 1 << direction.getIndex()) != 0) diff |= 0xFF;
                if (diff == 0) continue;
                BlockPos p = pos.offset(direction);
                targets.putIfAbsent(p, pos);
                if ((diff & 0xF0) != 0) {
                    for (EnumFacing d : EnumFacing.values()) {
                        if (d != direction.getOpposite()) targets.putIfAbsent(p.offset(d), p);
                    }
                }
            }
        });
        long notifyNs = 0;
        int sent = 0;
        for (java.util.Map.Entry<net.minecraft.util.math.BlockPos,net.minecraft.util.math.BlockPos> entry : targets.entrySet()) {
            BlockPos dest = entry.getKey();
            if (!view.available(dest) || view.air(dest)) continue;
            if (view.container(dest)) {
                FaceTile tile = view.tile(dest);
                if (tile != null && tile.hasGate()) view.gateListeners.add(dest);
                continue;
            }
            BlockPos from = entry.getValue();
            long callStart = System.nanoTime();
            world.neighborChanged(dest, SlimGates.CONTAINER, from);
            notifyNs += System.nanoTime() - callStart;
            sent++;
        }
        for (BlockPos pos : view.gateListeners) {
            FaceTile tile = view.tile(pos);
            if (tile != null) tile.sampleGates(view, this);
        }
        long elapsed = System.nanoTime() - start;
        rounds++;
        signals += changes.size();
        notifications += sent;
        totalNs += elapsed;
        if (!DEBUG_ROUNDS) return;
        LogManager.getLogger(SlimGates.ID).debug("dim={} tick={} signals={} external={} elapsedNs={} solveNs={} notifyNs={}",
                world.provider.getDimension(), world.getTotalWorldTime(), changes.size(), sent, elapsed, solveNs, notifyNs);
    }
}
