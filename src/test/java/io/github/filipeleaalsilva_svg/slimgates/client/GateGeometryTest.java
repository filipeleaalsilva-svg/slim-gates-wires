package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.FaceRules;
import io.github.filipeleaalsilva_svg.slimgates.FacePart;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import net.minecraft.util.EnumFacing;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static io.github.filipeleaalsilva_svg.slimgates.client.GateGeometry.*;
import static io.github.filipeleaalsilva_svg.slimgates.GateLogic.*;
import static org.junit.Assert.*;

public class GateGeometryTest {
    @Test public void comparatorReflectsTracksButKeepsSignsAndSeparatesPredictionFromOutput() {
        assertEquals(new Lights(1,0,0),lights(COMPARATOR,0,0));
        for (int shape=0; shape<2; shape++) for (int state=0; state<32; state++) {
            Lights actual = lights(COMPARATOR,shape,state);
            assertEquals((state & 16)==0, (actual.on() & 1)!=0);
            assertEquals((state & 16)!=0, (actual.torches() & 1)!=0);
            assertEquals((state & 1)==0 ? 0 : shape==0 ? 4 : 2,actual.torches() & 6);
            for (int port=1;port<=3;port++) {
                int track = shape==0 ? port : 4-port;
                assertEquals(state >> port & 1, actual.on() >> track & 1);
            }
        }
        for (var face : EnumFacing.values()) for (int r=0;r<4;r++)
            assertTrue(oriented(Frame.of(face,r),COMPARATOR,1).mirrored());
    }

    @Test public void modelFrontAndRightMatchAll24LogicalOrientations() {
        for (EnumFacing face : EnumFacing.values()) for (int r = 0; r < 4; r++) {
            Frame frame = Frame.of(face, r);
            for (var gate : values()) for (int shape = 0; shape < gate.shapes(); shape++) {
                Frame actual = oriented(frame,gate,shape);
                float[] front = actual.vector(0,0,-1);
                assertEquals(FaceRules.tangent(face.getIndex(), FaceRules.absolute(0,r)),
                        EnumFacing.getFacingFromVector(front[0],front[1],front[2]).getIndex());
            }
            for (int port = 0; port < 4; port++) {
                float[] v = frame.vector(new int[]{0,1,0,-1}[port], 0, new int[]{-1,0,1,0}[port]);
                assertEquals(FaceRules.tangent(face.getIndex(), FaceRules.absolute(port, r)),
                        EnumFacing.getFacingFromVector(v[0], v[1], v[2]).getIndex());
            }
        }
    }

    @Test public void clockLightsFollowTheReferenceMasks() {
        assertEquals(new Lights(0x7f,0,7),lights(RANDOMIZER,0,0xb4));
        assertEquals(new Lights(0x7f,0x33,7),lights(RANDOMIZER,3,0xb4));
        assertEquals(new Lights(0x7f,0x48,0),lights(RANDOMIZER,4,15));
        assertEquals(new Lights(3,0,1),lights(TIMER,0,0xb0));
        assertEquals(new Lights(4,0,0),lights(TIMER,0,4));
        assertEquals(new Lights(0,0,17),lights(SEQUENCER,1,0x80));
        assertEquals(new Lights(1,0,5),lights(COUNTER,1,0x48));
        assertEquals(new Lights(2,0,3),lights(COUNTER,0,0x12));
    }

    @Test public void pointerUsesSyncedStartPartialTicksAndMirroredDay() {
        var timer = new FacePart(3,-1,0,0,138,TIMER,0);
        assertEquals(Math.PI,angle(timer,118,0,1),1e-8);
        assertEquals(0,angle(new FacePart(3,-1,0,0,-1,TIMER,4),110,0,0),0);
        assertEquals(0,angle(new FacePart(3,-1,0,0,140,TIMER,176),139,0,0),0);
        for (int shape=0;shape<=1;shape++) {
            var seq = new FacePart(3,-1,0,shape,0,SEQUENCER,0);
            assertEquals((shape==1 ? -1 : 1)*Math.PI/2,angle(seq,0,199,1),1e-8);
        }
        assertEquals(210,counterDegrees(0,10));
        assertEquals(270,counterDegrees(5,10));
        assertEquals(330,counterDegrees(32767,32767));
    }

    @Test public void feedbackAndDelayedOutputHaveSeparateLights() {
        assertEquals(new Lights(5,0,0), lights(OR,0,4));
        assertEquals(new Lights(4,0,2), lights(OR,0,20));
        assertEquals(new Lights(1,0,1), lights(NOR,0,1));
        assertEquals(new Lights(10,1,1), lights(NOT,2,0xB0));
        assertEquals(lights(NOT, 2, 0xB0), lights(NOT, 2, 0xA0));
        assertEquals(new Lights(11,0,0), lights(NOT,0,11));
        assertEquals(new Lights(9,2,1), lights(AND,2,2));
        assertEquals(new Lights(6,8,0), lights(NAND,1,12));
    }

