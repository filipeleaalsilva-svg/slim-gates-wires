package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;

public final class FaceTile extends TileEntity {
    private final FacePart[] slots = new FacePart[6];
    private final int[] connections = new int[6];
    private final byte[] signals = new byte[6];
    private volatile int occupied;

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

    private void publish() {
        var visible = new ArrayList<FaceSnapshot.Slot>(6);
        for (EnumFacing face : EnumFacing.values()) {
            FacePart part = get(face);
            if (part != null) visible.add(new FaceSnapshot.Slot(face, part, connMap(face), signal(face)));
        }
        snapshot = new FaceSnapshot(visible);
    }

    @Nullable
    static FaceTile at(IBlockAccess world, BlockPos pos) {
        return world.getTileEntity(pos) instanceof FaceTile tile ? tile : null;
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

    @Override
    public void onLoad() {
        WireWorld.refresh(world, pos);
    }

    @Override
    public void onChunkUnload() {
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
            if (part != null && FaceBounds.occlusion(other, part.type()).intersects(FaceBounds.occlusion(face, type))) {
                return false;
            }
        }
        return true;
    }

    boolean insert(EnumFacing face, FacePart part) {
        if (world.isRemote || !canInsert(face, part.type())) return false;
        slots[face.getIndex()] = part;
        occupied |= FaceRules.bit(face.getIndex());
        markDirty();
        WireWorld.refresh(world, pos);
        return true;
    }

    void remove(EnumFacing face, boolean drop) {
        FacePart part = get(face);
        if (world.isRemote || part == null) return;
        WireTicks.enqueue(world, pos, snapshot, true);
        slots[face.getIndex()] = null;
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
                NBTTagCompound data = part.save();
                if (part.type() == FacePart.RED_ALLOY) data.setByte("Signal", signals[face.getIndex()]);
                faces.setTag(face.getName(), data);
            }
        }
        tag.setTag("Faces", faces);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagCompound faces = tag.getCompoundTag("Faces");
        int mask = 0;
        for (EnumFacing face : EnumFacing.values()) {
            FacePart part = FacePart.load(faces.getCompoundTag(face.getName()));
            slots[face.getIndex()] = part;
            signals[face.getIndex()] = part != null && part.type() == FacePart.RED_ALLOY
                    ? faces.getCompoundTag(face.getName()).getByte("Signal") : 0;
            if (part != null) mask |= FaceRules.bit(face.getIndex());
        }
        occupied = mask;
        publish();
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = writeToNBT(new NBTTagCompound());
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
