package io.github.filipeleaalsilva.redlogicslim;

import java.util.function.BooleanSupplier;
public enum GateLogic {
    OR(0), NOR(1), NOT(2), AND(3), NAND(4),
    PULSE(9), REPEATER(10), RS_LATCH(12), TOGGLE_LATCH(13);

    public final int id;
    GateLogic(int id) { this.id = id; }

    private static final GateLogic[] BY_ID = new GateLogic[14];
    static { for (var gate : values()) BY_ID[gate.id] = gate; }
    public static GateLogic byId(int id) { return id >= 0 && id < BY_ID.length ? BY_ID[id] : null; }
    private static final int[] DELAYS = {2,4,6,8,16,32,64,128,256};

    static final int DELAY = 2;
    private static final int[] NEXT = {1, 2, 4, 0, 5, 6, 3};
    private static final int[] NOT_OUTPUTS = {11, 9, 10, 8, 3, 1, 2};

    public static boolean valid(int id) { return byId(id) != null; }
    public static int nextShape(int shape) { return NEXT[shape]; }

    public int shapes() {
        return switch (this) {
            case PULSE, TOGGLE_LATCH -> 1;
            case REPEATER -> DELAYS.length;
            case RS_LATCH -> 4;
            default -> 7;
        };
    }

    int cycle(int shape) {
        return switch (this) {
            case PULSE, REPEATER, RS_LATCH, TOGGLE_LATCH -> (shape + 1) % shapes();
            default -> nextShape(shape);
        };
    }

    int delay(int shape) { return this == REPEATER ? DELAYS[shape] : DELAY; }

    public int inputs(int shape) {
        return switch (this) {
            case NOT, PULSE, REPEATER -> 4;
            case RS_LATCH, TOGGLE_LATCH -> 10;
            default -> (~shape << 1) & 14;
        };
    }

    public int outputs(int shape) {
        return switch (this) {
            case NOT -> NOT_OUTPUTS[shape];
            case RS_LATCH -> shape < 2 ? 15 : 5;
            case TOGGLE_LATCH -> 5;
            default -> 1;
        };
    }
    public int feedback(int shape) { return this == NOR || this == NOT ? outputs(shape) : 0; }

    int result(int shape, int sample) {
        int mask = inputs(shape);
        int active = sample & mask;
        boolean high = switch (this) {
            case OR, REPEATER -> active != 0;
            case NOR, NOT -> active == 0;
            case AND -> active == mask;
            case NAND -> active != mask;
            case PULSE -> false;
            case RS_LATCH, TOGGLE_LATCH -> throw new IllegalStateException("Latch requires memory");
        };
        return high ? outputs(shape) : 0;
    }

    record State(int bits, long deadline, int memory) {
        State(int bits, long deadline) { this(bits, deadline, 0); }
        long due(long now) { return deadline >= 0 ? deadline : now + DELAY; }

        State toggle(long now) { return new State(bits, due(now), memory ^ 1); }

        State mirrorLatch(long now) {
            // flipMaskZ in cycleShape discards the entire high nibble.
            return new State(flip(bits), due(now), flip(memory));
        }
    }

    public static int flip(int mask) {
        return (mask & 5) | ((mask & 2) << 2) | ((mask & 8) >> 2);
    }

    State setup(int shape, int sample) {
        if (this == RS_LATCH) return new State(0x30, 0, 2);
        if (this == TOGGLE_LATCH) return new State(0x10, 0);
        // The original starts with a due tick and only writes the high nibble in setup.
        return new State(result(shape, sample) << 4, 0);
    }

    State change(int shape, State old, int sample, long now) {
        int input = sample & (inputs(shape) | feedback(shape));
        if (this == REPEATER && old.deadline >= 0) return old;
        int previous = old.bits & 15;
        int bits = (old.bits & 240) | input;
        if (this == PULSE) {
            if (previous == 0 && input == 4 && bits == 4) return new State(20, old.due(now));
            return new State(bits, old.deadline);
        }
        if (this == TOGGLE_LATCH) {
            int rising = input & ~previous;
            State next = new State(bits, old.deadline, old.memory);
            return rising == 2 || rising == 8 ? next.toggle(now) : next;
        }
        if (this == RS_LATCH) {
            if (input != previous && old.memory != 10 && input != 0 && input != old.memory)
                return new State(input, old.due(now), input);
            return new State(bits, old.deadline, old.memory);
        }
        int output = old.bits >>> 4;
        long due = old.deadline;
        if (due < 0 && result(shape, input) != output) due = now + delay(shape);
        return new State((output << 4) | input, due);
    }

    State expire(int shape, int stored) {
        return new State((result(shape, stored) << 4) | (stored & 15), -1);
    }

    State expire(int shape, State stored, long now, BooleanSupplier random) {
        int input = stored.bits & 15;
        int memory = stored.memory;
        if (this == TOGGLE_LATCH) return new State((memory == 0 ? 16 : 64) | input, -1, memory);
        if (this != RS_LATCH) return expire(shape, stored.bits);

        boolean reflected = (shape & 1) != 0;
        int local = reflected ? flip(memory) : memory;
        if (local == 10) {
            if (input == 10) return new State(input, now + DELAY, memory);
            local = reflected ? flip(input) : input;
            if (local == 0) local = random.getAsBoolean() ? 2 : 8;
            memory = reflected ? flip(local) : local;
        }
        int out = ((local << 1) | (local >> 3)) & 15;
        if (shape < 2) out |= local;
        return new State(((reflected ? flip(out) : out) << 4) | input, -1, memory);
    }

    public static int port(int face, int rotation, int direction) {
        for (int r = 0; r < 4; r++) {
            if (FaceRules.tangent(face, r) == direction) return 1 << FaceRules.local(r, rotation);
        }
        return 0;
    }
}
