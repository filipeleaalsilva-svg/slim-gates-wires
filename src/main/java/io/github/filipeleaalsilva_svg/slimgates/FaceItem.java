package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.block.SoundType;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
public final class FaceItem extends Item {
    private final int type;

    public FaceItem(String name, int type) {
        this.type = type;
        setHasSubtypes(type == FacePart.INSULATED || type == FacePart.GATE);
        setRegistryName(SlimGates.ID, name);
        setTranslationKey(SlimGates.ID + "." + name);
        if (type != FacePart.PLACEHOLDER) setCreativeTab(CreativeTabs.REDSTONE);
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        if (type == FacePart.GATE && GateLogic.valid(stack.getMetadata())) {
            return getTranslationKey() + "." + GateLogic.byId(stack.getMetadata()).name().toLowerCase(java.util.Locale.ROOT);
        }
        if (type != FacePart.INSULATED || !FacePart.validColor(stack.getMetadata())) return getTranslationKey();
        return getTranslationKey() + "." + FacePart.COLORS.get(stack.getMetadata());
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (type == FacePart.PLACEHOLDER) return;
        if (type == FacePart.GATE) {
            if (isInCreativeTab(tab)) {
                for (GateLogic gate : GateLogic.values()) items.add(new ItemStack(this, 1, gate.id));
            }
        } else if (type != FacePart.INSULATED) {
            super.getSubItems(tab, items);
        } else if (isInCreativeTab(tab)) {
            for (int i = 0; i < FacePart.COLORS.size(); i++) items.add(new ItemStack(this, 1, i));
        }
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos clicked, EnumHand hand,
                                      EnumFacing normal, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        if (type == FacePart.GATE && !GateLogic.valid(stack.getMetadata())) return EnumActionResult.FAIL;
        if (stack.isEmpty() || type == FacePart.INSULATED && !FacePart.validColor(stack.getMetadata())) return EnumActionResult.FAIL;
        float depth;
        switch (normal.getAxis()) {
            case X: depth = x; break;
            case Y: depth = y; break;
            case Z: depth = z; break;
            default: throw new IncompatibleClassChangeError();
        }
        if (normal.getAxisDirection() == EnumFacing.AxisDirection.NEGATIVE) depth = 1 - depth;
        BlockPos pos = clicked;
        if (depth >= 1 || !canInsert(world, pos, normal, player, stack)) {
            pos = clicked.offset(normal);
            if (!canInsert(world, pos, normal, player, stack)) return EnumActionResult.FAIL;
        }

        if (!world.isRemote) {
            boolean fresh = world.getBlockState(pos).getBlock() != SlimGates.CONTAINER;
            if (fresh && !world.setBlockState(pos, SlimGates.CONTAINER.getDefaultState(), 3)) {
                return EnumActionResult.FAIL;
            }
            FaceTile tile = FaceTile.at(world, pos);
            FacePart part;
            switch (type) {
            case FacePart.GATE:
                part = FacePart.gate(stack.getMetadata(), placementRotation(player, normal.getOpposite()));
                if (part.gate() == GateLogic.RECEIVER) part = part.wireless(WirelessLink.readFrequency(stack), 0);
                break;
            case FacePart.INSULATED: part = FacePart.insulated(stack.getMetadata()); break;
            default: part = FacePart.create(type); break;
        }
            if (tile == null || !tile.insert(normal.getOpposite(), part)) {
                if (fresh && tile != null && tile.mask() == 0) world.setBlockToAir(pos);
                if (part.gate() == GateLogic.TRANSMITTER && WirelessLink.get(world).full())
                    player.sendMessage(new net.minecraft.util.text.TextComponentTranslation("message.slimgates.wireless_full"));
                return EnumActionResult.FAIL;
            }
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
            world.playSound(null, pos, SoundType.GLASS.getPlaceSound(), SoundCategory.BLOCKS, 1, 0.8F);
        }
        return EnumActionResult.SUCCESS;
    }

    private static int placementRotation(EntityPlayer player, EnumFacing face) {
        net.minecraft.util.math.Vec3d look = player.getLook(1);
        double best = 0;
        int rotation = 0;
        for (int r = 0; r < 4; r++) {
            EnumFacing d = EnumFacing.byIndex(FaceRules.tangent(face.getIndex(), r));
            double score = look.x * d.getXOffset() + look.y * d.getYOffset() + look.z * d.getZOffset();
            if (score > best) {
                best = score;
                rotation = r;
            }
        }
        return (rotation + 2) & 3;
    }

    private boolean canInsert(World world, BlockPos pos, EnumFacing normal, EntityPlayer player, ItemStack stack) {
        EnumFacing face = normal.getOpposite();
        if (world.isOutsideBuildHeight(pos) || !world.isBlockLoaded(pos) || !world.getWorldBorder().contains(pos)
                || !world.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos, normal, stack)
                || !FaceBlock.supported(world, pos, face, type)
                || !world.checkNoEntityCollision(FaceBounds.selection(face, type).offset(pos))) return false;
        if (world.getBlockState(pos).getBlock() != SlimGates.CONTAINER) {
            return world.mayPlace(SlimGates.CONTAINER, pos, true, normal, player);
        }
        FaceTile tile = FaceTile.at(world, pos);
        return tile != null && tile.canInsert(face, type);
    }
}
