package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public record FacePart(int type, int color, int rotation, int shape, long deadline) {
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
        return tag;
    }

    static FacePart load(NBTTagCompound tag) {
        int type = tag.getInteger("Type");
        if (!tag.hasKey("Type", 3) || type < PLACEHOLDER || type > INSULATED) return null;
        if (type == INSULATED && (!tag.hasKey("Color", 3) || !validColor(tag.getInteger("Color")))) return null;
        return new FacePart(type, tag.hasKey("Color") ? tag.getInteger("Color") : -1,
                tag.getInteger("Rotation") & 3, tag.getInteger("Shape"),
                tag.hasKey("Deadline") ? tag.getLong("Deadline") : -1);
    }
}
