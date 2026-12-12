package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

/** One queue per server world. Use the part's deadline and compare identity with == on dispatch. */
public interface PartScheduler {
    void schedule(BlockPos pos, EnumFacing face, FacePart part);
}
