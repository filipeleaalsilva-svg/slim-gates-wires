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
    private record Entry(Node slot, FacePart part, long order) {}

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
