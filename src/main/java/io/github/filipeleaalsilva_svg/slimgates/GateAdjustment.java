package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.math.BlockPos;
/** A button press, never a client-supplied absolute value. */
public final class GateAdjustment {
        private final int dimension;
        private final BlockPos pos;
        private final int face;
        private final int gate;
        private final long installation;
        private final int row;
        private final int delta;

        public GateAdjustment(int dimension, BlockPos pos, int face, int gate, long installation, int row, int delta) {
            this.dimension = dimension;
            this.pos = pos;
            this.face = face;
            this.gate = gate;
            this.installation = installation;
            this.row = row;
            this.delta = delta;
        }

        public int dimension() { return dimension; }

        public BlockPos pos() { return pos; }

        public int face() { return face; }

        public int gate() { return gate; }

        public long installation() { return installation; }

        public int row() { return row; }

        public int delta() { return delta; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof GateAdjustment)) return false;
            GateAdjustment that = (GateAdjustment) other;
            return dimension == that.dimension && java.util.Objects.equals(pos, that.pos) && face == that.face && gate == that.gate && installation == that.installation && row == that.row && delta == that.delta;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + dimension;
            result = 31 * result + java.util.Objects.hashCode(pos);
            result = 31 * result + face;
            result = 31 * result + gate;
            result = 31 * result + Long.hashCode(installation);
            result = 31 * result + row;
            result = 31 * result + delta;
            return result;
        }

        @Override public String toString() {
            return "GateAdjustment[dimension=" + dimension + ", " + "pos=" + pos + ", " + "face=" + face + ", " + "gate=" + gate + ", " + "installation=" + installation + ", " + "row=" + row + ", " + "delta=" + delta + "]";
        }

    public static boolean supported(GateLogic gate) {
        return gate == GateLogic.TIMER || gate == GateLogic.SEQUENCER || gate == GateLogic.COUNTER;
    }

    boolean reachable(int currentDimension, double distanceSquared) {
        return dimension == currentDimension && distanceSquared <= 36 && face >= 0 && face < 6;
    }

    String field(FacePart current, long actual) {
        if (current == null || !supported(current.gate()) || current.gate().id != gate
                || installation == 0 || installation != actual) return null;
        int step = Math.abs(delta);
        if (current.gate() != GateLogic.COUNTER)
            return row == 0 && (step == 1 || step == 20 || step == 200) ? "max" : null;
        if (step != 1 && step != 5 && step != 10) return null;
        switch (row) {
            case 0: return "max";
            case 1: return "incr";
            case 2: return "decr";
            default: return null;
        }
    }

    int requested(FacePart current) {
        GateLogic.Settings s = current.settings();
        int value;
        switch (row) {
            case 1: value = s.incr(); break;
            case 2: value = s.decr(); break;
            default: value = current.gate() == GateLogic.TIMER ? s.max() + 2 : s.max(); break;
        }
        return Java8.clamp((long) value + delta, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }
}
