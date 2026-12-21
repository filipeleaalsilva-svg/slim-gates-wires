package io.github.filipeleaalsilva_svg.slimgates;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
public enum GateLogic {
    OR(0), NOR(1), NOT(2), AND(3), NAND(4),
    PULSE(9), REPEATER(10), RS_LATCH(12), TOGGLE_LATCH(13),
    RANDOMIZER(11), TIMER(17), SEQUENCER(18), COUNTER(19), COMPARATOR(26), TRANSMITTER(27), RECEIVER(28);

    public final int id;
    GateLogic(int id) { this.id = id; }

    private static final GateLogic[] BY_ID = new GateLogic[29];
    static { for (GateLogic gate : values()) BY_ID[gate.id] = gate; }
    public static GateLogic byId(int id) { return id >= 0 && id < BY_ID.length ? BY_ID[id] : null; }
    private static final int[] DELAYS = {2,4,6,8,16,32,64,128,256};

    static final int DELAY = 2;
    private static final int[] NEXT = {1, 2, 4, 0, 5, 6, 3};
    private static final int[] NOT_OUTPUTS = {11, 9, 10, 8, 3, 1, 2};

    public static boolean valid(int id) { return byId(id) != null; }
    public static int nextShape(int shape) { return NEXT[shape]; }

    public int shapes() {
        switch (this) {
            case PULSE: case TOGGLE_LATCH: case TIMER: case TRANSMITTER: case RECEIVER: return 1;
            case SEQUENCER: case COUNTER: case COMPARATOR: return 2;
            case REPEATER: return DELAYS.length;
            case RS_LATCH: return 4;
            default: return 7;
        }
    }

    int cycle(int shape) {
        switch (this) {
            case PULSE: case REPEATER: case RS_LATCH: case TOGGLE_LATCH: case TIMER: case SEQUENCER: case COUNTER: case COMPARATOR: return (shape + 1) % shapes();
            default: return nextShape(shape);
        }
    }

    int delay(int shape) { return this == REPEATER ? DELAYS[shape] : DELAY; }

    public int inputs(int shape) {
        switch (this) {
            case NOT: case PULSE: case REPEATER: case RANDOMIZER: case TRANSMITTER: return 4;
            case SEQUENCER: case RECEIVER: return 0;
            case TIMER: case COMPARATOR: return 14;
            case RS_LATCH: case TOGGLE_LATCH: case COUNTER: return 10;
            default: return (~shape << 1) & 14;
        }
    }

    public int outputs(int shape) {
        switch (this) {
            case TRANSMITTER: return 0;
            case NOT: case RANDOMIZER: return NOT_OUTPUTS[shape];
            case TIMER: return 11;
            case SEQUENCER: return 15;
            case RS_LATCH: return shape < 2 ? 15 : 5;
            case TOGGLE_LATCH: case COUNTER: return 5;
            default: return 1;
        }
    }
    public int feedback(int shape) { return this == NOR || this == NOT || this == RANDOMIZER ? outputs(shape) : 0; }

    int result(int shape, int sample) {
        int mask = inputs(shape);
        int active = sample & mask;
        boolean high;
        switch (this) {
            case OR: case REPEATER: high = active != 0; break;
            case NOR: case NOT: high = active == 0; break;
            case AND: high = active == mask; break;
            case NAND: high = active != mask; break;
            case PULSE: high = false; break;
            default: throw new IllegalStateException("Gate requires additional state");
        }
        return high ? outputs(shape) : 0;
    }

    public static final class Settings {
        private final int max;
        private final int value;
        private final int incr;
        private final int decr;

        public Settings(int max, int value, int incr, int decr) {
            this.max = max;
            this.value = value;
            this.incr = incr;
            this.decr = decr;
        }

        public int max() { return max; }

        public int value() { return value; }

        public int incr() { return incr; }

