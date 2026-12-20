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

    private record Work<N>(N node, N from, Mode mode) {}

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
        return Math.clamp(level, 0, 15) * 17;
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
