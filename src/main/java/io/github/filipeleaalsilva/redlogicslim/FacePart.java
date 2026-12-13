package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public record FacePart(int type, int color, int rotation, int shape, long deadline, GateLogic gate, int state, int memory) {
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
        return new FacePart(type, color, rotation, shape, next.deadline(), gate, next.bits() & 255, next.memory());
    }

    GateLogic.State logicState() {
        return new GateLogic.State(state, deadline, memory);
    }

    FacePart configure(boolean sneaking) {
        return new FacePart(type, color, sneaking ? rotation : (rotation + 1) & 3,
                sneaking ? gate.cycle(shape) : shape, deadline, gate, state, memory);
    }

    boolean acceptsPort(int face, int direction) {
        if (gate == null) return true;
        int ports = gate.inputs(shape) | gate.outputs(shape);
        return (ports & GateLogic.port(face, rotation, direction)) != 0;
    }

    int gateOutput(int face, int direction) {
        if (gate == null) return 0;
        int bit = GateLogic.port(face, rotation, direction);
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

    NBTTagCompound save() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Type", type);
        tag.setInteger("Color", color);
        tag.setInteger("Rotation", rotation);
        tag.setInteger("Shape", shape);
        tag.setLong("Deadline", deadline);
        if (gate != null) {
            tag.setInteger("Gate", gate.id);
            tag.setByte("State", (byte) state);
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
            return new FacePart(GATE, -1, tag.getInteger("Rotation") & 3, shape,
                    tag.hasKey("Deadline") ? tag.getLong("Deadline") : -1,
                    GateLogic.byId(id), Byte.toUnsignedInt(tag.getByte("State")), Byte.toUnsignedInt(tag.getByte("State2")));
        }
        if (type == INSULATED && (!tag.hasKey("Color", 3) || !validColor(tag.getInteger("Color")))) return null;
        return new FacePart(type, tag.hasKey("Color") ? tag.getInteger("Color") : -1,
                tag.getInteger("Rotation") & 3, tag.getInteger("Shape"),
                tag.hasKey("Deadline") ? tag.getLong("Deadline") : -1);
    }
}
