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

public final class FaceTile extends TileEntity {
    private final FacePart[] slots = new FacePart[6];
    private volatile int occupied;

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

    boolean insert(EnumFacing face, FacePart part) {
        if (world.isRemote || get(face) != null) return false;
        slots[face.getIndex()] = part;
        occupied |= FaceRules.bit(face.getIndex());
        changed();
        return true;
    }

    void remove(EnumFacing face, boolean drop) {
        FacePart part = get(face);
        if (world.isRemote || part == null) return;
        slots[face.getIndex()] = null;
        occupied &= ~FaceRules.bit(face.getIndex());
        if (drop) FaceBlock.spawnAsEntity(world, pos, part.stack());
        if (occupied == 0) world.setBlockToAir(pos);
        else changed();
    }

    private void changed() {
        markDirty();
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
            if (part != null) faces.setTag(face.getName(), part.save());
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
            if (part != null) mask |= FaceRules.bit(face.getIndex());
        }
        occupied = mask;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        readFromNBT(tag);
        if (world != null) world.markBlockRangeForRenderUpdate(pos, pos);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onDataPacket(NetworkManager network, SPacketUpdateTileEntity packet) {
        handleUpdateTag(packet.getNbtCompound());
    }
}
