package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Test-only probe. Requires RS Gauges in the isolated server's mods folder. */
@Mod(modid = "externalpowerprobe", name = "External power probe", version = "1")
@Mod.EventBusSubscriber(modid = "externalpowerprobe")
public class ExternalPowerProbe {
    private static int tick;
    private static final BlockPos[] wires = new BlockPos[2];
    private static final IBlockState[] off = new IBlockState[2];
    private static final IBlockState[] on = new IBlockState[2];
    private static final EnumFacing DOWN = EnumFacing.DOWN;

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static IBlockState property(IBlockState state, String name, Comparable value) {
        for (IProperty prop : state.getPropertyKeys()) {
            if (prop.getName().equals(name)) return state.withProperty(prop, value);
        }
        throw new IllegalArgumentException(name);
    }

    private static void setup(WorldServer world, int i) {
        Block block = Block.REGISTRY.getObject(new ResourceLocation("rsgauges", "bistableswitch1"));
        require(block != null && block != Blocks.AIR, "RS Gauges switch missing");
        BlockPos wire = world.getSpawnPoint().add(i * 8, 25, 0);
        BlockPos sw = wire.east();
        wires[i] = wire;
        world.getChunkProvider().provideChunk(wire.getX() >> 4, wire.getZ() >> 4);
        world.setBlockState(wire.down(), Blocks.STONE.getDefaultState());
        for (EnumFacing side : EnumFacing.values()) {
            if (side != EnumFacing.WEST) world.setBlockState(sw.offset(side), Blocks.STONE.getDefaultState());
        }
        for (EnumFacing facing : new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST}) {
            IBlockState base = property(block.getDefaultState(), "facing", facing);
            world.setBlockState(sw, base);
            block.onBlockPlacedBy(world, sw, base, FakePlayerFactory.getMinecraft(world), ItemStack.EMPTY);
            IBlockState active = property(world.getBlockState(sw), "powered", true);
            world.setBlockState(sw, active);
            if (active.getWeakPower(world, sw, EnumFacing.EAST) > 0
                    && !block.canConnectRedstone(active, world, sw, EnumFacing.EAST)) {
                on[i] = active;
                off[i] = property(active, "powered", false);
                break;
            }
        }
        require(on[i] != null, "no wall switch state reproduces the connection bug");
        world.setBlockState(sw, off[i]);
        world.setBlockState(wire, SlimGates.CONTAINER.getDefaultState());
        FaceTile tile = (FaceTile) world.getTileEntity(wire);
        require(tile.insert(DOWN, i == 0 ? FacePart.create(FacePart.RED_ALLOY) : FacePart.insulated(3)), "insert");
        world.setBlockState(wire.west().down(), Blocks.STONE.getDefaultState());
        world.setBlockState(wire.west(), Blocks.UNPOWERED_REPEATER.getDefaultState()
                .withProperty(BlockHorizontal.FACING, EnumFacing.EAST));
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote || event.world.provider.getDimension() != 0 || event.phase != TickEvent.Phase.END) return;
        WorldServer world = (WorldServer) event.world;
        if (++tick > 35) return;
        try {
            if (tick == 1) for (int i = 0; i < 2; i++) setup(world, i);
            if (tick == 8) {
                for (int i = 0; i < 2; i++) {
                    FaceTile tile = (FaceTile) world.getTileEntity(wires[i]);
                    require((tile.connMap(DOWN) & (Connections.STRAIGHT << 3)) != 0, "off arm " + i);
                    require(tile.signal(DOWN) == 0, "off signal " + i);
                    world.setBlockState(wires[i].east(), on[i], 3);
                }
            }
            if (tick == 18) {
                for (int i = 0; i < 2; i++) {
                    FaceTile tile = (FaceTile) world.getTileEntity(wires[i]);
                    require(tile.signal(DOWN) == 255, "on signal " + i + " = " + tile.signal(DOWN));
                    require(world.getRedstonePower(wires[i], EnumFacing.EAST) == 15, "output to repeater " + i);
                    world.setBlockState(wires[i].east(), off[i], 3);
                }
            }
            if (tick == 30) {
                for (BlockPos wire : wires) {
                    FaceTile tile = (FaceTile) world.getTileEntity(wire);
                    require(tile.signal(DOWN) == 0, "signal did not turn off");
                    require((tile.connMap(DOWN) & (Connections.STRAIGHT << 3)) != 0, "arm disappeared");
                }
                System.out.println("EXTERNAL POWER PASS RS Gauges alloy and insulated");
            }
        } catch (Throwable failure) {
            System.out.println("EXTERNAL POWER FAIL " + failure);
            failure.printStackTrace();
            tick = 36;
        }
    }
}