    @Test public void latchMirrorTorchPositionsAndPulseStages() {
        for (int h=0;h<9;h++) assertEquals(12-h,torches(REPEATER,h).get(1).z(),0);
        assertEquals(new Lights(2,0,6),lights(PULSE,0,20));
        assertEquals(new Lights(6,0,2),lights(PULSE,0,4));
        assertEquals(new Lights(2,0,2),lights(RS_LATCH,0,0x60));
        assertEquals(lights(RS_LATCH,2,0x42),lights(RS_LATCH,3,0x48));
        assertEquals(new Lights(1,0,1),lights(TOGGLE_LATCH,0,0x18));
        assertEquals(new Lights(2,0,2),lights(TOGGLE_LATCH,0,0x42));
    }

    @Test public void mirroredRsTopStillFacesOutward() {
        Vertex[] top = {new Vertex(0,2,16,0,0), new Vertex(16,2,16,0,0),
                new Vertex(16,2,0,0,0), new Vertex(0,2,0,0,0)};
        for (EnumFacing face : EnumFacing.values()) for (int r=0;r<4;r++) {
            Frame frame = Frame.of(face,r);
            assertEquals(face.getOpposite(),GateModel.normal(frame,top));
            assertEquals(face.getOpposite(),GateModel.normal(frame.reflected(),top));
        }
    }

    @Test public void originalQuadsAndMaskCoverage() throws Exception {
        String root = "/assets/slimgates/textures/";
        try (var stream = getClass().getResourceAsStream(root + "obj/integration/base.obj")) {
            var plate = obj(new InputStreamReader(stream, StandardCharsets.UTF_8),8,0,8);
            assertEquals(6, plate.size());
            assertEquals(2, plate.get(5)[0].y(), 0);
            assertEquals(0, plate.get(5)[0].v(), 0);
        }
        for (String lever : new String[]{"leveron","leveroff"}) {
            try (var stream = getClass().getResourceAsStream(root + "obj/integration/" + lever + ".obj")) {
                assertEquals(10,obj(new InputStreamReader(stream, StandardCharsets.UTF_8),11,2,8).size());
            }
        }
        for (String name : new String[]{"pointer","chip"}) {
            try (var stream = getClass().getResourceAsStream(root + "obj/integration/"+name+".obj")) {
                assertEquals(10,obj(new InputStreamReader(stream, StandardCharsets.UTF_8),0,0,0).size());
            }
        }
        for (GateLogic gate : values()) for (int shape : gate == RS_LATCH ? new int[]{0,2} : new int[]{0}) {
            int count = 0;
            var layout = layout(gate,shape);
            for (int i = 0; i < layout.count(); i++) {
                var image = ImageIO.read(getClass().getResource(root + "blocks/integration/surface/"
                        + layout.name() + "-" + i + ".png"));
                var rects = rectangles(image);
                count += rects.size();
                boolean[][] covered = new boolean[32][32];
                for (Rect r : rects) for (int z = r.z(); z < r.endZ(); z++) for (int x = r.x(); x < r.endX(); x++) {
                    assertFalse(covered[z][x]);
                    covered[z][x] = true;
                }
                for (int z = 0; z < 32; z++) for (int x = 0; x < 32; x++)
                    assertEquals(image.getRGB(x,z) == -1, covered[z][x]);
            }
            System.out.println(gate + " rectangles=" + count + " quads=" + (6+10*count+5*torches(gate,shape).size()+(gate==COMPARATOR?20:gate==RANDOMIZER?30:gate==TOGGLE_LATCH||gate==COUNTER?10:0)));
        }
    }

    @Test public void wirelessTorchAndTracksSwitchTogether() {
        for (GateLogic gate : new GateLogic[]{TRANSMITTER, RECEIVER}) {
            assertEquals(1, torches(gate,0).size());
            assertEquals(new Torch(3,gate == TRANSMITTER ? 3 : 13,8), torches(gate,0).get(0));
            assertEquals(new Lights(0,0,0),lights(gate,0,0));
            assertEquals(new Lights(1,0,1),lights(gate,0,16));
        }
    }

    @Test public void wirelessBordersLeaveTwoPlatePixelsOnEverySide() throws Exception {
        for (GateLogic gate : new GateLogic[]{TRANSMITTER, RECEIVER}) {
            String path = "/assets/slimgates/textures/blocks/integration/surface/" + layout(gate,0).name() + "-0.png";
            int left = 32, right = 0, front = 32, back = 0;
            for (Rect track : rectangles(ImageIO.read(getClass().getResource(path)))) {
                Rect border = track.border();
                left = Math.min(left, border.x());
                right = Math.max(right, border.endX());
                front = Math.min(front, border.z());
                back = Math.max(back, border.endZ());
            }
            // The 32x32 mask has two samples per plate pixel.
            assertArrayEquals(new int[]{4, 28, 4, 28}, new int[]{left, right, front, back});
        }
    }
}
