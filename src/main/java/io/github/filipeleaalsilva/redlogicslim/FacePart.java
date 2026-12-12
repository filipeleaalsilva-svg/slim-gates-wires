package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public record FacePart(int type, int color, int rotation, int shape, long deadline) {
    public static final int PLACEHOLDER = 0;

    public static FacePart placeholder() {
        return new FacePart(PLACEHOLDER, -1, 0, 0, -1);
    }

    public ItemStack stack() {
        return new ItemStack(RedLogicSlim.PLACEHOLDER, 1, type);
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
        if (!tag.hasKey("Type", 3) || tag.getInteger("Type") != PLACEHOLDER) return null;
        return new FacePart(PLACEHOLDER, tag.hasKey("Color") ? tag.getInteger("Color") : -1,
                tag.getInteger("Rotation") & 3, tag.getInteger("Shape"),
                tag.hasKey("Deadline") ? tag.getLong("Deadline") : -1);
    }
}
