package io.github.filipeleaalsilva.redlogicslim;

import com.google.common.collect.HashMultimap;
import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
import io.github.filipeleaalsilva.redlogicslim.WireSignal.Mode;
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

@Mod.EventBusSubscriber(modid = RedLogicSlim.ID)
public final class WireTicks {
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
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote || event.phase != TickEvent.Phase.END) return;
        // Detach first. Callbacks during delivery belong to the next tick.
        WireTicks batch = pending.remove(event.world);
        if (batch != null) batch.flush(event.world);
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
            for (var slot : tile.snapshot().slots()) {
                if (slot.part().type() == FacePart.RED_ALLOY) {
                    seeds.put(new Node(pos, slot.face()), forced.contains(pos) ? Mode.FORCE : Mode.RISING);
                }
            }
        }
        var changes = new WireSignal<>(view).settle(seeds);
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
            FaceSnapshot now = tile == null ? FaceSnapshot.EMPTY : tile.snapshot();
            FaceSnapshot replaced = replacements.get(pos);
            for (EnumFacing direction : EnumFacing.values()) {
                int level = now.power(direction);
                int diff = old.power(direction) ^ level;
                if (replaced != null) diff |= replaced.power(direction) ^ level;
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
        for (var entry : targets.entrySet()) {
            BlockPos dest = entry.getKey();
            if (!view.available(dest) || view.air(dest) || view.container(dest)) continue;
            BlockPos from = entry.getValue();
            long callStart = System.nanoTime();
            world.neighborChanged(dest, RedLogicSlim.CONTAINER, from);
            notifyNs += System.nanoTime() - callStart;
            sent++;
        }
        long elapsed = System.nanoTime() - start;
        LogManager.getLogger(RedLogicSlim.ID).debug("dim={} tick={} signals={} external={} elapsedNs={} solveNs={} notifyNs={}",
                world.provider.getDimension(), world.getTotalWorldTime(), changes.size(), sent, elapsed, solveNs, notifyNs);
    }
}
