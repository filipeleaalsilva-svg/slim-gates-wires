package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.*;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.Locale;
@SideOnly(Side.CLIENT)
public final class GateScreen extends GuiScreen {
    private static final int[] PERIOD = {-200,-20,-1,1,20,200};
    private static final String[] LABELS = {"-10s","-1s","-50ms","+50ms","+1s","+10s"};
    private static final int[] COUNT = {-10,-5,-1,1,5,10};
    private static final String[] FIELDS = {"maximum","increment","decrement"};

    private final FaceTile tile;
    private final EnumFacing face;
    private final long installation;
    private final GateLogic gate;
    private final boolean counter;
    private int left, top, bottom;

    GateScreen(FaceTile tile, EnumFacing face) {
        this.tile = tile;
        this.face = face;
        installation = tile.installation(face);
        gate = tile.get(face).gate();
        counter = gate == GateLogic.COUNTER;
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override public void initGui() {
        left = (width - 266) / 2;
        int h = counter ? 164 : 74;
        top = (height - h) / 2;
        bottom = top + h;
        for (int row = 0; row < (counter ? 3 : 1); row++) {
            for (int col = 0; col < 6; col++) {
                String label = counter ? (COUNT[col] > 0 ? "+" : "") + COUNT[col] : LABELS[col];
                buttonList.add(new GuiButton(row*6+col, left+8+col*42, top+43+row*37, 40,20,label));
            }
        }
    }

    private boolean valid() {
        return mc.world == tile.getWorld() && !tile.isInvalid() && mc.world.isBlockLoaded(tile.getPos())
                && mc.world.getTileEntity(tile.getPos()) == tile && tile.installation(face) == installation
                && tile.get(face) != null && tile.get(face).gate() == gate
                && mc.player.getDistanceSqToCenter(tile.getPos()) <= 36;
    }

    @Override public void updateScreen() {
        if (!valid()) mc.displayGuiScreen(null);
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (!valid()) return;
        int delta = (counter ? COUNT : PERIOD)[button.id % 6];
        GateNetwork.send(new GateAdjustment(mc.player.dimension,tile.getPos(),face.getIndex(),gate.id,
                installation,button.id / 6,delta));
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (!valid()) return;
        drawDefaultBackground();
        drawRect(left, top, left+266, bottom, 0xff202129);
        drawRect(left, top, left+266, top+22, 0xff542529);
        drawRect(left, top+21, left+266, top+22, 0xffe05c51);
        String name = I18n.format("item.slimgates.gate."+gate.name().toLowerCase(Locale.ROOT)+".name");
        drawCenteredString(fontRenderer,name,left+133,top+7,0xffffff);
        GateLogic.Settings s = tile.get(face).settings();
        if (counter) {
            for (int i=0; i<3; i++) {
                int n = i == 0 ? s.max() : i == 1 ? s.incr() : s.decr();
                drawCenteredString(fontRenderer,I18n.format("slimgates.gui."+FIELDS[i],n),
                        left+133,top+30+i*37,0xffffff);
            }
            drawCenteredString(fontRenderer,I18n.format("slimgates.gui.value",s.value()),left+133,top+146,0xffd894);
        } else {
            int ticks = s.max() + (gate == GateLogic.TIMER ? 2 : 0);
            String seconds = String.format(Locale.ROOT,"%.2f",ticks / 20.0);
            drawCenteredString(fontRenderer,I18n.format("slimgates.gui.interval",seconds,ticks),
                    left+133,top+30,0xffd894);
        }
        super.drawScreen(mouseX,mouseY,partialTicks);
    }
}
