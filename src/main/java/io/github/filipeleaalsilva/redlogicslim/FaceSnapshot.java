package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IUnlistedProperty;

import java.util.List;

/** Immutable input for chunk rendering, published as a unit after each update. */
public record FaceSnapshot(List<Slot> slots) {
    public static final FaceSnapshot EMPTY = new FaceSnapshot(List.of());
    public static final IUnlistedProperty<FaceSnapshot> PROPERTY = new IUnlistedProperty<>() {
        @Override public String getName() { return "faces"; }
        @Override public boolean isValid(FaceSnapshot value) { return value != null; }
        @Override public Class<FaceSnapshot> getType() { return FaceSnapshot.class; }
        @Override public String valueToString(FaceSnapshot value) { return value.toString(); }
    };

    public FaceSnapshot {
        slots = List.copyOf(slots);
    }

    public record Slot(EnumFacing face, FacePart part, int connections, int signal) {}

    public int signal(int face) {
        for (Slot slot : slots) {
            if (slot.face().getIndex() == face) return slot.signal();
        }
        return 0;
    }
}
