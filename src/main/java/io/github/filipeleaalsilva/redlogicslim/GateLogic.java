package io.github.filipeleaalsilva.redlogicslim;

/** Ordinals are the item metadata and saved gate IDs. */
public enum GateLogic {
    OR, NOR, NOT, AND, NAND;

    static final int DELAY = 2;
    private static final int[] NEXT = {1, 2, 4, 0, 5, 6, 3};
    private static final int[] NOT_OUTPUTS = {11, 9, 10, 8, 3, 1, 2};

    public static boolean valid(int id) { return id >= 0 && id <= NAND.ordinal(); }
    public static int nextShape(int shape) { return NEXT[shape]; }

    public int inputs(int shape) { return this == NOT ? 4 : (~shape << 1) & 14; }
    public int outputs(int shape) { return this == NOT ? NOT_OUTPUTS[shape] : 1; }
    public int feedback(int shape) { return this == NOR || this == NOT ? outputs(shape) : 0; }

    int result(int shape, int sample) {
        int mask = inputs(shape);
        int active = sample & mask;
        boolean high = switch (this) {
            case OR -> active != 0;
            case NOR, NOT -> active == 0;
            case AND -> active == mask;
            case NAND -> active != mask;
        };
        return high ? outputs(shape) : 0;
    }

    record State(int bits, long deadline) {}

    State setup(int shape, int sample) {
        // The original starts with a due tick and only writes the high nibble in setup.
        return new State(result(shape, sample) << 4, 0);
    }

    State change(int shape, State old, int sample, long now) {
        int input = sample & (inputs(shape) | feedback(shape));
        int output = old.bits >>> 4;
        long due = old.deadline;
        if (due < 0 && result(shape, input) != output) due = now + DELAY;
        return new State((output << 4) | input, due);
    }

    State expire(int shape, int stored) {
        return new State((result(shape, stored) << 4) | (stored & 15), -1);
    }

    public static int port(int face, int rotation, int direction) {
        for (int r = 0; r < 4; r++) {
            if (FaceRules.tangent(face, r) == direction) return 1 << FaceRules.local(r, rotation);
        }
        return 0;
    }
}
