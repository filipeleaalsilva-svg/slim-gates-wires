package io.github.filipeleaalsilva.redlogicslim.client;

import io.github.filipeleaalsilva.redlogicslim.GateLogic;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
final class GateGeometry {
    // Coordinates in sixteenths. In the template +X is port 1 and -Z is the front.
    record Frame(EnumFacing right, EnumFacing up, EnumFacing front) {
        static Frame of(EnumFacing face, int rotation) {
            EnumFacing up = face.getOpposite();
            EnumFacing front = face.getAxis().isVertical() ? EnumFacing.NORTH : EnumFacing.DOWN;
            for (int i = 0; i < rotation; i++) front = cross(front, up);
            return new Frame(cross(front, up), up, front);
        }

        private static EnumFacing cross(EnumFacing a, EnumFacing b) {
            var v = a.getDirectionVec().crossProduct(b.getDirectionVec());
            return EnumFacing.getFacingFromVector(v.getX(), v.getY(), v.getZ());
        }

        float[] vector(float x, float y, float z) {
            return new float[] {
                    x * right.getXOffset() + y * up.getXOffset() - z * front.getXOffset(),
                    x * right.getYOffset() + y * up.getYOffset() - z * front.getYOffset(),
                    x * right.getZOffset() + y * up.getZOffset() - z * front.getZOffset()
            };
        }
    }

    record Vertex(float x, float y, float z, float u, float v) {}

    // Project Red's base uses positive v/vt/vn indices and quad faces.
    static List<Vertex[]> base(Reader input) throws IOException {
        var positions = new ArrayList<float[]>();
        var uv = new ArrayList<float[]>();
        var result = new ArrayList<Vertex[]>();
        var reader = new BufferedReader(input);
        for (String line; (line = reader.readLine()) != null;) {
            String[] a = line.trim().split("\\s+");
            switch (a[0]) {
                case "v" -> positions.add(new float[]{8 - 16 * Float.parseFloat(a[1]),
                        16 * Float.parseFloat(a[2]), 8 + 16 * Float.parseFloat(a[3])});
                case "vt" -> uv.add(new float[]{16 * Float.parseFloat(a[1]), 16 - 16 * Float.parseFloat(a[2])});
                case "f" -> {
                    if (a.length != 5) throw new IOException("Expected OBJ quad: " + line);
                    Vertex[] quad = new Vertex[4];
                    for (int i = 0; i < 4; i++) {
                        String[] indices = a[4 - i].split("/"); // reverse winding after X reflection
                        float[] p = positions.get(Integer.parseInt(indices[0]) - 1);
                        float[] t = uv.get(Integer.parseInt(indices[1]) - 1);
                        quad[i] = new Vertex(p[0], p[1], p[2], t[0], t[1]);
                    }
                    result.add(quad);
                }
            }
        }
        if (result.isEmpty()) throw new IOException("Empty gate base");
        return result;
    }

    record Rect(int x, int z, int endX, int endZ) {
        Rect border() {
            return new Rect(Math.max(0, x - 2), Math.max(0, z - 2),
                    Math.min(32, endX + 2), Math.min(32, endZ + 2));
        }
    }

    static List<Rect> rectangles(BufferedImage image) throws IOException {
        if (image.getWidth() != 32 || image.getHeight() != 32) throw new IOException("Expected 32x32 mask");
        int[] pixels = image.getRGB(0, 0, 32, 32, null, 0, 32);
        boolean[][] start = new boolean[32][32];
        for (int i = 0; i < pixels.length; i++) {
            if (pixels[i] != -1) continue;
            if (i % 32 == 31 || i >= 992 || pixels[i+1] != -1 || pixels[i+32] != -1 || pixels[i+33] != -1)
                throw new IOException("Incomplete 2x2 gate segment at pixel " + i);
            start[i / 32][i % 32] = true;
            pixels[i+1] = pixels[i+32] = pixels[i+33] = 0;
        }
        List<Rect> result = new ArrayList<>();
        for (int z = 0; z < 32; z++) for (int x = 0; x < 32; x++) {
            if (!start[z][x]) continue;
            int right = x + 2, bottom = z + 2;
            while (right < 30 && start[z][right]) right += 2;
            rows: while (bottom < 30) {
                for (int p = x; p < right; p += 2) if (!start[bottom][p]) break rows;
                bottom += 2;
            }
            for (int row = z; row < bottom; row += 2)
                for (int p = x; p < right; p += 2) start[row][p] = false;
            result.add(new Rect(x, z, right, bottom));
        }
        return List.copyOf(result);
    }

    record Torch(float x, float z, int height) {}
    static List<Torch> torches(GateLogic gate) {
        var center = new Torch(8, 9, 6);
        return switch (gate) {
            default -> throw new IllegalArgumentException();
            case OR -> List.of(center, new Torch(8, 2.5f, 8));
            case NOR -> List.of(center);
            case NOT -> List.of(new Torch(8, 8, 6));
            case AND, NAND -> {
                var row = List.of(new Torch(4, 8, 6), new Torch(12, 8, 6),
                        new Torch(8, 8, 6), new Torch(8, 2, 8));
                yield gate == GateLogic.AND ? row : row.subList(0, 3);
            }
        };
    }

    // Track numbers follow the mask filenames. AND/NAND store their inputs in a different order.
    record Lights(int on, int disabled, int torches) {
        Lights {
            // A disabled track uses only the border sprite, even during a pending NOT update.
            on &= ~disabled;
        }
    }

    static Lights lights(GateLogic gate, int shape, int state) {
        int inputs = state & 14;
        boolean output = (state & 17) != 0;
        int disabled = shape << 1;
        return switch (gate) {
            default -> throw new IllegalArgumentException();
            case OR -> new Lights(inputs | ((state & 16) == 0 ? 1 : 0), disabled,
                    (inputs == 0 ? 1 : 0) | ((state & 16) >> 3));
            case NOR -> new Lights(inputs | (output ? 1 : 0), disabled, inputs == 0 ? 1 : 0);
            case NOT -> new Lights(((state | state >> 4) & 11) | (state & 4),
                    11 ^ gate.outputs(shape), (state & 240) != 0 ? 1 : 0);
            case AND, NAND -> {
                int on = reorder(inputs) | (output == (gate == GateLogic.NAND) ? 1 : 0);
                int off = reorder(disabled);
                int darkInputs = ~(on | off);
                int lamps = (darkInputs >> 2 & 3) | (darkInputs << 1 & 4);
                if (gate == GateLogic.AND && output) lamps |= 8;
                yield new Lights(on, off, lamps);
            }
        };
    }

    private static int reorder(int ports) {
        return ((ports & 12) >> 1) | ((ports & 2) << 2);
    }
}
