package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public record FacePart(int type, int color, int rotation, int shape, long deadline, GateLogic gate,
                       int state, int memory, GateLogic.Settings settings) {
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

    int gateOutput(int face, int direction) {
        if (gate == null) return 0;
        int bit = GateLogic.port(face, rotation, direction);
        if (gate == GateLogic.COMPARATOR) return bit == 1 ? memory & 15 : 0;
        return ((state >>> 4) & gate.outputs(shape) & bit) != 0 ? 15 : 0;
    }

    public static final int PLACEHOLDER = 0;
    public static final int RED_ALLOY = 1;

    public static final int INSULATED = 2;
    public static final java.util.List<String> COLORS = java.util.List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");

    public static boolean validColor(int color) {
        return color >= 0 && color < COLORS.size();
    }

    public static FacePart insulated(int color) {
        return new FacePart(INSULATED, java.util.Objects.checkIndex(color, COLORS.size()), 0, 0, -1);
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
        if (type == GATE) return new ItemStack(RedLogicSlim.GATE, 1, gate.id);
        if (type == INSULATED) return new ItemStack(RedLogicSlim.INSULATED_WIRE, 1, color);
        return new ItemStack(type == RED_ALLOY ? RedLogicSlim.RED_ALLOY_WIRE : RedLogicSlim.PLACEHOLDER);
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
            if (gate == GateLogic.COUNTER && tag.hasKey("Max")) {
                int limit = Math.clamp(tag.getInteger("Max"), 1, 32767);
                settings = new GateLogic.Settings(limit, Math.clamp(tag.getInteger("Value"),0,limit),
                        Math.clamp(tag.getInteger("Incr"),1,32767), Math.clamp(tag.getInteger("Decr"),1,32767));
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
