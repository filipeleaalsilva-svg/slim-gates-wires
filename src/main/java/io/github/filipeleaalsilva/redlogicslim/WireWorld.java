package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.init.Blocks;
import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.*;

final class WireWorld implements Connections.View, WireSignal.Graph<Node> {
    private final World world;

    WireWorld(World world) {
        this.world = world;
    }

    boolean available(BlockPos pos) {
        return !world.isOutsideBuildHeight(pos) && world.isBlockLoaded(pos);
    }

    FaceTile tile(BlockPos pos) {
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

    @Override public int signal(Node node) {
        return tile(node.pos()).signal(node.face());
    }

    @Override public List<Node> neighbors(Node node) {
        return Connections.wires(this, node, tile(node.pos()).connMap(node.face()));
    }

    private final Map<BlockPos, int[]> sources = new HashMap<>();

    @Override public int source(Node node) {
        BlockPos pos = node.pos();
        int[] levels = sources.computeIfAbsent(pos, p -> {
            WireTicks.forget(world, p);
            int[] inputs = new int[6];
            for (EnumFacing side : EnumFacing.values()) {
                inputs[side.getIndex()] = input(p.offset(side), side, p);
            }
            return inputs;
        });
        int face = node.face().getIndex();
        int level = levels[face];
        int map = tile(pos).connMap(node.face());
        for (int r = 0; r < 4; r++) {
            if ((map & Connections.STRAIGHT << r) != 0) {
                level = Math.max(level, levels[FaceRules.tangent(face, r)]);
            }
        }
        return WireSignal.vanilla(level);
    }

    private int input(BlockPos pos, EnumFacing side, BlockPos receiver) {
        if (!available(pos)) return 0;
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() == RedLogicSlim.CONTAINER || state.getBlock() == Blocks.AIR) return 0;
        if (state.getBlock() == Blocks.REDSTONE_WIRE && receiver == null) return 0;
        int level = Math.max(state.getWeakPower(world, pos, side), state.getStrongPower(world, pos, side));
        if (state.getBlock() == Blocks.REDSTONE_WIRE) return externalDust(pos, level, receiver);
        if (state.isNormalCube() && level < 15) {
            // Read direct strong sources ourselves so a powered support cannot echo this network.
            for (EnumFacing d : EnumFacing.values()) {
                BlockPos q = pos.offset(d);
                if (!available(q)) continue;
                IBlockState other = world.getBlockState(q);
                if (other.getBlock() == RedLogicSlim.CONTAINER) continue;
                if (other.getBlock() == Blocks.REDSTONE_WIRE && receiver == null) continue;
                int strong = other.getStrongPower(world, q, d);
                if (other.getBlock() == Blocks.REDSTONE_WIRE) strong = externalDust(q, strong, receiver);
                level = Math.max(level, strong);
            }
        }
        return level;
    }

    // Vanilla dust stores the result of the previous notification, including our own output.
    // Bound it by the best independent source reachable through at most 14 dust steps.
    private int externalDust(BlockPos start, int delivered, BlockPos receiver) {
        if (delivered == 0) return 0;
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        int best = 0;
        for (int distance = 0; !queue.isEmpty() && 15 - distance > best; distance++) {
            for (int count = queue.size(); count > 0; count--) {
                BlockPos p = queue.remove();
                WireTicks.watch(world, receiver, p);
                for (EnumFacing d : EnumFacing.values()) {
                    BlockPos q = p.offset(d);
                    best = Math.max(best, input(q, d, null) - distance);
                    if (best >= delivered) return delivered;
                    if (d.getAxis().isVertical() || !available(q)) continue;
                    IBlockState adjacent = world.getBlockState(q);
                    if (adjacent.isNormalCube()) {
                        if (!available(p.up()) || world.getBlockState(p.up()).isNormalCube()) continue;
                        q = q.up();
                    } else if (adjacent.getBlock() != Blocks.REDSTONE_WIRE) {
                        q = q.down();
                    }
                    if (!available(q)) continue;
                    IBlockState dust = world.getBlockState(q);
                    if (dust.getBlock() == Blocks.REDSTONE_WIRE && dust.getValue(BlockRedstoneWire.POWER) > 0
                            && seen.add(q)) queue.add(q);
                }
            }
        }
        return best;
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
