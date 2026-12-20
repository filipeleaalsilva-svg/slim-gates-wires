package io.github.filipeleaalsilva_svg.slimgates;

public final class WireAppearance {
    public static final int NONE = 0, CORNER = 1, STRAIGHT = 2, INTERNAL = 3;

    private WireAppearance() {}

    /** Four two-bit arms. A bend owned by the remote face stops at this block's edge. */
    public static int shape(int connections) {
        int shape = 0;
        for (int r = 0; r < 4; r++) {
            int map = connections >>> r;
            int arm = NONE;
            if ((map & Connections.INTERNAL) != 0) arm = INTERNAL;
            else if ((map & Connections.DRAW_CORNER) != 0) arm = CORNER;
            else if ((map & (Connections.STRAIGHT | Connections.CORNER)) != 0) arm = STRAIGHT;
            shape |= arm << (2 * r);
        }
        return shape;
    }

    public static int color(int signal) {
        return (signal / 2 + 60) << 16;
    }
}
