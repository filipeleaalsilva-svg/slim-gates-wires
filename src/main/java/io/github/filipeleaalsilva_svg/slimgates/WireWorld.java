package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.init.Blocks;
import io.github.filipeleaalsilva_svg.slimgates.Connections.Node;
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
        net.minecraft.tileentity.TileEntity tile = world.getChunk(pos).getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK);
        return tile instanceof FaceTile && !tile.isInvalid() ? (FaceTile) tile : null;
    }

    @Override
    public FacePart part(BlockPos pos, EnumFacing face) {
        FaceTile tile = tile(pos);
        return tile == null ? null : tile.get(face);
    }

    @Override
    public boolean blocked(BlockPos pos, EnumFacing face, EnumFacing direction) {
        FaceTile tile = tile(pos);
        return tile != null && tile.blocked(face, direction);
    }

    @Override
    public boolean air(BlockPos pos) {
        return available(pos) && world.isAirBlock(pos);
    }

    @Override
    public boolean container(BlockPos pos) {
        return available(pos) && world.getBlockState(pos).getBlock() == SlimGates.CONTAINER;
    }

    @Override
    public boolean redstone(BlockPos pos, EnumFacing direction) {
        if (!available(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock().canConnectRedstone(state, world, pos, direction)) return true;
        // Some mod switches provide power while declining Forge's visual connection hook.
        // Keep the arm present when switched off; input() still reads directional power.
        net.minecraft.util.ResourceLocation name = state.getBlock().getRegistryName();
        return name != null && !"minecraft".equals(name.getNamespace()) && state.canProvidePower();
    }

    @Override public int signal(Node node) {
        return tile(node.pos()).signal(node.face());
    }

    private final Map<Node, List<Node>> links = new HashMap<>();
    private final Map<Node, Integer> driven = new HashMap<>();
    final Set<BlockPos> gateListeners = new LinkedHashSet<>();

    @Override public List<Node> neighbors(Node node) {
        return links.computeIfAbsent(node, n -> Connections.wires(this, n, tile(n.pos()).connMap(n.face()),
                (target, back) -> {
                    gateListeners.add(target.pos());
                    FacePart part = part(target.pos(), target.face());
                    int output = part.gateOutput(target.face().getIndex(), back.getIndex());
                    if (output > 0) driven.merge(n, WireSignal.vanilla(output), Math::max);
                }));
    }

    int sample(Node node, FacePart part, int map) {
        int mask = part.gate().inputs(part.shape()) | part.gate().feedback(part.shape());
        if (part.gate() == GateLogic.TRANSMITTER) {
            int r = FaceRules.absolute(2, part.rotation());
            EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(node.face().getIndex(), r));
            return analog(node, d, Integer.lowestOneBit((map >>> r) & 0x111), true);
        }
        int sample = 0;
        for (int i = 0; i < 4; i++) {
            if ((mask & (1 << i)) == 0) continue;
            int r = FaceRules.absolute(i, part.rotation());
            EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(node.face().getIndex(), r));
            int kind = Integer.lowestOneBit((map >>> r) & 0x111);
            if (part.gate() == GateLogic.COMPARATOR) {
                int level = analog(node,d,kind,i == 2);
                sample |= Java8.clamp(level,0,15) << (4*i);
            } else if (kind != 0) {
                Node target = Connections.target(node, d, kind);
                FaceTile t = tile(target.pos());
                if (t != null && t.signal(target.face()) > 0) sample |= 1 << i;
            } else if (gateInput(node.pos().offset(d), d)) {
                sample |= 1 << i;
            }
        }
        return sample;
    }

    private int analog(Node node, EnumFacing side, int kind, boolean rear) {
        BlockPos p = node.pos().offset(side);
        IBlockState adjacent = available(p) ? world.getBlockState(p) : null;
        if (rear && adjacent != null && adjacent.hasComparatorInputOverride())
            return adjacent.getComparatorInputOverride(world,p);

        int level = 0;
        if (kind != 0) {
            Node target = Connections.target(node,side,kind);
            FaceTile wire = tile(target.pos());
            if (wire != null) level = WireSignal.level(wire.signal(target.face()));
        } else if (adjacent != null) {
            if (!rear) return comparatorSide(adjacent,p,side);
            level = adjacent.getStrongPower(world,p,side);
            level = Math.max(level,adjacent.getWeakPower(world,p,side));
            if (level == 0 && adjacent.isNormalCube()) {
                for (EnumFacing d : EnumFacing.values()) {
                    BlockPos q = p.offset(d);
                    if (available(q)) level = Math.max(level,world.getBlockState(q).getStrongPower(world,q,d));
                }
            }
        }
        if (!rear || level >= 15 || adjacent == null || !adjacent.isNormalCube()) return level;
        BlockPos beyond = p.offset(side);
        if (!available(beyond)) return level;
        IBlockState state = world.getBlockState(beyond);
        if (state.hasComparatorInputOverride()) return state.getComparatorInputOverride(world,beyond);
        if (state.getMaterial() != Material.AIR || side.getAxis().isVertical()) return level;

        int frame = -1;
        for (EntityItemFrame candidate : world.getEntitiesWithinAABB(EntityItemFrame.class,new AxisAlignedBB(beyond))) {
            if (candidate.getHorizontalFacing() != side) continue;
            if (frame >= 0) return level;
            frame = candidate.getAnalogOutput();
        }
        return frame < 0 ? level : frame;
    }

    // Project Red's "strong" path uses World.getRedstonePower, including dust POWER.
    // Check loaded neighbors individually when a conductor requests strong power.
    private int comparatorSide(IBlockState state, BlockPos pos, EnumFacing side) {
        if (state.getBlock().shouldCheckWeakPower(state,world,pos,side)) {
            int level = 0;
            for (EnumFacing d : EnumFacing.values()) {
                BlockPos source = pos.offset(d);
                if (available(source)) level = Math.max(level,world.getStrongPower(source,d));
            }
            return level;
        }
        int direct = state.getWeakPower(world,pos,side);
        return state.getBlock() == Blocks.REDSTONE_WIRE
                ? Math.max(direct,state.getValue(BlockRedstoneWire.POWER)) : direct;
    }

    private boolean gateInput(BlockPos pos, EnumFacing side) {
        if (!available(pos)) return false;
        IBlockState state = world.getBlockState(pos);
        if (state.getWeakPower(world, pos, side) > 0 || state.getStrongPower(world, pos, side) > 0) return true;
        if (!state.isNormalCube()) return false;
        for (EnumFacing d : EnumFacing.values()) {
            BlockPos q = pos.offset(d);
            if (!available(q)) continue;
            IBlockState neighbor = world.getBlockState(q);
            if (neighbor.getStrongPower(world, q, d) > 0 || neighbor.getWeakPower(world, q, d) > 0) return true;
        }
        return false;
    }

    private final Map<BlockPos, int[]> sources = new HashMap<>();

    @Override public int source(Node node) {
        neighbors(node);
        int gate = driven.getOrDefault(node,0);
        if (gate == 255) return gate;
        BlockPos pos = node.pos();
        int[] levels = sources.computeIfAbsent(pos, p -> {
            WireTicks.forget(world, p);
            int[] inputs = new int[6];
            for (EnumFacing side : EnumFacing.values()) {
                inputs[side.getIndex()] = input(p.offset(side), side, p);
            }
            return inputs;
        });
        FaceTile tile = tile(pos);
        return Math.max(gate, WireSignal.input(tile.get(node.face()), node.face().getIndex(), tile.connMap(node.face()), levels));
    }

    private int input(BlockPos pos, EnumFacing side, BlockPos receiver) {
        if (!available(pos)) return 0;
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() == SlimGates.CONTAINER || state.getBlock() == Blocks.AIR) return 0;
        if (state.getBlock() == Blocks.REDSTONE_WIRE && receiver == null) return 0;
        int level = Math.max(state.getWeakPower(world, pos, side), state.getStrongPower(world, pos, side));
        if (state.getBlock() == Blocks.REDSTONE_WIRE) return externalDust(pos, level, receiver);
        if (state.isNormalCube() && level < 15) {
            // Read direct strong sources ourselves so a powered support cannot echo this network.
            for (EnumFacing d : EnumFacing.values()) {
                BlockPos q = pos.offset(d);
                if (!available(q)) continue;
                IBlockState other = world.getBlockState(q);
                if (other.getBlock() == SlimGates.CONTAINER) continue;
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
