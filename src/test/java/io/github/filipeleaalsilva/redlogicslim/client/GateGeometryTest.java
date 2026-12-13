package io.github.filipeleaalsilva.redlogicslim.client;

import io.github.filipeleaalsilva.redlogicslim.FaceRules;
import io.github.filipeleaalsilva.redlogicslim.GateLogic;
import net.minecraft.util.EnumFacing;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static io.github.filipeleaalsilva.redlogicslim.client.GateGeometry.*;
import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
import static org.junit.Assert.*;

public class GateGeometryTest {
    @Test public void modelFrontAndRightMatchAll24LogicalOrientations() {
        for (EnumFacing face : EnumFacing.values()) for (int r = 0; r < 4; r++) {
            Frame frame = Frame.of(face, r);
            for (int port = 0; port < 4; port++) {
                float[] v = frame.vector(new int[]{0,1,0,-1}[port], 0, new int[]{-1,0,1,0}[port]);
                assertEquals(FaceRules.tangent(face.getIndex(), FaceRules.absolute(port, r)),
                        EnumFacing.getFacingFromVector(v[0], v[1], v[2]).getIndex());
            }
        }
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

    @Test public void originalQuadsAndMaskCoverage() throws Exception {
        String root = "/assets/redlogicslim/textures/";
        try (var stream = getClass().getResourceAsStream(root + "obj/integration/base.obj")) {
            var plate = base(new InputStreamReader(stream, StandardCharsets.UTF_8));
            assertEquals(6, plate.size());
            assertEquals(2, plate.get(5)[0].y(), 0);
            assertEquals(0, plate.get(5)[0].v(), 0);
        }
        for (GateLogic gate : java.util.EnumSet.range(OR, NAND)) {
            int count = 0;
            for (int i = 0; i < 4; i++) {
                var image = ImageIO.read(getClass().getResource(root + "blocks/integration/surface/"
                        + gate.name().toLowerCase(Locale.ROOT) + "-" + i + ".png"));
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
            System.out.println(gate + " rectangles=" + count + " quads=" + (6+10*count+5*torches(gate).size()));
        }
    }
}
