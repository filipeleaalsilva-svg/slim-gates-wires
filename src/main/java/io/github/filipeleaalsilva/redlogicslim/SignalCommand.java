package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentString;

final class SignalCommand extends CommandBase {
    @Override public String getName() { return RedLogicSlim.ID; }
    @Override public String getUsage(ICommandSender sender) { return "/redlogicslim signal"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP player && super.checkPermission(server, sender)
                && (!server.isDedicatedServer()
                || server.getPlayerList().getOppedPlayers().getEntry(player.getGameProfile()) != null);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 1 || !args[0].equals("signal")) throw new WrongUsageException(getUsage(sender));
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        RayTraceResult hit = FaceBlock.aimedBlock(player.world, player);
        if (hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.subHit >= 0 && hit.subHit < 6
                && player.world.getTileEntity(hit.getBlockPos()) instanceof FaceTile tile) {
            EnumFacing face = EnumFacing.byIndex(hit.subHit);
            FacePart part = tile.get(face);
            if (part != null && part.gate() != null) {
                sender.sendMessage(new TextComponentString("gate=" + part.gate() + " id=" + part.gate().id
                        + " face=" + face.getName() + " shape=" + part.shape() + " rotation=" + part.rotation()
                        + " in=" + (part.state() & 15) + " out=" + (part.state() >>> 4)
                        + switch (part.gate()) {
                            case REPEATER -> " index=" + part.shape() + " delay=" + part.gate().delay(part.shape());
                            case PULSE -> " delay=2";
                            case RS_LATCH, TOGGLE_LATCH -> " memory=" + part.memory() + " delay=2";
                            default -> "";
                        }
                        + " deadline=" + part.deadline()));
                return;
            }
            if (part != null && part.wire()) {
                int signal = tile.signal(face);
                String type = part.type() == FacePart.INSULATED
                        ? "insulated_wire color=" + FacePart.COLORS.get(part.color()) + " meta=" + part.color()
                        : "red_alloy_wire color=none";
                sender.sendMessage(new TextComponentString("type=" + type + " signal=" + signal
                        + " vanilla=" + WireSignal.level(signal) + " face=" + face.getName()));
                return;
            }
        }
        throw new CommandException("Mire em um fio ou portão.");
    }
}
