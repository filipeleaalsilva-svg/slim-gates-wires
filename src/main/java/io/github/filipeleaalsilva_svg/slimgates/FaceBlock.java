package io.github.filipeleaalsilva_svg.slimgates;

import io.github.filipeleaalsilva_svg.slimgates.client.ClientEvents;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.List;
public final class FaceBlock extends Block {
    public FaceBlock() {
        super(Material.CIRCUITS);
        setRegistryName(SlimGates.ID, "container");
        setHardness(0.5F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canRenderInLayer(IBlockState state, BlockRenderLayer layer) {
        return layer == BlockRenderLayer.SOLID || layer == BlockRenderLayer.CUTOUT;
    }

    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new FaceTile(); }
    @Override public int getMetaFromState(IBlockState state) { return 0; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new ExtendedBlockState(this, new IProperty<?>[0],
                new IUnlistedProperty<?>[]{FaceSnapshot.PROPERTY});
    }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        FaceTile tile = FaceTile.at(world, pos);
        return ((IExtendedBlockState) state).withProperty(FaceSnapshot.PROPERTY,
                tile == null ? FaceSnapshot.EMPTY : tile.snapshot());
    }

    @Override public boolean canProvidePower(IBlockState state) { return true; }

    @Override
    public boolean canConnectRedstone(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        if (side == null) return false;
        FaceTile tile = FaceTile.at(world, pos);
        if (tile == null) return false;
        for (FaceSnapshot.Slot slot : tile.snapshot().slots()) {
            if (slot.part().acceptsPort(slot.face().getIndex(), side.getOpposite().getIndex())) return true;
        }
        return false;
    }

