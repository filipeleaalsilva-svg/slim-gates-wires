package io.github.filipeleaalsilva_svg.slimgates;

import java.util.*;
/** One server turn. Intermediate zeroes exist only in the working set. */
final class WireSignal<N> {
    enum Mode { RISING, DROPPING, FORCE, FORCED }
    interface Graph<N> {
        int signal(N node);
        int source(N node);
        List<N> neighbors(N node);
    }

    private static final class Work<N> {
        private final N node;
        private final N from;
        private final Mode mode;

        private Work(N node, N from, Mode mode) {
            this.node = node;
            this.from = from;
            this.mode = mode;
        }

        public N node() { return node; }

        public N from() { return from; }

        public Mode mode() { return mode; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Work<?>)) return false;
            Work<?> that = (Work<?>) other;
            return java.util.Objects.equals(node, that.node) && java.util.Objects.equals(from, that.from) && java.util.Objects.equals(mode, that.mode);
        }

        @Override public int hashCode() {
            int result = 1;
            result = 31 * result + java.util.Objects.hashCode(node);
            result = 31 * result + java.util.Objects.hashCode(from);
            result = 31 * result + java.util.Objects.hashCode(mode);
            return result;
        }

        @Override public String toString() {
            return "Work[node=" + node + ", " + "from=" + from + ", " + "mode=" + mode + "]";
        }
}

    private final Graph<N> graph;
    private final Map<N, Integer> values = new LinkedHashMap<>();
    private final ArrayDeque<Work<N>> queue = new ArrayDeque<>();
    private final Set<N> restart = new LinkedHashSet<>();

    WireSignal(Graph<N> graph) {
        this.graph = graph;
    }

    static int level(int signal) {
        return (signal + 16) / 17;
    }

    static int vanilla(int level) {
        return Java8.clamp(level, 0, 15) * 17;
    }

    static int input(FacePart part, int face, int map, int[] levels) {
        int level = part.type() == FacePart.RED_ALLOY ? levels[face] : 0;
        for (int r = 0; r < 4; r++) {
            if ((map & Connections.STRAIGHT << r) != 0) {
                level = Math.max(level, levels[FaceRules.tangent(face, r)]);
            }
        }
        return vanilla(level);
    }

    private int read(N node) {
        Integer value = values.get(node);
        return value == null ? graph.signal(node) : value;
    }

    Map<N, Integer> settle(Map<N, Mode> seeds) {
        seeds.forEach((node, mode) -> queue.add(new Work<>(node, null, mode)));
        while (!queue.isEmpty()) {
            step(queue.remove());
            if (queue.isEmpty()) {
                for (N node : restart) queue.add(new Work<>(node, null, Mode.RISING));
                restart.clear();
            }
        }
        values.entrySet().removeIf(e -> graph.signal(e.getKey()) == e.getValue());
        return values;
    }

    private void step(Work<N> work) {
        N node = work.node;
        int old = read(node);
        if (old == 0 && work.mode == Mode.DROPPING) return;
        List<N> neighbors = graph.neighbors(node);
        int next = graph.source(node);
        for (N other : neighbors) next = Math.max(next, read(other) - 1);

        Mode send;
        if (next < old) {
            values.put(node, 0);
            if (next > 0) restart.add(node);
            send = Mode.DROPPING;
        } else if (next > old) {
            values.put(node, next);
            send = Mode.RISING;
        } else if (work.mode == Mode.FORCE) {
            send = Mode.FORCED;
        } else {
            if (work.mode == Mode.DROPPING && work.from != null) {
                queue.add(new Work<>(work.from, node, Mode.RISING));
            }
            return;
        }
        for (N other : neighbors) {
            if (!other.equals(work.from) || work.mode == Mode.DROPPING && send == Mode.RISING) {
                queue.add(new Work<>(other, node, send));
            }
        }
    }
}
