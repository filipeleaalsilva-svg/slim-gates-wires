package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IUnlistedProperty;
import java.util.List;
/** Immutable input for chunk rendering, published as a unit after each update. */
public final class FaceSnapshot {
        private final List<Slot> slots;

        public FaceSnapshot(List<Slot> slots) {
        slots = Java8.copyOf(slots);

            this.slots = slots;
        }

        public List<Slot> slots() { return slots; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof FaceSnapshot)) return false;
            FaceSnapshot that = (FaceSnapshot) other;
            return java.util.Objects.equals(slots, that.slots);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(slots);
            return result;
        }

        @Override public String toString() {
            return "FaceSnapshot[slots=" + slots + "]";
        }

    public static final FaceSnapshot EMPTY = new FaceSnapshot(java.util.Collections.emptyList());
    public static final IUnlistedProperty<FaceSnapshot> PROPERTY = new IUnlistedProperty<FaceSnapshot>() {
        @Override public String getName() { return "faces"; }
        @Override public boolean isValid(FaceSnapshot value) { return value != null; }
        @Override public Class<FaceSnapshot> getType() { return FaceSnapshot.class; }
        @Override public String valueToString(FaceSnapshot value) { return value.toString(); }
    };



    public static final class Slot {
        private final EnumFacing face;
        private final FacePart part;
        private final int connections;
        private final int signal;

        public Slot(EnumFacing face, FacePart part, int connections, int signal) {
            this.face = face;
            this.part = part;
            this.connections = connections;
            this.signal = signal;
        }

        public EnumFacing face() { return face; }

        public FacePart part() { return part; }

        public int connections() { return connections; }

        public int signal() { return signal; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Slot)) return false;
            Slot that = (Slot) other;
            return java.util.Objects.equals(face, that.face) && java.util.Objects.equals(part, that.part) && connections == that.connections && signal == that.signal;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(face);
            result = 31 * result + java.util.Objects.hashCode(part);
            result = 31 * result + connections;
            result = 31 * result + signal;
            return result;
        }

        @Override public String toString() {
            return "Slot[face=" + face + ", " + "part=" + part + ", " + "connections=" + connections + ", " + "signal=" + signal + "]";
        }
}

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
            boolean blocked = false;
            for (int r = 0; r < 4; r++) {
                if (FaceRules.tangent(slot.face.getIndex(), r) != direction.getIndex()) continue;
                int contact = slot.connections >>> r;
                blocked = (contact & Connections.BLOCKED) != 0;
                internal = (contact & Connections.INTERNAL) != 0;
                connected = (contact & (Connections.STRAIGHT | Connections.CORNER)) != 0;
                break;
            }
            if (!blocked && !internal && (alloy || connected)) weak = Math.max(weak, level);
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
