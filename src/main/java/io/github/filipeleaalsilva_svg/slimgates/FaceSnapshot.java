package io.github.filipeleaalsilva_svg.slimgates;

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

    // Low nibble weak, high nibble strong. Direction points from the wire to the receiver.
    int power(EnumFacing direction) {
        int weak = 0, strong = 0;
        for (Slot slot : slots) {
            int output = slot.part.gateOutput(slot.face.getIndex(), direction.getIndex());
            weak = Math.max(weak,output);
            strong = Math.max(strong,output);
            if (!slot.part.wire()) continue;
            int level = WireSignal.level(slot.signal);
            boolean alloy = slot.part.type() == FacePart.RED_ALLOY;
            if (alloy && slot.face == direction) strong = Math.max(strong,level);
            boolean connected = false;
            boolean internal = false;
            for (int r = 0; r < 4; r++) {
                if (FaceRules.tangent(slot.face.getIndex(), r) != direction.getIndex()) continue;
                int contact = slot.connections >>> r;
                internal = (contact & Connections.INTERNAL) != 0;
                connected = (contact & (Connections.STRAIGHT | Connections.CORNER)) != 0;
                break;
            }
            if (!internal && (alloy || connected)) weak = Math.max(weak, level);
        }
        return strong << 4 | weak;
    }

    public int signal(int face) {
        for (Slot slot : slots) {
            if (slot.face().getIndex() == face) return slot.signal();
        }
        return 0;
    }
}
