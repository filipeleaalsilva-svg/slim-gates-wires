package verify;

import io.github.filipeleaalsilva_svg.slimgates.*;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = "placementprobe", name = "Placement probe", version = "1", acceptableRemoteVersions = "*")
@Mod.EventBusSubscriber(modid = "placementprobe")
public class PlacementProbe {
    private static int tick;
    private static final EnumFacing[] SIDES = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST};
    private static final int COUNT = 2 + GateLogic.values().length;

    private static BlockPos position(WorldServer world, int index) {
        return world.getSpawnPoint().add((index % 5) * 5, 25, (index / 5) * 5);
    }

    private static ItemStack item(int index) {
        if (index == 0) return new ItemStack(SlimGates.RED_ALLOY_WIRE);
        if (index == 1) return new ItemStack(SlimGates.INSULATED_WIRE, 1, 3);
        return new ItemStack(SlimGates.GATE, 1, GateLogic.values()[index - 2].id);
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote || event.world.provider.getDimension() != 0 || event.phase != TickEvent.Phase.END) return;
        WorldServer world = (WorldServer) event.world;
        if (++tick > 30) return;
        try {
            if (tick == 1) {
                var player = FakePlayerFactory.getMinecraft(world);
                player.capabilities.isCreativeMode = true;
                for (int i = 0; i < COUNT; i++) {
                    BlockPos pos = position(world, i);
                    world.getChunkProvider().provideChunk(pos.getX() >> 4, pos.getZ() >> 4);
                    world.setBlockToAir(pos);
                    for (var side : SIDES) world.setBlockToAir(pos.offset(side));
                    world.setBlockState(pos.down(), Blocks.STONE.getDefaultState());
                    player.setPosition(pos.getX() + 3.5, pos.getY() + 3, pos.getZ() + 3.5);
                    player.setHeldItem(EnumHand.MAIN_HAND, item(i));
                    require(player.getHeldItemMainhand().onItemUse(player, world, pos.down(), EnumHand.MAIN_HAND,
                            EnumFacing.UP, .5f, 1, .5f) == EnumActionResult.SUCCESS, "place " + i);
                    require(((FaceTile) world.getTileEntity(pos)).get(EnumFacing.DOWN) != null, "slot " + i);
                }
                for (int i = 0; i < COUNT; i++) {
                    BlockPos pos = position(world, i);
                    for (var side : SIDES) world.setBlockState(pos.offset(side), Blocks.REDSTONE_BLOCK.getDefaultState());
                }
            }
            if (tick == 15) {
                for (int i = 0; i < COUNT; i++) {
                    BlockPos pos = position(world, i);
                    var tile = (FaceTile) world.getTileEntity(pos);
                    require(tile != null, "powered tile " + i);
                    if (i < 2) require(tile.signal(EnumFacing.DOWN) == 255, "wire signal " + i);
                    else {
                        GateLogic gate = GateLogic.values()[i - 2];
                        require(tile.get(EnumFacing.DOWN).gate() == gate, "gate type " + i);
                        if (gate == GateLogic.OR || gate == GateLogic.AND || gate == GateLogic.REPEATER)
                            require((tile.get(EnumFacing.DOWN).state() & 15) != 0, "gate output " + gate);
                    }
                    world.setBlockToAir(pos.down());
                    require(world.isAirBlock(pos), "break " + i);
                }
                System.out.println("PLACEMENT POWER BREAK PASS " + COUNT);
            }
        } catch (Throwable failure) {
            System.out.println("PLACEMENT POWER BREAK FAIL " + failure);
            failure.printStackTrace();
            tick = 31;
        }
    }
}
