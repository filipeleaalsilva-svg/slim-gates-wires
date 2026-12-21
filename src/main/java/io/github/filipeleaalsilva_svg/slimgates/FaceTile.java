package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import javax.annotation.Nullable;
import java.util.ArrayList;
public final class FaceTile extends TileEntity {
    private final FacePart[] slots = new FacePart[6];
    private final int[] connections = new int[6];
    private final byte[] blocked = new byte[6];
    private final byte[] signals = new byte[6];
    private volatile int occupied;
    // World time may not be available yet when Minecraft deserializes a chunk.
    private long[] paused;
    private boolean loaded;
    // Lifetime of the installed part, independent of immutable state replacements.
    private long[] installations;

    public long installation(EnumFacing face) {
        return installations == null ? 0 : installations[face.getIndex()];
    }

    private void identify(EnumFacing face, FacePart part) {
        if (part == null || !GateAdjustment.supported(part.gate())) return;
        if (installations == null) installations = new long[6];
        installations[face.getIndex()] = java.util.concurrent.ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
    }

    public int signal(EnumFacing face) {
        return Byte.toUnsignedInt(signals[face.getIndex()]);
    }

    void setSignal(EnumFacing face, int value) {
        signals[face.getIndex()] = (byte) value;
    }

    void commitSignals() {
        markDirty();
        sync();
    }
    private volatile FaceSnapshot snapshot = FaceSnapshot.EMPTY;

    public FaceSnapshot snapshot() {
        return snapshot;
    }

    private AxisAlignedBB pointerBounds;

    @Override @SideOnly(Side.CLIENT)
    public boolean hasFastRenderer() { return true; }

    @Override @SideOnly(Side.CLIENT)
    public boolean shouldRenderInPass(int pass) { return pass == 0 && pointerBounds != null; }