    private int output(IBlockAccess world, BlockPos pos, EnumFacing side) {
        FaceTile tile = FaceTile.at(world, pos);
        // Vanilla supplies the direction from the querying block toward this block.
        return tile == null ? 0 : tile.snapshot().power(side.getOpposite());
    }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return output(world, pos, side) & 15;
    }

    @Override
    public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return output(world, pos, side) >>> 4;
    }

    static boolean supported(World world, BlockPos pos, EnumFacing face, int type) {
        BlockPos support = pos.offset(face);
        if (!world.isBlockLoaded(support)) return false;
        IBlockState state = world.getBlockState(support);
        return FaceRules.supports(state.getBlock().getRegistryName().toString(),
                state.isSideSolid(world, support, face.getOpposite()), type == FacePart.PLACEHOLDER || type == FacePart.GATE);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        FaceTile tile = FaceTile.at(world, pos);
        if (!world.isRemote && tile != null) {
            for (EnumFacing face : EnumFacing.values()) tile.detachWireless(face, tile.get(face));
            tile.cancelGates();
            WireTicks.enqueue(world, pos, tile.snapshot(), true);
        }
        super.breakBlock(world, pos, state);
        // Whole-block replacement bypasses FaceTile.remove and vanilla only notifies axial neighbors.
        WireWorld.refresh(world, pos);
    }

    @Override
    public boolean getWeakChanges(IBlockAccess world, BlockPos pos) {
        FaceTile tile = FaceTile.at(world,pos);
        if (tile == null) return false;
        for (FaceSnapshot.Slot slot : tile.snapshot().slots())
            if (slot.part().gate() == GateLogic.COMPARATOR || slot.part().gate() == GateLogic.TRANSMITTER) return true;
        return false;
    }

    @Override
    public void onNeighborChange(IBlockAccess access, BlockPos pos, BlockPos neighbor) {
        if (!(access instanceof World)) return;
        World world = (World) access;
        if (world.isRemote || !world.isBlockLoaded(pos)) return;
        FaceTile tile = FaceTile.at(world,pos);
        if (tile == null) return;
        for (FaceSnapshot.Slot slot : tile.snapshot().slots()) {
            FacePart part = slot.part();
            if (part.gate() != GateLogic.COMPARATOR && part.gate() != GateLogic.TRANSMITTER) continue;
            int r = FaceRules.absolute(2,part.rotation());
            EnumFacing rear = EnumFacing.byIndex(FaceRules.tangent(slot.face().getIndex(),r));
            if (pos.offset(rear).equals(neighbor) || pos.offset(rear,2).equals(neighbor)) {
                WireTicks.enqueue(world,pos,tile.snapshot(),false);
                return;
            }
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block neighbor, BlockPos from) {
        if (world.isRemote) return;
        FaceTile tile = FaceTile.at(world, pos);
        if (tile == null) return;
        for (EnumFacing face : EnumFacing.values()) {
            FacePart part = tile.get(face);
            if (part != null && world.isBlockLoaded(pos.offset(face)) && !supported(world, pos, face, part.type())) {
                tile.remove(face, true);
            }
        }
        WireWorld.refresh(world, pos);
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox,
                                      List<AxisAlignedBB> boxes, Entity entity, boolean actual) {
        FaceTile tile = FaceTile.at(world, pos);
        if (tile == null) return;
        for (EnumFacing face : EnumFacing.values()) {
            if (tile.get(face) != null) addCollisionBoxToList(pos, entityBox, boxes, FaceBounds.selection(face, tile.get(face).type()));
        }
    }

    @Override
    public RayTraceResult collisionRayTrace(IBlockState state, World world, BlockPos pos, Vec3d start, Vec3d end) {
        FaceTile tile = FaceTile.at(world, pos);
        if (tile == null) return null;
        RayTraceResult nearest = null;
        double distance = Double.POSITIVE_INFINITY;
        for (EnumFacing face : EnumFacing.values()) {
            if (tile.get(face) == null) continue;
            RayTraceResult hit = rayTrace(pos, start, end, FaceBounds.selection(face, tile.get(face).type()));
            if (hit == null) continue;
            double d = start.squareDistanceTo(hit.hitVec);
            if (d < distance) {
                nearest = hit;
                nearest.subHit = face.getIndex();
                distance = d;
            }
        }
        return nearest;
    }

    static RayTraceResult aimedBlock(World world, EntityPlayer player) {
        Vec3d start = player.getPositionEyes(1);
        double reach = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE).getAttributeValue();
        return world.rayTraceBlocks(start, start.add(player.getLook(1).scale(reach)));
    }

    private EnumFacing target(World world, BlockPos pos, EntityPlayer player) {
        RayTraceResult hit = aimedBlock(world, player);
        return hit != null && pos.equals(hit.getBlockPos()) && hit.subHit >= 0 && hit.subHit < 6
                ? EnumFacing.byIndex(hit.subHit) : null;
    }

    // Select the tangent pointing toward the clicked end of this face.
    static int wireDirection(EnumFacing face, BlockPos pos, Vec3d hit) {
        double x = hit.x - pos.getX() - 0.5;
        double y = hit.y - pos.getY() - 0.5;
        double z = hit.z - pos.getZ() - 0.5;
        double best = 1.0 / 32, second = 0;
        int selected = -1;
        for (int r = 0; r < 4; r++) {
            EnumFacing dir = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), r));
            double distance = x * dir.getXOffset() + y * dir.getYOffset() + z * dir.getZOffset();
            if (distance > best) {
                second = best;
                best = distance;
                selected = r;
            } else if (distance > second) second = distance;
        }
        return best - second < 1.0 / 1024 ? -1 : selected;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) {
        RayTraceResult hit = ClientEvents.currentHit();
        if (hit != null && pos.equals(hit.getBlockPos()) && hit.subHit >= 0 && hit.subHit < 6) {
            FaceTile tile = FaceTile.at(world, pos);
            EnumFacing face = EnumFacing.byIndex(hit.subHit);
            if (tile != null && tile.get(face) != null) return FaceBounds.selection(face, tile.get(face).type()).offset(pos);
        }
        return new AxisAlignedBB(pos, pos);
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult hit, World world, BlockPos pos, EntityPlayer player) {
        FaceTile tile = FaceTile.at(world, pos);
        if (tile == null || hit.subHit < 0 || hit.subHit >= 6) return ItemStack.EMPTY;
        FacePart part = tile.get(EnumFacing.byIndex(hit.subHit));
        return part == null ? ItemStack.EMPTY : part.stack();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        ItemStack held = player.getHeldItem(hand);
        EnumFacing face = target(world, pos, player);
        if (face == null) return false;
        FaceTile tile = FaceTile.at(world, pos);
        if (tile == null || tile.get(face) == null) return false;
        if (held.getItem() == SlimGates.SCREWDRIVER && Screwdriver.dismantling(held)) {
            FacePart target = tile.get(face);
            if (!world.isRemote && (target.wire() || target.gate() != null)
                    && !player.isSpectator() && world.isBlockModifiable(player, pos)
                    && player.canPlayerEdit(pos, side, held)) {
                net.minecraftforge.event.world.BlockEvent.BreakEvent event =
                        new net.minecraftforge.event.world.BlockEvent.BreakEvent(world, pos, state, player);
                if (!net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event) && tile.get(face) == target)
                    tile.remove(face, !player.capabilities.isCreativeMode);
            }
            return true;
        }
        if (tile.get(face).wireless()) {
            FacePart part = tile.get(face);
            if (part.gate() == GateLogic.TRANSMITTER && held.getItem() == SlimGates.GATE
                    && held.getMetadata() == GateLogic.RECEIVER.id) {
                if (!world.isRemote) {
                    WirelessLink.bindHeld(player, hand, part.frequency());
                    WirelessLink.get(world).linked(part.frequency());
                }
                return true;
            }
            if (held.getItem() == SlimGates.SCREWDRIVER) {
                if (world.isRemote) return true;
                if (!player.isSneaking()) {
                    tile.configure(face, false);
                } else if (part.gate() == GateLogic.TRANSMITTER) {
                    WirelessLink.writeFrequency(held, part.frequency());
                } else {
                    int frequency = WirelessLink.readFrequency(held);
                    if (frequency >= 0) tile.linkReceiver(face, frequency);
                }
                return true;
            }
        }
        if (tile.get(face).gate() != null) {
            if (held.getItem() != SlimGates.SCREWDRIVER) {
                GateLogic gate = tile.get(face).gate();
                if (GateAdjustment.supported(gate)) {
                    if (world.isRemote) ClientEvents.openGate(tile,face);
                    return true;
                }
                if (gate != GateLogic.REPEATER && gate != GateLogic.TOGGLE_LATCH) return false;
                if (!world.isRemote) {
                    if (gate == GateLogic.REPEATER) tile.configure(face, true);
                    else tile.toggle(face);
                }
                return true;
            }
            if (!world.isRemote) tile.configure(face, player.isSneaking());
            return true;
        }
        if (held.getItem() == SlimGates.SCREWDRIVER && tile.get(face).wire()) {
            RayTraceResult hit = aimedBlock(world, player);
            if (hit == null || !pos.equals(hit.getBlockPos()) || hit.subHit != face.getIndex()) return false;
            int direction = wireDirection(face, pos, hit.hitVec);
            if (!tile.canToggleConnection(face, direction)) return false;
            if (!world.isRemote) tile.toggleConnection(face, direction);
            return true;
        }
        if (!held.isEmpty()) return false;
        if (!world.isRemote) {
            FacePart part = tile.get(face);
            if (part.wireless()) {
                player.sendStatusMessage(part.frequency() < 0
                        ? new net.minecraft.util.text.TextComponentTranslation("message.slimgates.unlinked")
                        : new net.minecraft.util.text.TextComponentTranslation("message.slimgates.frequency", part.frequency()), true);
            } else player.sendStatusMessage(new TextComponentString(face.getName()), true);
        }
        return true;
    }

    @Override
    public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean harvest) {
        EnumFacing face = target(world, pos, player);
        FaceTile tile = FaceTile.at(world, pos);
        if (face == null || tile == null || tile.get(face) == null) return false;
        if (!world.isRemote) tile.remove(face, !player.capabilities.isCreativeMode);
        return true;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state,
                             TileEntity tile, ItemStack tool) {
        // removedByPlayer already handled the selected drop. Never harvest the remaining slots.
    }
}
