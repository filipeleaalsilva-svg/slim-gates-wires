package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

final class WireWorld implements Connections.View {
    private final World world;

    private WireWorld(World world) {
        this.world = world;
    }

    private boolean available(BlockPos pos) {
        return !world.isOutsideBuildHeight(pos) && world.isBlockLoaded(pos);
    }

    private FaceTile tile(BlockPos pos) {
        if (!container(pos)) return null;
        return world.getChunk(pos).getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK)
                instanceof FaceTile tile && !tile.isInvalid() ? tile : null;
    }

    @Override
    public FacePart part(BlockPos pos, EnumFacing face) {
        FaceTile tile = tile(pos);
        return tile == null ? null : tile.get(face);
    }

    @Override
    public boolean air(BlockPos pos) {
        return available(pos) && world.isAirBlock(pos);
    }

    @Override
    public boolean container(BlockPos pos) {
        return available(pos) && world.getBlockState(pos).getBlock() == RedLogicSlim.CONTAINER;
    }

    @Override
    public boolean redstone(BlockPos pos, EnumFacing direction) {
        if (!available(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        return state.getBlock().canConnectRedstone(state, world, pos, direction);
    }

    private void update(BlockPos pos) {
        FaceTile tile = tile(pos);
        if (tile != null) tile.reconnect(this);
    }

    // Fixed stencil includes previous endpoints even after the last slot disappears.
    static void refresh(World world, BlockPos pos) {
        if (world.isRemote) return;
        WireWorld view = new WireWorld(world);
        view.update(pos);
        for (EnumFacing a : EnumFacing.values()) {
            BlockPos adjacent = pos.offset(a);
            view.update(adjacent);
            for (EnumFacing b : EnumFacing.values()) {
                if (a.getAxis().ordinal() < b.getAxis().ordinal()) view.update(adjacent.offset(b));
            }
        }
    }
}
