package io.github.filipeleaalsilva_svg.slimgates;

import mcjty.theoneprobe.api.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import java.util.function.Function;

/** Loaded by TOP through IMC only when the optional mod is present. */
public final class ProbeIntegration implements Function<ITheOneProbe, Void>, IProbeInfoProvider {
    @Override public Void apply(ITheOneProbe probe) {
        probe.registerProvider(this);
        return null;
    }

    @Override public String getID() { return SlimGates.ID + ":wireless"; }

    @Override public void addProbeInfo(ProbeMode mode, IProbeInfo info, EntityPlayer player,
                                       World world, IBlockState state, IProbeHitData data) {
        if (state.getBlock() != SlimGates.CONTAINER || world.isRemote) return;
        // TOP supplies the block position, but not the multipart subHit.
        RayTraceResult hit = FaceBlock.aimedBlock(world, player);
        if (hit == null || !data.getPos().equals(hit.getBlockPos()) || hit.subHit < 0 || hit.subHit >= 6) return;
        FaceTile tile = FaceTile.at(world, data.getPos());
        if (tile == null) return;
        FacePart part = tile.get(EnumFacing.byIndex(hit.subHit));
        if (part == null || part.frequency() < 0) return;
        if (part.gate() == GateLogic.TRANSMITTER && !WirelessLink.get(world).visible(part.frequency())) return;
        TextComponentTranslation line = new TextComponentTranslation("message.slimgates.frequency", part.frequency());
        line.getStyle().setColor(TextFormatting.YELLOW);
        info.text(line);
    }
}
