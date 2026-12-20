package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.FaceTile;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.animation.FastTESR;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import static io.github.filipeleaalsilva_svg.slimgates.client.GateGeometry.*;
@SideOnly(Side.CLIENT)
final class PointerRenderer extends FastTESR<FaceTile> {
    private final Frame[] frames = new Frame[24];
    private final Vertex[] vertices;

    PointerRenderer(GateModel model) {
        for (EnumFacing face : EnumFacing.values()) for (int r=0; r<4; r++)
            frames[face.getIndex()*4+r] = Frame.of(face,r);
        vertices = new Vertex[model.pointer.size()*4];
        int index = 0;
        for (Vertex[] quad : model.pointer) for (Vertex v : quad) {
            float u = v.u() + Math.signum((quad[0].u()+quad[2].u())/2 - v.u())*.008f;
            float t = v.v() + Math.signum((quad[0].v()+quad[2].v())/2 - v.v())*.008f;
            vertices[index++] = new Vertex(v.x()/16,(v.y()-1)/16,v.z()/16,
                    model.pointerSprite.getInterpolatedU(u),model.pointerSprite.getInterpolatedV(t));
        }
    }

    // Forge checks the render pass, frustum and distance before dispatching this batch.
    @Override public void renderTileEntityFast(FaceTile tile, double x, double y, double z, float partial,
                                               int destroyStage, float alpha, BufferBuilder buffer) {
        java.util.List<io.github.filipeleaalsilva_svg.slimgates.FaceSnapshot.Slot> slots = tile.snapshot().slots();
        net.minecraft.world.World world = tile.getWorld();
        int light = world.getCombinedLight(tile.getPos(),0);
        for (int i=0; i<slots.size(); i++) {
            io.github.filipeleaalsilva_svg.slimgates.FaceSnapshot.Slot slot = slots.get(i);
            io.github.filipeleaalsilva_svg.slimgates.FacePart part = slot.part();
            if (part.gate() != GateLogic.TIMER && part.gate() != GateLogic.SEQUENCER) continue;
            Frame frame = frames[slot.face().getIndex()*4+part.rotation()];
            net.minecraft.util.EnumFacing right = frame.right();
            net.minecraft.util.EnumFacing up = frame.up();
            net.minecraft.util.EnumFacing front = frame.front();
            double a = Math.PI - angle(part,world.getTotalWorldTime(),world.getWorldTime(),partial);
            double sin = Math.sin(a), cos = Math.cos(a);
            for (Vertex v : vertices) {
                double dx = cos*v.x()+sin*v.z(), dz = sin*v.x()-cos*v.z();
                buffer.pos(x+.5 + dx*right.getXOffset()+v.y()*up.getXOffset()+dz*front.getXOffset(),
                           y+.5 + dx*right.getYOffset()+v.y()*up.getYOffset()+dz*front.getYOffset(),
                           z+.5 + dx*right.getZOffset()+v.y()*up.getZOffset()+dz*front.getZOffset())
                        .color(255,255,255,255).tex(v.u(),v.v()).lightmap(light >> 16,light & 65535).endVertex();
            }
        }
    }
}