    @Override @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return pointerBounds == null ? super.getRenderBoundingBox() : pointerBounds;
    }

    private void publish() {
        ArrayList<FaceSnapshot.Slot> visible = new ArrayList<FaceSnapshot.Slot>(6);
        boolean hasPointer = false;
        for (EnumFacing face : EnumFacing.values()) {
            FacePart part = get(face);
            if (part != null && (part.gate() == GateLogic.TIMER || part.gate() == GateLogic.SEQUENCER)) hasPointer = true;
            if (part != null) visible.add(new FaceSnapshot.Slot(face, part, connMap(face), signal(face)));
        }
        if (!hasPointer) pointerBounds = null;
        else if (pointerBounds == null && world != null && world.isRemote) pointerBounds = new AxisAlignedBB(pos);
        snapshot = new FaceSnapshot(visible);
    }

    @Nullable
    public static FaceTile at(IBlockAccess world, BlockPos pos) {
        net.minecraft.tileentity.TileEntity tile = world.getTileEntity(pos);
        return tile instanceof FaceTile ? (FaceTile) tile : null;
    }

    public FacePart get(EnumFacing face) {
        return slots[face.getIndex()];
    }

    public int mask() {
        return occupied;
    }

    public int connMap(EnumFacing face) {
        return connections[face.getIndex()];
    }

    boolean blocked(EnumFacing face, EnumFacing direction) {
        for (int r = 0; r < 4; r++) {
            if (FaceRules.tangent(face.getIndex(), r) == direction.getIndex())
                return (blocked[face.getIndex()] & 1 << r) != 0;
        }
        return false;
    }

    boolean canToggleConnection(EnumFacing face, int direction) {
        return get(face) != null && get(face).wire() && direction >= 0 && direction < 4
                && (connMap(face) & ((Connections.CORNER | Connections.STRAIGHT | Connections.INTERNAL
                | Connections.BLOCKED) << direction)) != 0;
    }

    void toggleConnection(EnumFacing face, int direction) {
        if (world.isRemote || !canToggleConnection(face, direction)) return;
        WireTicks.enqueue(world, pos, snapshot, true);
        blocked[face.getIndex()] ^= 1 << direction;
        markDirty();
        WireWorld.refresh(world, pos);
        sync();
    }

    @Override
    public void onLoad() {
        if (world.isRemote || loaded) return;
        loaded = true;
        restoreGates();
    }

    private void restoreGates() {
        installations = null;
        for (EnumFacing face : EnumFacing.values()) {
            FacePart part = get(face);
            if (part == null || part.gate() == null) continue;
            if (part.wireless()) {
                attachWireless(face, part);
                continue;
            }
            identify(face, part);
            long elapsed = paused == null ? -1 : paused[face.getIndex()];
            FacePart restored = part.resume(world.getTotalWorldTime(), world.getWorldTime(), elapsed);
            if (!restored.equals(part)) {
                WireTicks.enqueue(world, pos, snapshot, false);
                slots[face.getIndex()] = restored;
                markDirty();
                publish();
            }
            WireTicks.schedule(world, pos, face, get(face));
        }
        paused = null;
        WireWorld.refresh(world, pos);
    }

    void cancelGates() {
        if (world == null || world.isRemote) return;
        for (EnumFacing face : EnumFacing.values()) {
            if (get(face) != null && get(face).gate() != null) WireTicks.schedule(world, pos, face, null);
        }
    }

    @Override
    public void onChunkUnload() {
        if (!world.isRemote) for (EnumFacing face : EnumFacing.values()) {
            FacePart part = get(face);
            if (part != null && part.gate() == GateLogic.RECEIVER)
                WirelessLink.get(world).unsubscribe(part.frequency(), pos, face);
        }
        loaded = false;
        cancelGates();
        // The chunk has already been saved. markDirty() here would load it again.
        if (!world.isRemote) WireTicks.forget(world, pos);
        WireWorld.refresh(world, pos);
    }

    void reconnect(Connections.View view) {
        boolean dirty = false;
        for (EnumFacing face : EnumFacing.values()) {
            int map = get(face) == null ? 0 : Connections.resolve(view, pos, face);
            if (map != connMap(face)) {
                connections[face.getIndex()] = map;
                dirty = true;
            }
        }
        WireTicks.enqueue(world, pos, snapshot, dirty);
        if (dirty || Integer.bitCount(occupied) != snapshot.slots().size()) sync();
    }

    boolean canInsert(EnumFacing face, int type) {
        if (get(face) != null) return false;
        for (EnumFacing other : EnumFacing.values()) {
            FacePart part = get(other);
            if (part != null && FaceBounds.overlap(other, part.type(), face, type)) {
                return false;
            }
        }
        return true;
    }

    boolean insert(EnumFacing face, FacePart part) {
        if (world.isRemote || !canInsert(face, part.type())) return false;
        if (part.gate() == GateLogic.TRANSMITTER) {
            int frequency = WirelessLink.get(world).reserve(pos, face);
            if (frequency < 0) return false;
            part = part.wireless(frequency, 0);
        }
        identify(face, part);
        slots[face.getIndex()] = part;
        blocked[face.getIndex()] = 0;
        occupied |= FaceRules.bit(face.getIndex());
        markDirty();
        WireWorld.refresh(world, pos);
        if (part.wireless()) {
            attachWireless(face, part);
            if (part.gate() == GateLogic.TRANSMITTER) sampleGate(new WireWorld(world), face, null);
            return true;
        }
        if (part.gate() != null) {
            WireWorld view = new WireWorld(world);
            int sample = view.sample(new Connections.Node(pos, face), part, connMap(face));
            FacePart initial = part.withState(part.gate().initialize(part.shape(), sample,
                    world.getTotalWorldTime(), world.getWorldTime(), () -> world.rand.nextInt(8)));
            if (initial.deadline() == 0) {
                slots[face.getIndex()] = initial;
                expire(face, initial);
            } else {
                replaceGate(face, initial);
            }
            sampleGate(view, face, null);
        }
        return true;
    }

    void remove(EnumFacing face, boolean drop) {
        FacePart part = get(face);
        if (world.isRemote || part == null) return;
        WireTicks.enqueue(world, pos, snapshot, true);
        detachWireless(face, part);
        if (part.gate() != null) {
            WireTicks.schedule(world, pos, face, null);
            WireTicks.orientationChanged(world, pos, face);
        }
        if (installations != null) installations[face.getIndex()] = 0;
        slots[face.getIndex()] = null;
        blocked[face.getIndex()] = 0;
        setSignal(face, 0);
        occupied &= ~FaceRules.bit(face.getIndex());
        WireTicks.forget(world, pos);
        if (drop) FaceBlock.spawnAsEntity(world, pos, part.stack());
        if (occupied == 0) {
            world.setBlockToAir(pos);
        } else {
            markDirty();
            WireWorld.refresh(world, pos);
        }
    }

    private void attachWireless(EnumFacing face, FacePart part) {
        WirelessLink links = WirelessLink.get(world);
        if (part.gate() == GateLogic.RECEIVER) {
            links.subscribe(world, part.frequency(), pos, face);
            wirelessLevel(face, part.frequency(), links.level(part.frequency()));
        }
        else if (part.gate() == GateLogic.TRANSMITTER && !links.owns(part.frequency(), pos, face)) {
            // Structure copies and externally edited NBT may contain a channel owned elsewhere.
            int frequency = links.reserve(pos, face);
            replaceGate(face, part.wireless(frequency, 0));
        }
    }

    void detachWireless(EnumFacing face, FacePart part) {
        if (world == null || world.isRemote || part == null || !part.wireless()) return;
        if (part.gate() == GateLogic.TRANSMITTER) WirelessLink.get(world).release(world, part.frequency(), pos, face);
        else WirelessLink.get(world).unsubscribe(part.frequency(), pos, face);
    }

    void wirelessLevel(EnumFacing face, int frequency, int level) {
        FacePart part = get(face);
        if (part == null || part.gate() != GateLogic.RECEIVER || part.frequency() != frequency || part.memory() == level) return;
        WireTicks.enqueue(world, pos, snapshot, true);
        replaceGate(face, part.wireless(frequency, level));
        WireWorld.refresh(world, pos);
    }

    void linkReceiver(EnumFacing face, int frequency) {
        FacePart part = get(face);
        if (part == null || part.gate() != GateLogic.RECEIVER || WirelessLink.validFrequency(frequency) < 0) return;
        detachWireless(face, part);
        WireTicks.enqueue(world, pos, snapshot, true);
        replaceGate(face, part.wireless(frequency, 0));
        attachWireless(face, get(face));
        WireWorld.refresh(world, pos);
    }

    boolean hasGate() {
        for (FacePart part : slots) if (part != null && part.gate() != null) return true;
        return false;
    }

    void toggle(EnumFacing face) {
        FacePart part = get(face);
        replaceGate(face, part.withState(part.logicState().toggle(world.getTotalWorldTime())));
        click();
    }

    private void click() {
        world.playSound(null, pos, net.minecraft.init.SoundEvents.BLOCK_LEVER_CLICK,
                net.minecraft.util.SoundCategory.BLOCKS, .15f, .5f);
    }

    void configure(EnumFacing face, boolean sneaking) {
        FacePart old = get(face);
        if (sneaking && old.gate().shapes() == 1) return;
        FacePart part = old.configure(sneaking);
        if (sneaking && old.gate() == GateLogic.RS_LATCH)
            part = part.withState(old.logicState().mirrorLatch(world.getTotalWorldTime()));
        WireTicks.enqueue(world, pos, snapshot, true);
        WireTicks.orientationChanged(world, pos, face);
        if (sneaking && part.gate() == GateLogic.SEQUENCER)
            part = part.resume(world.getTotalWorldTime(),world.getWorldTime(),-1);
        replaceGate(face, part);
        WireWorld.refresh(world, pos);
    }

    FacePart edit(EnumFacing face, String field, int request) {
        FacePart old = get(face);
        long now = world.getTotalWorldTime();
        GateLogic.State next = old.gate().edit(old.shape(),old.logicState(),field,request,now,world.getWorldTime());
        if (next.equals(old.logicState())) return old;
        // Direct value editing exists only in the debug command. Publish like an input edge.
        if (field.equals("valor")) next = new GateLogic.State(next.bits(), next.due(now), next.settings());
        FacePart part = old.withState(next);
        if (old.state() != part.state()) WireTicks.enqueue(world, pos, snapshot, false);
        replaceGate(face, part);
        if (old.state() != part.state()) WireWorld.refresh(world,pos);
        if (part.gate() == GateLogic.COUNTER) click();
        return part;
    }

    private void replaceGate(EnumFacing face, FacePart next) {
        slots[face.getIndex()] = next;
        WireTicks.schedule(world, pos, face, next);
        markDirty();
        sync();
    }

    void expire(EnumFacing face, FacePart part) {
        // Release the deadline before the scheduled calculation. Never publish the intermediate state.
        slots[face.getIndex()] = part.withState(new GateLogic.State(part.state(), -1, part.memory(), part.settings()));
        FacePart next = part.withState(part.gate().fire(part.shape(), part.logicState(),
                world.getTotalWorldTime(), world.getWorldTime(), () -> world.rand.nextInt(8), world.rand::nextBoolean));
        WireTicks.enqueue(world, pos, snapshot, false);
        if (part.gate() == GateLogic.COUNTER && GateLogic.counterOutput(part.settings()) != part.state())
            WireTicks.counterChanged(world,pos,face,part.rotation());
        if ((part.gate() == GateLogic.TIMER && next.state() >= 16)
                || (part.gate() == GateLogic.SEQUENCER && part.state() != next.state())) click();
        replaceGate(face, next);
        boolean analogChanged = part.gate() == GateLogic.COMPARATOR && (part.memory() & 15) != (next.memory() & 15);
        if (analogChanged || (part.state() >>> 4) != (next.state() >>> 4) || part.deadline() == 0) {
            WireWorld.refresh(world, pos);
        }
    }

    void sampleGates(WireWorld view, WireTicks batch) {
        for (EnumFacing face : EnumFacing.values()) {
            if (get(face) != null && get(face).gate() != null) sampleGate(view, face, batch);
        }
    }

    private void sampleGate(WireWorld view, EnumFacing face, WireTicks batch) {
        FacePart part = get(face);
        if (part.gate() == GateLogic.RECEIVER || part.gate() == GateLogic.SEQUENCER) return;
        if (part.gate() == GateLogic.TRANSMITTER) {
            int level = view.sample(new Connections.Node(pos, face), part, connMap(face));
            WirelessLink.get(world).update(world, part.frequency(), pos, face, level);
            if (part.memory() != level) replaceGate(face, part.wireless(part.frequency(), level));
            return;
        }
        if (part.gate() == GateLogic.REPEATER && part.deadline() >= 0) return;
        int sample = view.sample(new Connections.Node(pos, face), part, connMap(face));
        GateLogic.State state = part.logicState();
        GateLogic.State next = part.gate().sample(part.shape(), state, sample, world.getTotalWorldTime(),
                () -> world.rand.nextInt(8));
        if (state.equals(next)) return;
        if (part.gate() == GateLogic.COUNTER && next.settings().value() != state.settings().value()) click();
        if (part.gate() == GateLogic.TOGGLE_LATCH && state.memory() != next.memory()) click();
        if (batch != null && (state.bits() >> 4) != (next.bits() >> 4)) {
            batch.immediate(view, new Connections.Node(pos, face), snapshot, connMap(face));
        }
        replaceGate(face, part.withState(next));
    }

    private void sync() {
        publish();
        IBlockState state = world.getBlockState(pos);
        // PlayerChunkMapEntry deduplicates the position and requests the final packet at flush.
        world.notifyBlockUpdate(pos, state, state, 2);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagCompound faces = new NBTTagCompound();
        for (EnumFacing face : EnumFacing.values()) {
            FacePart part = get(face);
            if (part != null) {
                NBTTagCompound data = part.save(world == null ? 0 : world.getTotalWorldTime());
                if (part.wire()) data.setByte("Signal", signals[face.getIndex()]);
                if (part.wire() && blocked[face.getIndex()] != 0) data.setByte("Blocked", blocked[face.getIndex()]);
                faces.setTag(face.getName(), data);
            }
        }
        tag.setTag("Faces", faces);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        // /setblock and structure placement can supply NBT after the empty tile's onLoad.
        if (loaded) {
            for (EnumFacing face : EnumFacing.values()) detachWireless(face, get(face));
            WireTicks.enqueue(world, pos, snapshot, true);
            cancelGates();
        }
        super.readFromNBT(tag);
        NBTTagCompound faces = tag.getCompoundTag("Faces");
        paused = null;
        int mask = 0;
        for (EnumFacing face : EnumFacing.values()) {
            NBTTagCompound data = faces.getCompoundTag(face.getName());
            FacePart part = FacePart.load(data);
            if (part != null && part.gate() == GateLogic.TIMER && data.hasKey("Elapsed")
                    && (world == null || !world.isRemote)) {
                if (paused == null) {
                    paused = new long[6];
                    java.util.Arrays.fill(paused, -1);
                }
                paused[face.getIndex()] = data.getLong("Elapsed");
            }
            slots[face.getIndex()] = part;
            blocked[face.getIndex()] = part != null && part.wire() ? (byte) (data.getByte("Blocked") & 15) : 0;
            signals[face.getIndex()] = part != null && part.wire()
                    ? faces.getCompoundTag(face.getName()).getByte("Signal") : 0;
            if (part != null) mask |= FaceRules.bit(face.getIndex());
        }
        occupied = mask;
        publish();
        if (loaded) {
            restoreGates();
            sync();
        }
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = writeToNBT(new NBTTagCompound());
        if (installations != null) for (EnumFacing face : EnumFacing.values()) {
            long id = installation(face);
            if (id != 0) tag.getCompoundTag("Faces").getCompoundTag(face.getName()).setLong("Installation", id);
        }
        tag.setIntArray("Connections", connections.clone());
        return tag;
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        readFromNBT(tag);
        installations = null;
        for (EnumFacing face : EnumFacing.values()) {
            long id = tag.getCompoundTag("Faces").getCompoundTag(face.getName()).getLong("Installation");
            if (id == 0) continue;
            if (installations == null) installations = new long[6];
            installations[face.getIndex()] = id;
        }
        int[] maps = tag.getIntArray("Connections");
        if (maps.length == 6) System.arraycopy(maps, 0, connections, 0, 6);
        publish();
        if (world != null) world.markBlockRangeForRenderUpdate(pos, pos);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onDataPacket(NetworkManager network, SPacketUpdateTileEntity packet) {
        handleUpdateTag(packet.getNbtCompound());
    }
}
