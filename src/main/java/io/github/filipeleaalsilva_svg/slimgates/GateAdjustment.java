package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.math.BlockPos;

/** A button press, never a client-supplied absolute value. */
public record GateAdjustment(int dimension, BlockPos pos, int face, int gate, long installation,
                             int row, int delta) {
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
        return switch (row) {
            case 0 -> "max";
            case 1 -> "incr";
            case 2 -> "decr";
            default -> null;
        };
    }

    int requested(FacePart current) {
        var s = current.settings();
        int value = switch (row) {
            case 1 -> s.incr();
            case 2 -> s.decr();
            default -> current.gate() == GateLogic.TIMER ? s.max() + 2 : s.max();
        };
        return Math.clamp((long) value + delta, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }
}
