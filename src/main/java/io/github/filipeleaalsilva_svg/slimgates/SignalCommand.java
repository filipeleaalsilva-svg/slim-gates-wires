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
    @Override public String getName() { return SlimGates.ID; }
    @Override public String getUsage(ICommandSender sender) { return "/slimgates signal | /slimgates stats | /slimgates set <max|incr|decr|valor> <valor>"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        if (!(sender instanceof EntityPlayerMP)) return false;
        EntityPlayerMP player = (EntityPlayerMP) sender;
        return super.checkPermission(server, sender)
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
        FaceTile tile = hit == null ? null : FaceTile.at(player.world, hit.getBlockPos());
        if (hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.subHit >= 0 && hit.subHit < 6
                && tile != null) {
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
                GateLogic.Settings cfg = part.settings();
                final FacePart selected = part;
                sender.sendMessage(new TextComponentString("gate=" + part.gate() + " id=" + part.gate().id
                        + " face=" + face.getName() + " shape=" + part.shape() + " rotation=" + part.rotation()
                        + " in=" + (part.state() & 15) + " out=" + (part.state() >>> 4)
                        + details(selected, cfg, player)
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
    private static String details(FacePart selected, GateLogic.Settings cfg, EntityPlayerMP player) {
        switch (selected.gate()) {
            case REPEATER: return " index=" + selected.shape() + " delay=" + selected.gate().delay(selected.shape());
            case COMPARATOR: return " A=" + GateLogic.rear(selected.memory()) + " B=" + GateLogic.sides(selected.memory())
                                    + " analog=" + (selected.memory() & 15);
            case TIMER: return " max=" + (cfg.max()+2) + " pointer_max=" + cfg.max()
                                    + " elapsed=" + GateLogic.elapsed(selected.logicState(), player.world.getTotalWorldTime());
            case SEQUENCER: return " max=" + cfg.max() + " day=" + player.world.getWorldTime();
            case COUNTER: return " valor=" + cfg.value() + " max=" + cfg.max()
                                    + " incr=" + cfg.incr() + " decr=" + cfg.decr();
            case RANDOMIZER: case PULSE: return " delay=2";
            case RS_LATCH: case TOGGLE_LATCH: return " memory=" + selected.memory() + " delay=2";
            default: return "";
        }
    }
}
