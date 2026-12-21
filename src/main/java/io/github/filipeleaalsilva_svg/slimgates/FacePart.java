package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public final class FacePart {
        private final int type;
        private final int color;
        private final int rotation;
        private final int shape;
        private final long deadline;
        private final GateLogic gate;
        private final int state;
        private final int memory;
        private final GateLogic.Settings settings;

        public FacePart(int type, int color, int rotation, int shape, long deadline, GateLogic gate, int state, int memory, GateLogic.Settings settings) {
            this.type = type;
            this.color = color;
            this.rotation = rotation;
            this.shape = shape;
            this.deadline = deadline;
            this.gate = gate;
            this.state = state;
            this.memory = memory;
            this.settings = settings;
        }

        public int type() { return type; }

        public int color() { return color; }

        public int rotation() { return rotation; }

        public int shape() { return shape; }

        public long deadline() { return deadline; }

        public GateLogic gate() { return gate; }

        public int state() { return state; }

        public int memory() { return memory; }

        public GateLogic.Settings settings() { return settings; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof FacePart)) return false;
            FacePart that = (FacePart) other;
            return type == that.type && color == that.color && rotation == that.rotation && shape == that.shape && deadline == that.deadline && java.util.Objects.equals(gate, that.gate) && state == that.state && memory == that.memory && java.util.Objects.equals(settings, that.settings);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + type;
            result = 31 * result + color;
            result = 31 * result + rotation;
            result = 31 * result + shape;
            result = 31 * result + Long.hashCode(deadline);
            result = 31 * result + java.util.Objects.hashCode(gate);
            result = 31 * result + state;
            result = 31 * result + memory;
            result = 31 * result + java.util.Objects.hashCode(settings);
            return result;
        }

        @Override public String toString() {
            return "FacePart[type=" + type + ", " + "color=" + color + ", " + "rotation=" + rotation + ", " + "shape=" + shape + ", " + "deadline=" + deadline + ", " + "gate=" + gate + ", " + "state=" + state + ", " + "memory=" + memory + ", " + "settings=" + settings + "]";
        }

    public FacePart(int type, int color, int rotation, int shape, long deadline, GateLogic gate, int state, int memory) {
        this(type, color, rotation, shape, deadline, gate, state, memory,
                gate == null ? GateLogic.Settings.NONE : gate.defaults());
    }

    public FacePart(int type, int color, int rotation, int shape, long deadline, GateLogic gate, int state) {
        this(type, color, rotation, shape, deadline, gate, state, 0);
    }

    public FacePart(int type, int color, int rotation, int shape, long deadline) {
        this(type, color, rotation, shape, deadline, null, 0);
    }

    public static final int GATE = 3;

    static FacePart gate(int id, int rotation) {
        return new FacePart(GATE, -1, rotation, 0, 0, GateLogic.byId(id), 0);
    }

    FacePart withState(GateLogic.State next) {
        return new FacePart(type, color, rotation, shape, next.deadline(), gate, next.bits() & 255, next.memory(), next.settings());
    }

    GateLogic.State logicState() {
        return new GateLogic.State(state, deadline, memory, settings);
    }

    FacePart configure(boolean sneaking) {
        return new FacePart(type, color, sneaking ? rotation : (rotation + 1) & 3,
                sneaking ? gate.cycle(shape) : shape, deadline, gate, state, memory, settings);
    }

    boolean acceptsPort(int face, int direction) {
        if (gate == null) return true;
        int ports = gate.inputs(shape) | gate.outputs(shape);
        return (ports & GateLogic.port(face, rotation, direction)) != 0;
    }

    boolean wireless() { return gate == GateLogic.TRANSMITTER || gate == GateLogic.RECEIVER; }
    int frequency() { return wireless() ? settings.max() : -1; }
    FacePart wireless(int frequency, int level) {
        return withState(new GateLogic.State(level > 0 ? 16 : 0, -1, level, GateLogic.Settings.period(frequency)));
    }

    int gateOutput(int face, int direction) {
        if (gate == null) return 0;
        int bit = GateLogic.port(face, rotation, direction);
        if (gate == GateLogic.COMPARATOR || gate == GateLogic.RECEIVER) return bit == 1 ? memory & 15 : 0;
        return ((state >>> 4) & gate.outputs(shape) & bit) != 0 ? 15 : 0;
    }

    public static final int PLACEHOLDER = 0;
    public static final int RED_ALLOY = 1;

    public static final int INSULATED = 2;
    public static final java.util.List<String> COLORS = Java8.list(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");

    public static boolean validColor(int color) {
        return color >= 0 && color < COLORS.size();
    }

    public static FacePart insulated(int color) {
        return new FacePart(INSULATED, Java8.checkIndex(color, COLORS.size()), 0, 0, -1);
    }

    public int conductionMask() {
        return type == RED_ALLOY ? 0x1F : type == INSULATED ? 0xF : 0;
    }

    public boolean wire() {
        return type == RED_ALLOY || type == INSULATED;
    }

    public static FacePart create(int type) {
        if (type == INSULATED) return insulated(0);
        return new FacePart(type, -1, 0, 0, -1);
    }

    public ItemStack stack() {
        if (type == GATE) {
            ItemStack stack = new ItemStack(SlimGates.GATE, 1, gate.id);
            if (gate == GateLogic.RECEIVER && frequency() >= 0) WirelessLink.writeFrequency(stack, frequency());
            return stack;
        }
        if (type == INSULATED) return new ItemStack(SlimGates.INSULATED_WIRE, 1, color);
        return new ItemStack(type == RED_ALLOY ? SlimGates.RED_ALLOY_WIRE : SlimGates.PLACEHOLDER);
    }

    FacePart resume(long now, long day, long elapsed) {
        if (gate == GateLogic.SEQUENCER)
            return withState(GateLogic.sequence(shape, settings.max(), now, day));
        if (gate == GateLogic.COUNTER && deadline < 0)
            return withState(new GateLogic.State((GateLogic.counterOutput(settings) << 4) | (state & 15), -1, settings));
        if (gate == GateLogic.TIMER && elapsed < 0 && deadline < 0 && state == 0)
            return withState(new GateLogic.State(0, now + settings.max(), settings));
        if (gate == GateLogic.TIMER && elapsed >= 0 && state < 16) {
            long due = now + Math.max(0, settings.max() - elapsed);
            return withState(new GateLogic.State(state, due, settings));
        }
        return this;
    }

    NBTTagCompound save() { return save(0); }

    NBTTagCompound save(long now) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Type", type);
        tag.setInteger("Color", color);
        tag.setInteger("Rotation", rotation);
        tag.setInteger("Shape", shape);
        tag.setLong("Deadline", deadline);
        if (gate != null) {
            tag.setInteger("Gate", gate.id);
            tag.setByte("State", (byte) state);
            if (gate == GateLogic.TIMER || gate == GateLogic.SEQUENCER)
                tag.setInteger("PointerMax", settings.max());
            if (gate == GateLogic.TIMER) tag.setLong("Elapsed", GateLogic.elapsed(logicState(), now));
            if (gate == GateLogic.COUNTER) {
                tag.setInteger("Value", settings.value());
                tag.setInteger("Max", settings.max());
                tag.setInteger("Incr", settings.incr());
                tag.setInteger("Decr", settings.decr());
            }
            if (wireless()) {
                tag.setInteger("Frequency", frequency());
                tag.setByte("WirelessLevel", (byte) memory);
            }
            if (gate == GateLogic.COMPARATOR) tag.setShort("State2", (short) memory);
            if (gate == GateLogic.RS_LATCH || gate == GateLogic.TOGGLE_LATCH)
                tag.setByte("State2", (byte) memory);
        }
        return tag;
    }

    static FacePart load(NBTTagCompound tag) {
        int type = tag.getInteger("Type");
        if (!tag.hasKey("Type", 3) || type < PLACEHOLDER || type > GATE) return null;
        if (type == GATE) {
            int id = tag.getInteger("Gate");
            int shape = tag.getInteger("Shape");
            if (!tag.hasKey("Gate", 3) || !GateLogic.valid(id) || shape < 0 || shape >= GateLogic.byId(id).shapes()) return null;
            GateLogic gate = GateLogic.byId(id);
            GateLogic.Settings settings = gate.defaults();
            if (gate == GateLogic.TRANSMITTER || gate == GateLogic.RECEIVER) {
                int frequency = tag.hasKey("Frequency") ? WirelessLink.validFrequency(tag.getInteger("Frequency")) : -1;
                return new FacePart(GATE, -1, tag.getInteger("Rotation") & 3, 0, -1, gate,
                        tag.getByte("WirelessLevel") == 0 ? 0 : 16,
                        Java8.clamp(tag.getByte("WirelessLevel"), 0, 15), GateLogic.Settings.period(frequency));
            }
            if (gate == GateLogic.COUNTER && tag.hasKey("Max")) {
                int limit = Java8.clamp(tag.getInteger("Max"), 1, 32767);
                settings = new GateLogic.Settings(limit, Java8.clamp(tag.getInteger("Value"),0,limit),
                        Java8.clamp(tag.getInteger("Incr"),1,32767), Java8.clamp(tag.getInteger("Decr"),1,32767));
            }
            if ((gate == GateLogic.TIMER || gate == GateLogic.SEQUENCER) && tag.hasKey("PointerMax")) {
                int max = Math.max(gate == GateLogic.TIMER ? 2 : 4,tag.getInteger("PointerMax"));
                settings = GateLogic.Settings.period(gate == GateLogic.TIMER ? Math.min(max,Integer.MAX_VALUE-2) : max);
            }
            return new FacePart(GATE, -1, tag.getInteger("Rotation") & 3, shape,
                    tag.hasKey("Deadline") ? tag.getLong("Deadline") : -1,
                    gate, Byte.toUnsignedInt(tag.getByte("State")),
                    gate == GateLogic.COMPARATOR ? Short.toUnsignedInt(tag.getShort("State2"))
                            : Byte.toUnsignedInt(tag.getByte("State2")), settings);
        }
        if (type == INSULATED && (!tag.hasKey("Color", 3) || !validColor(tag.getInteger("Color")))) return null;
        return new FacePart(type, tag.hasKey("Color") ? tag.getInteger("Color") : -1,
                tag.getInteger("Rotation") & 3, tag.getInteger("Shape"),
                tag.hasKey("Deadline") ? tag.getLong("Deadline") : -1);
    }
}
