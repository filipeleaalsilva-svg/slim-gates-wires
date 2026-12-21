package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.Java8;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import io.github.filipeleaalsilva_svg.slimgates.FacePart;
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
    static final class Frame {
        private final EnumFacing right;
        private final EnumFacing up;
        private final EnumFacing front;
        private final boolean mirrored;

        Frame(EnumFacing right, EnumFacing up, EnumFacing front, boolean mirrored) {
            this.right = right;
            this.up = up;
            this.front = front;
            this.mirrored = mirrored;
        }

        public EnumFacing right() { return right; }

        public EnumFacing up() { return up; }

        public EnumFacing front() { return front; }

        public boolean mirrored() { return mirrored; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Frame)) return false;
            Frame that = (Frame) other;
            return java.util.Objects.equals(right, that.right) && java.util.Objects.equals(up, that.up) && java.util.Objects.equals(front, that.front) && mirrored == that.mirrored;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(right);
            result = 31 * result + java.util.Objects.hashCode(up);
            result = 31 * result + java.util.Objects.hashCode(front);
            result = 31 * result + Boolean.hashCode(mirrored);
            return result;
        }

        @Override public String toString() {
            return "Frame[right=" + right + ", " + "up=" + up + ", " + "front=" + front + ", " + "mirrored=" + mirrored + "]";
        }

        static Frame of(EnumFacing face, int rotation) {
            EnumFacing up = face.getOpposite();
            EnumFacing front = face.getAxis().isVertical() ? EnumFacing.NORTH : EnumFacing.DOWN;
            for (int i = 0; i < rotation; i++) front = cross(front, up);
            return new Frame(cross(front, up), up, front, false);
        }

        Frame reflected() {
            return new Frame(right.getOpposite(), up, front, true);
        }

        private static EnumFacing cross(EnumFacing a, EnumFacing b) {
            net.minecraft.util.math.Vec3i v = a.getDirectionVec().crossProduct(b.getDirectionVec());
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

    static final class Vertex {
        private final float x;
        private final float y;
        private final float z;
        private final float u;
        private final float v;

        Vertex(float x, float y, float z, float u, float v) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.u = u;
            this.v = v;
        }

        public float x() { return x; }

        public float y() { return y; }

        public float z() { return z; }

        public float u() { return u; }

        public float v() { return v; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Vertex)) return false;
            Vertex that = (Vertex) other;
            return Float.compare(x, that.x) == 0 && Float.compare(y, that.y) == 0 && Float.compare(z, that.z) == 0 && Float.compare(u, that.u) == 0 && Float.compare(v, that.v) == 0;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + Float.hashCode(x);
            result = 31 * result + Float.hashCode(y);
            result = 31 * result + Float.hashCode(z);
            result = 31 * result + Float.hashCode(u);
            result = 31 * result + Float.hashCode(v);
            return result;
        }

        @Override public String toString() {
            return "Vertex[x=" + x + ", " + "y=" + y + ", " + "z=" + z + ", " + "u=" + u + ", " + "v=" + v + "]";
        }
}

    // Project Red's base uses positive v/vt/vn indices and quad faces.
    static List<Vertex[]> obj(Reader input, float x, float y, float z) throws IOException {
        ArrayList<float[]> positions = new ArrayList<float[]>();
        ArrayList<float[]> uv = new ArrayList<float[]>();
        ArrayList<Vertex[]> result = new ArrayList<Vertex[]>();
        java.io.BufferedReader reader = new BufferedReader(input);
        for (String line; (line = reader.readLine()) != null;) {
            String[] a = line.trim().split("\\s+");
            switch (a[0]) {
            case "v": positions.add(new float[]{x - 16 * Float.parseFloat(a[1]),
                        y + 16 * Float.parseFloat(a[2]), z + 16 * Float.parseFloat(a[3])});; break;
            case "vt": uv.add(new float[]{16 * Float.parseFloat(a[1]), 16 - 16 * Float.parseFloat(a[2])});; break;
            case "f": {
                    if (a.length != 5) throw new IOException("Expected OBJ quad: " + line);
                    Vertex[] quad = new Vertex[4];
                    for (int i = 0; i < 4; i++) {
                        String[] indices = a[4 - i].split("/"); // reverse winding after X reflection
                        float[] p = positions.get(Integer.parseInt(indices[0]) - 1);
                        float[] t = uv.get(Integer.parseInt(indices[1]) - 1);
                        quad[i] = new Vertex(p[0], p[1], p[2], t[0], t[1]);
                    }
                    result.add(quad);
                } break;
        }
        }
        if (result.isEmpty()) throw new IOException("Empty gate base");
        return result;
    }

    static final class Rect {
        private final int x;
        private final int z;
        private final int endX;
        private final int endZ;

        Rect(int x, int z, int endX, int endZ) {
            this.x = x;
            this.z = z;
            this.endX = endX;
            this.endZ = endZ;
        }

        public int x() { return x; }

        public int z() { return z; }

        public int endX() { return endX; }

        public int endZ() { return endZ; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Rect)) return false;
            Rect that = (Rect) other;
            return x == that.x && z == that.z && endX == that.endX && endZ == that.endZ;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + x;
            result = 31 * result + z;
            result = 31 * result + endX;
            result = 31 * result + endZ;
            return result;
        }

        @Override public String toString() {
            return "Rect[x=" + x + ", " + "z=" + z + ", " + "endX=" + endX + ", " + "endZ=" + endZ + "]";
        }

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
        return Java8.copyOf(result);
    }

    static final class Torch {
        private final float x;
        private final float z;
        private final int height;

        Torch(float x, float z, int height) {
            this.x = x;
            this.z = z;
            this.height = height;
        }

        public float x() { return x; }

        public float z() { return z; }

        public int height() { return height; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Torch)) return false;
            Torch that = (Torch) other;
            return Float.compare(x, that.x) == 0 && Float.compare(z, that.z) == 0 && height == that.height;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + Float.hashCode(x);
            result = 31 * result + Float.hashCode(z);
            result = 31 * result + height;
            return result;
        }

        @Override public String toString() {
            return "Torch[x=" + x + ", " + "z=" + z + ", " + "height=" + height + "]";
        }
}
    static final class Layout {
        private final String name;
        private final int count;

        Layout(String name, int count) {
            this.name = name;
            this.count = count;
        }

        public String name() { return name; }

        public int count() { return count; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Layout)) return false;
            Layout that = (Layout) other;
            return java.util.Objects.equals(name, that.name) && count == that.count;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(name);
            result = 31 * result + count;
            return result;
        }

        @Override public String toString() {
            return "Layout[name=" + name + ", " + "count=" + count + "]";
        }
}
    static Layout layout(GateLogic gate, int shape) {
        switch (gate) {
            case TRANSMITTER: return new Layout("transmitter",1);
            case RECEIVER: return new Layout("receiver",1);
            case RANDOMIZER: return new Layout("rand",7);
            case TIMER: return new Layout("time",3);
            case COMPARATOR: return new Layout("comparator",4);
            case SEQUENCER: return new Layout("",0);
            case COUNTER: return new Layout("count",2);
            case PULSE: return new Layout("pulse", 3);
            case REPEATER: return new Layout("repeater", 2);
            case RS_LATCH: return shape < 2 ? new Layout("rslatch", 2) : new Layout("rslatch2", 4);
            case TOGGLE_LATCH: return new Layout("toglatch", 2);
            default: return new Layout(gate.name().toLowerCase(java.util.Locale.ROOT), 4);
        }
    }

    static List<Torch> torches(GateLogic gate, int shape) {
        Torch center = new Torch(8, 9, 6);
        switch (gate) {
            default: throw new IllegalArgumentException(gate.name());
            case COMPARATOR: return Java8.list(new Torch(8,2,6));
            case TRANSMITTER: return Java8.list(new Torch(3,3,8));
            case RECEIVER: return Java8.list(new Torch(3,13,8));
            case RANDOMIZER: return java.util.Collections.emptyList();
            case TIMER: return Java8.list(new Torch(8,3,6),new Torch(8,8,12));
            case SEQUENCER: return Java8.list(new Torch(8,8,12),new Torch(8,3,6),new Torch(13,8,6),
                    new Torch(8,13,6),new Torch(3,8,6));
            case COUNTER: return Java8.list(new Torch(11,8,12),new Torch(8,3,6),new Torch(8,13,6));
            case PULSE: return Java8.list(new Torch(4,9.5f,6), new Torch(11,9.5f,6), new Torch(8,3.5f,8));
            case REPEATER: return Java8.list(new Torch(8,2,6), new Torch(12.5f,12-shape,6));
            case RS_LATCH: return Java8.list(new Torch(shape < 2 ? 8 : 9.5f,3,6),
                    new Torch(shape < 2 ? 8 : 6.5f,13,6));
            case TOGGLE_LATCH: return Java8.list(new Torch(4,4,6), new Torch(4,12,6));
            case OR: return Java8.list(center, new Torch(8, 2.5f, 8));
            case NOR: return Java8.list(center);
            case NOT: return Java8.list(new Torch(8, 8, 6));
            case AND: case NAND: {
                List<Torch> row = Java8.list(new Torch(4, 8, 6), new Torch(12, 8, 6),
                        new Torch(8, 8, 6), new Torch(8, 2, 8));
                return gate == GateLogic.AND ? row : row.subList(0, 3);
            }
        }
    }

    // Track numbers follow the mask filenames. AND/NAND store their inputs in a different order.
    static final class Lights {
        private final int on;
        private final int disabled;
        private final int torches;

        Lights(int on, int disabled, int torches) {
            // A disabled track uses only the border sprite, even during a pending NOT update.
            on &= ~disabled;

            this.on = on;
            this.disabled = disabled;
            this.torches = torches;
        }

        public int on() { return on; }

        public int disabled() { return disabled; }

        public int torches() { return torches; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Lights)) return false;
            Lights that = (Lights) other;
            return on == that.on && disabled == that.disabled && torches == that.torches;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + on;
            result = 31 * result + disabled;
            result = 31 * result + torches;
            return result;
        }

        @Override public String toString() {
            return "Lights[on=" + on + ", " + "disabled=" + disabled + ", " + "torches=" + torches + "]";
        }


    }

    static Frame oriented(Frame frame, GateLogic gate, int shape) {
        boolean mirror = gate == GateLogic.RS_LATCH || gate == GateLogic.COUNTER || gate == GateLogic.COMPARATOR;
        return mirror && (shape & 1) != 0 ? frame.reflected() : frame;
    }

    static Lights lights(GateLogic gate, int shape, int state) {
        int inputs = state & 14;
        boolean output = (state & 17) != 0;
        int disabled = shape << 1;
        switch (gate) {
            default: throw new IllegalArgumentException(gate.name());
            case TRANSMITTER: case RECEIVER: return new Lights(state >> 4 & 1, 0, state >> 4 & 1);
            case COMPARATOR: {
                int torch = state >> 4 & 1;
                int tracks = shape == 0 ? inputs : GateLogic.flip(inputs);
                // Bits 1 and 2 select the minus and plus chips independently of the torch.
                int chip = (state & 1) == 0 ? 0 : shape == 1 ? 2 : 4;
                return new Lights(tracks | (1 - torch),0,torch | chip);
            }
            case RANDOMIZER: {
                int ports = 11 ^ gate.outputs(shape);
                int tracks = ((state | state >> 4) & 11) | ((state & 4) != 0 ? 0x74 : 0);
                return new Lights(tracks, ports | (ports & 3) << 4 | (ports & 8) << 3,
                        (state >> 4 & 3) | (state >> 5 & 4));
            }
            case TIMER: return new Lights(((state & 0x88) != 0 ? 1 : 0)
                    | ((state & 0x22) != 0 ? 2 : 0) | (state & 4),0,state >> 4 & 1);
            case SEQUENCER: return new Lights(0,0,1 | (state >> 3 & 30));
            case COUNTER: return new Lights((state >> 3 & 1) | (state & 2),0,
                    1 | (state >> 3 & 2) | (state >> 4 & 4));
            case PULSE: {
                int stage = (state & 4) == 0 ? 1 : 2;
                return new Lights(stage | ((state & 20) == 4 ? 4 : 0), 0, stage | ((state & 16) >> 2));
            }
            case REPEATER: return new Lights(((state & 16) == 0 ? 1 : 0) | ((state & 4) >> 1), 0,
                    ((state & 16) >> 4) | ((state & 4) == 0 ? 2 : 0));
            case RS_LATCH: {
                int s = (shape & 1) == 0 ? state : (GateLogic.flip(state >> 4) << 4) | GateLogic.flip(state);
                int lamps = ((s & 16) >> 4) | ((s & 64) >> 5);
                int tracks = shape < 2 ? ((s & 136) != 0 ? 1 : 0) | ((s & 34) != 0 ? 2 : 0)
                        : (s & 10) | ((lamps & 2) >> 1) | ((lamps & 1) << 2);
                return new Lights(tracks, 0, lamps);
            }
            case TOGGLE_LATCH: return new Lights(((state & 8) >> 3) | (state & 2), 0,
                    ((state & 16) >> 4) | ((state & 64) >> 5));
            case OR: return new Lights(inputs | ((state & 16) == 0 ? 1 : 0), disabled,
                    (inputs == 0 ? 1 : 0) | ((state & 16) >> 3));
            case NOR: return new Lights(inputs | (output ? 1 : 0), disabled, inputs == 0 ? 1 : 0);
            case NOT: return new Lights(((state | state >> 4) & 11) | (state & 4),
                    11 ^ gate.outputs(shape), (state & 240) != 0 ? 1 : 0);
            case AND: case NAND: {
                int on = reorder(inputs) | (output == (gate == GateLogic.NAND) ? 1 : 0);
                int off = reorder(disabled);
                int darkInputs = ~(on | off);
                int lamps = (darkInputs >> 2 & 3) | (darkInputs << 1 & 4);
                if (gate == GateLogic.AND && output) lamps |= 8;
                return new Lights(on, off, lamps);
            }
        }
    }

    static int counterDegrees(int value, int max) {
        return 210 + Math.round(120f * value / max);
    }

    static double angle(FacePart part, long now, long day, float partial) {
        if (part.gate() == GateLogic.TIMER) {
            if (part.deadline() < 0 || part.state() >= 16) return 0;
            long start = part.deadline() - part.settings().max();
            return 2 * Math.PI * Java8.clamp((now - start + (double)partial) / part.settings().max(), 0, 1);
        }
        long cycle = 4L * part.settings().max();
        double phase = (Math.floorMod(day,cycle) + (double)partial) / cycle;
        return (part.shape() == 1 ? -2 : 2) * Math.PI * phase;
    }

    private static int reorder(int ports) {
        return ((ports & 12) >> 1) | ((ports & 2) << 2);
    }
}
