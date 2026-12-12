package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.util.EnumFacing;
import org.junit.Test;

import static io.github.filipeleaalsilva.redlogicslim.FacePart.*;
import static net.minecraft.util.EnumFacing.*;
import static org.junit.Assert.*;

public class InsulatedTest {
    @Test public void woolMetadataSurvivesNbt() {
        for (int i = 0; i < 16; i++) {
            FacePart part = insulated(i);
            assertEquals(part, load(part.save()));
        }
        var malformed = insulated(0).save();
        malformed.setInteger("Color", 16);
        assertNull(load(malformed));
        malformed.removeTag("Color");
        assertNull(load(malformed));
    }

    @Test public void selectionAndOcclusionUseDistinctBounds() {
        assertEquals(3 / 16.0 - .005, FaceBounds.selection(DOWN, INSULATED).maxY, 1e-9);
        assertEquals(2 / 16.0 - .005, FaceBounds.selection(DOWN, RED_ALLOY).maxY, 1e-9);
        assertEquals(.25, FaceBounds.occlusion(DOWN, INSULATED).minX, 0);
        for (EnumFacing a : values()) for (EnumFacing b : values()) {
            assertEquals(a == b, FaceBounds.occlusion(a, INSULATED).intersects(FaceBounds.occlusion(b, INSULATED)));
        }
    }
}
