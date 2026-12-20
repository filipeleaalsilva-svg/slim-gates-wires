package io.github.filipeleaalsilva_svg.slimgates;


/** Face indices follow EnumFacing: down, up, north, south, west, east. */
public final class FaceRules {
    private static final int[][] TANGENTS = {
            {3, 4, 2, 5}, {3, 5, 2, 4},
            {1, 5, 0, 4}, {1, 4, 0, 5},
            {1, 2, 0, 3}, {1, 3, 0, 2}
    };

    private FaceRules() {}

    public static int bit(int face) {
        return 1 << Java8.checkIndex(face, 6);
    }

    public static int tangent(int face, int absolute) {
        return TANGENTS[face][absolute];
    }

    public static int absolute(int local, int rotation) {
        return (local + rotation + 2) & 3;
    }

    public static int local(int absolute, int rotation) {
        return (absolute + 6 - rotation) & 3;
    }

    public static boolean supports(String blockId, boolean solidFace, boolean gate) {
        if (solidFace) return true;
        switch (blockId) {
            case "minecraft:glowstone": case "minecraft:piston": case "minecraft:sticky_piston": case "minecraft:piston_extension": return true;
            case "minecraft:glass": return gate;
            default: return false;
        }
    }
}
