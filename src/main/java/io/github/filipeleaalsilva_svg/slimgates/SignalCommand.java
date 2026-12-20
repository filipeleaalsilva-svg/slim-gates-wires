package io.github.filipeleaalsilva_svg.slimgates;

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
    @Override public String getUsage(ICommandSender sender) { return "/redlogicslim signal | /redlogicslim stats | /redlogicslim set <max|incr|decr|valor> <valor>"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP player && super.checkPermission(server, sender)
                && (!server.isDedicatedServer()
                || server.getPlayerList().getOppedPlayers().getEntry(player.getGameProfile()) != null);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 1 && args[0].equals("stats")) {
            sender.sendMessage(new TextComponentString(WireTicks.stats()));
            return;
        }
        boolean edit = args.length == 3 && args[0].equals("set");
        if (!edit && (args.length != 1 || !args[0].equals("signal"))) throw new WrongUsageException(getUsage(sender));
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        RayTraceResult hit = FaceBlock.aimedBlock(player.world, player);
        if (hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.subHit >= 0 && hit.subHit < 6
                && player.world.getTileEntity(hit.getBlockPos()) instanceof FaceTile tile) {
            EnumFacing face = EnumFacing.byIndex(hit.subHit);
            FacePart part = tile.get(face);
            if (part != null && part.gate() != null) {
                if (edit) {
                    int value = parseInt(args[2]);
                    try {
                        part = tile.edit(face,args[1],value);
                    } catch (IllegalArgumentException ex) {
                        throw new CommandException("Campo inválido para este portão.");
                    }
                }
                var cfg = part.settings();
                sender.sendMessage(new TextComponentString("gate=" + part.gate() + " id=" + part.gate().id
                        + " face=" + face.getName() + " shape=" + part.shape() + " rotation=" + part.rotation()
                        + " in=" + (part.state() & 15) + " out=" + (part.state() >>> 4)
                        + switch (part.gate()) {
                            case REPEATER -> " index=" + part.shape() + " delay=" + part.gate().delay(part.shape());
                            case COMPARATOR -> " A=" + GateLogic.rear(part.memory()) + " B=" + GateLogic.sides(part.memory())
                                    + " analog=" + (part.memory() & 15);
                            case TIMER -> " max=" + (cfg.max()+2) + " pointer_max=" + cfg.max()
                                    + " elapsed=" + GateLogic.elapsed(part.logicState(), player.world.getTotalWorldTime());
                            case SEQUENCER -> " max=" + cfg.max() + " day=" + player.world.getWorldTime();
                            case COUNTER -> " valor=" + cfg.value() + " max=" + cfg.max()
                                    + " incr=" + cfg.incr() + " decr=" + cfg.decr();
                            case RANDOMIZER, PULSE -> " delay=2";
                            case RS_LATCH, TOGGLE_LATCH -> " memory=" + part.memory() + " delay=2";
                            default -> "";
                        }
                        + " deadline=" + part.deadline()));
                return;
            }
            if (edit) throw new CommandException("Mire em um portão configurável.");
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
