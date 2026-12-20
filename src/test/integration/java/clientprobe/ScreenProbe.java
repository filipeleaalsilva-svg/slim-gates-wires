package clientprobe;

import io.github.filipeleaalsilva_svg.slimgates.FaceTile;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import io.github.filipeleaalsilva_svg.slimgates.client.ClientEvents;
import io.github.filipeleaalsilva_svg.slimgates.client.GateScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = "screenprobe", name = "Screen probe", version = "1", clientSideOnly = true, acceptableRemoteVersions = "*")
@Mod.EventBusSubscriber(modid = "screenprobe")
public class ScreenProbe {
    private static int ticks;
    private static boolean opened;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;
        var pos = new BlockPos(mc.player.posX, 75, mc.player.posZ);
        if (!(mc.world.getTileEntity(pos) instanceof FaceTile tile)
                || tile.get(EnumFacing.DOWN) == null || tile.get(EnumFacing.DOWN).gate() != GateLogic.TIMER) return;
        ticks++;
        if (ticks == 5) ClientEvents.openGate(tile, EnumFacing.DOWN);
        if (ticks == 10) {
            opened = mc.currentScreen instanceof GateScreen;
            System.out.println("SCREEN PROBE " + (opened ? "PASS" : "FAIL"));
        }
        if (ticks == 20) mc.displayGuiScreen(null);
        if (ticks == 30) {
            mc.player.sendChatMessage("/slimgates signal");
            mc.player.sendChatMessage("/slimgates stats");
        }
        if (ticks == 70) {
            mc.world.sendQuittingDisconnectingPacket();
            mc.shutdown();
        }
    }
}
