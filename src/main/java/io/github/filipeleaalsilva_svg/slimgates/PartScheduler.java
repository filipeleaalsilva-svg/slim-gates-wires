package io.github.filipeleaalsilva_svg.slimgates;

import io.github.filipeleaalsilva_svg.slimgates.Connections.Node;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.BiConsumer;
import java.util.function.Function;
/** Server-thread queue. Entries belong to one loaded instance of a face part. */
final class PartScheduler {
    private static final class Entry {
        private final Node slot;
        private final FacePart part;
        private final long order;

        private Entry(Node slot, FacePart part, long order) {
            this.slot = slot;
            this.part = part;
            this.order = order;
        }

        public Node slot() { return slot; }

        public FacePart part() { return part; }

        public long order() { return order; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Entry)) return false;
            Entry that = (Entry) other;
            return java.util.Objects.equals(slot, that.slot) && java.util.Objects.equals(part, that.part) && order == that.order;
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(slot);
            result = 31 * result + java.util.Objects.hashCode(part);
            result = 31 * result + Long.hashCode(order);
            return result;
        }

        @Override public String toString() {
            return "Entry[slot=" + slot + ", " + "part=" + part + ", " + "order=" + order + "]";
        }
}

    private final PriorityQueue<Entry> queue = new PriorityQueue<>(Comparator
            .comparingLong((Entry e) -> e.part.deadline()).thenComparingLong(Entry::order));
    private final Map<Node, Entry> pending = new HashMap<>();
    private long sequence;

    void schedule(BlockPos pos, EnumFacing face, FacePart part) {
        Node slot = new Node(pos.toImmutable(), face);
        Entry old = pending.get(slot);
        if (old != null && old.part == part) return;
        if (old != null) {
            queue.remove(old);
            pending.remove(slot);
        }
        if (part == null || part.deadline() < 0) return;
        Entry entry = new Entry(slot, part, sequence++);
        pending.put(slot, entry);
        queue.add(entry);
    }

    boolean isEmpty() {
        return queue.isEmpty();
    }

    void runDue(long now, Function<Node, FacePart> current, BiConsumer<Node, FacePart> fire) {
        while (!queue.isEmpty() && queue.peek().part.deadline() <= now) {
            Entry entry = queue.remove();
            pending.remove(entry.slot);
            if (current.apply(entry.slot) == entry.part) fire.accept(entry.slot, entry.part);
        }
    }
}