        public int decr() { return decr; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Settings)) return false;
            Settings that = (Settings) other;
            return max == that.max && value == that.value && incr == that.incr && decr == that.decr;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + max;
            result = 31 * result + value;
            result = 31 * result + incr;
            result = 31 * result + decr;
            return result;
        }

        @Override public String toString() {
            return "Settings[max=" + max + ", " + "value=" + value + ", " + "incr=" + incr + ", " + "decr=" + decr + "]";
        }

        static final Settings NONE = new Settings(0,0,0,0);
        static Settings period(int ticks) { return new Settings(ticks,0,0,0); }

        Settings count(int next) {
            return new Settings(max, Java8.clamp(next,0,max), incr, decr);
        }
    }

    Settings defaults() {
        switch (this) {
            case TRANSMITTER: case RECEIVER: return Settings.period(-1);
            case TIMER: return Settings.period(38);
            case SEQUENCER: return Settings.period(40);
            case COUNTER: return new Settings(10,0,1,1);
            default: return Settings.NONE;
        }
    }

    static final class State {
        private final int bits;
        private final long deadline;
        private final int memory;
        private final Settings settings;

        State(int bits, long deadline, int memory, Settings settings) {
            this.bits = bits;
            this.deadline = deadline;
            this.memory = memory;
            this.settings = settings;
        }

        public int bits() { return bits; }

        public long deadline() { return deadline; }

        public int memory() { return memory; }

        public Settings settings() { return settings; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof State)) return false;
            State that = (State) other;
            return bits == that.bits && deadline == that.deadline && memory == that.memory && java.util.Objects.equals(settings, that.settings);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + bits;
            result = 31 * result + Long.hashCode(deadline);
            result = 31 * result + memory;
            result = 31 * result + java.util.Objects.hashCode(settings);
            return result;
        }

        @Override public String toString() {
            return "State[bits=" + bits + ", " + "deadline=" + deadline + ", " + "memory=" + memory + ", " + "settings=" + settings + "]";
        }

        State(int bits, long deadline, int memory) { this(bits,deadline,memory,Settings.NONE); }
        State(int bits, long deadline, Settings settings) { this(bits,deadline,0,settings); }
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

    // Between pulses the deadline encodes the pointer start as deadline - max.
    static long elapsed(State state, long now) {
        if (state.deadline < 0 || state.bits >= 16) return -1;
        return Math.max(0, now - (state.deadline - state.settings.max));
    }

    static State sequence(int shape, int period, long now, long day) {
        int phase = (int)(Math.floorMod(day, 4L * period) / period);
        int out = 1 << phase;
        return new State((shape == 1 ? flip(out) : out) << 4,
                now + period - Math.floorMod(day,period), Settings.period(period));
    }

    private int draw(int shape, IntSupplier random) {
        int n = random.getAsInt();
        return ((n << 3) | (n >> 1)) & outputs(shape);
    }

    State initialize(int shape, int sample, long now, long day, IntSupplier random) {
        switch (this) {
            case COMPARATOR: return sample(shape,new State(0,-1),sample,now,random);
            case RANDOMIZER: return new State((sample & 4) == 0 ? 0 : draw(shape,random) << 4, -1);
            case TIMER: return new State(0,now + defaults().max,defaults());
            case SEQUENCER: return sequence(shape,defaults().max,now,day);
            case COUNTER: return new State(64,-1,defaults());
            default: return setup(shape,sample);
        }
    }

    State sample(int shape, State old, int sample, long now, IntSupplier random) {
        int input = sample & inputs(shape);
        int high = old.bits & 240;
        Settings cfg = old.settings;
        switch (this) {
            case COMPARATOR: return compareInputs(shape,old,sample,now);
            case SEQUENCER: return old;
            case TIMER:
                long due = old.deadline;
                if (high == 0) {
                    if (input != 0) due = -1;
                    else if (due < 0) due = now + cfg.max;
                }
                return new State(high | input,due,cfg);
            case RANDOMIZER:
                // Original onChange consumes a draw even when already scheduled.
                int candidate = input == 0 ? (high >> 4) & outputs(shape) : draw(shape,random);
                boolean schedule = input != 0 || candidate != high >> 4;
                return new State(high | (sample & (4 | feedback(shape))),schedule ? old.due(now) : old.deadline);
            case COUNTER:
                if (shape == 1) input = flip(input);
                if ((old.bits & 15) == input) return old;
                int rising = input & ~old.bits;
                if ((rising & 2) != 0) cfg = cfg.count(cfg.value + cfg.incr);
                if ((rising & 8) != 0) cfg = cfg.count(cfg.value - cfg.decr);
                return new State(high | input,old.due(now),cfg);
            default: return change(shape,old,sample,now);
        }
    }

    // State2 packs output, side 1, rear and side 3 from least to most significant.
    static int rear(int packed) { return packed >> 8 & 15; }
    static int sides(int packed) { return Math.max(packed >> 4 & 15, packed >> 12 & 15); }

    private static int compare(int shape, int packed) {
        int a = rear(packed), b = sides(packed);
        if (a < b) return 0;
        return shape == 0 ? a : a - b;
    }

    private static State compareInputs(int shape, State old, int inputs, long now) {
        int packed = (inputs & 0xfff0) | (old.memory & 15);
        int expected = compare(shape,packed);
        int bits = old.bits;
        // The reference refreshes the prediction bit only when analog inputs change.
        if (packed != old.memory) {
            bits = (bits & 0xf0) | (expected == 0 ? 0 : 1);
            for (int port=1; port<=3; port++)
                if ((packed & (15 << (4*port))) != 0) bits |= 1 << port;
        }
        long due = expected == (packed & 15) ? old.deadline : old.due(now);
        return new State(bits,due,packed);
    }

    static int counterOutput(Settings cfg) {
        return cfg.value == cfg.max ? 1 : cfg.value == 0 ? 4 : 0;
    }

    State fire(int shape, State old, long now, long day, IntSupplier random, BooleanSupplier coin) {
        int input = old.bits & 15;
        Settings cfg = old.settings;
        switch (this) {
            case COMPARATOR: {
                int level = compare(shape,old.memory);
                int bits = (old.bits & 15) | (level == 0 ? 0 : 16);
                return new State(bits,-1,(old.memory & 0xfff0) | level);
            }
            case TIMER: return old.bits < 16 ? new State(176 | input,now + 2,cfg) : new State(input,-1,cfg);
            case SEQUENCER: return sequence(shape,cfg.max,now,day);
            case RANDOMIZER: {
                int out = (input & 4) == 0 ? (old.bits >> 4) & outputs(shape) : draw(shape,random);
                return new State(out << 4 | input,-1);
            }
            case COUNTER: {
                int out = counterOutput(cfg);
                // The original compares against the entire stored byte.
                return new State(out == old.bits ? old.bits : (out << 4) | input,-1,cfg);
            }
            default: return expire(shape,old,now,coin);
        }
    }

    State edit(int shape, State old, String field, int request, long now, long day) {
        Settings c = old.settings;
        long due = old.deadline;
        if ((this == TIMER || this == SEQUENCER) && field.equals("max")) {
            int period = Math.max(4,request);
            // Timer compares the requested period to the internal count before subtracting two.
            if (period == c.max) return old;
            if (this == SEQUENCER) return sequence(shape,period,now,day);
            if (due >= 0 && old.bits < 16) due = due - c.max + period - 2;
            return new State(old.bits,due,Settings.period(period-2));
        }
        if (this != COUNTER) throw new IllegalArgumentException(field);
        Settings next;
        switch (field) {
            case "max":
                int max = Java8.clamp(request, 1, 32767);
                if (max == c.max) {
                    next = c;
                } else {
                    int value = Math.min(c.value, Math.max(0, request));
                    if (value != c.value) due = old.due(now);
                    next = new Settings(max, value, c.incr, c.decr);
                }
                break;
            case "incr": next = new Settings(c.max, c.value, Java8.clamp(request, 1, c.max), c.decr); break;
            case "decr": next = new Settings(c.max, c.value, c.incr, Java8.clamp(request, 1, c.max)); break;
            case "valor": next = c.count(request); break;
            default: throw new IllegalArgumentException(field);
        }
        return new State(old.bits,due,next);
    }

    public static int port(int face, int rotation, int direction) {
        for (int r = 0; r < 4; r++) {
            if (FaceRules.tangent(face, r) == direction) return 1 << FaceRules.local(r, rotation);
        }
        return 0;
    }
}
