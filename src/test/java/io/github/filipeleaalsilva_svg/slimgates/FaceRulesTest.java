package io.github.filipeleaalsilva_svg.slimgates;

import org.junit.Test;

import static org.junit.Assert.*;

public class FaceRulesTest {
    @Test
    public void rotationsMatchReferenceAndRoundTrip() {
        String[] rings = {"SWNE", "SENW", "UEDW", "UWDE", "UNDS", "USDN"};
        for (int face = 0; face < 6; face++) {
            for (int r = 0; r < 4; r++) {
                int direction = FaceRules.tangent(face, r);
                assertEquals(rings[face].charAt(r), "DUNSWE".charAt(direction));
                assertEquals(direction ^ 1, FaceRules.tangent(face, (r + 2) % 4));
                for (int rotation = 0; rotation < 4; rotation++) {
                    int absolute = FaceRules.absolute(r, rotation);
                    assertEquals((r + rotation + 2) % 4, absolute);
                    assertEquals(r, FaceRules.local(absolute, rotation));
                }
            }
        }
    }

    @Test
    public void allOccupanciesKeepFacesIndependent() {
        for (int mask = 0; mask < 64; mask++) {
            for (int face = 0; face < 6; face++) {
                int bit = FaceRules.bit(face);
                assertEquals(1 << face, bit);
                assertEquals(mask & ~bit, (mask | bit) & ~bit);
                assertEquals(Integer.bitCount(mask) + ((mask & bit) == 0 ? 1 : 0),
                        Integer.bitCount(mask | bit));
            }
        }
        assertThrows(IndexOutOfBoundsException.class, () -> FaceRules.bit(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> FaceRules.bit(6));
    }

    @Test
    public void solidFacesAndExplicitExceptionsSupportBothKinds() {
        for (boolean gate : new boolean[]{false, true}) {
            assertTrue(FaceRules.supports("mod:solid", true, gate));
            assertFalse(FaceRules.supports("minecraft:air", false, gate));
            assertFalse(FaceRules.supports("mod:piston", false, gate));
            assertFalse(FaceRules.supports("minecraft:piston_head", false, gate));
            assertFalse(FaceRules.supports("minecraft:stained_glass", false, gate));
            assertEquals(gate, FaceRules.supports("minecraft:glass", false, gate));
            for (String id : new String[]{"glowstone", "piston", "sticky_piston", "piston_extension"}) {
                assertTrue(FaceRules.supports("minecraft:" + id, false, gate));
            }
        }
    }
}
