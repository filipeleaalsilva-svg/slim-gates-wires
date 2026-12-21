package io.github.filipeleaalsilva_svg.slimgates;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;
public final class GateNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(SlimGates.ID);

    static void init() {
        CHANNEL.registerMessage(Handler.class, Press.class, 0, Side.SERVER);
        CHANNEL.registerMessage(ModeHandler.class, ToggleMode.class, 1, Side.SERVER);
    }

    public static void toggleMode() {
        CHANNEL.sendToServer(new ToggleMode());
    }

    public static final class ToggleMode implements IMessage {
        @Override public void fromBytes(ByteBuf buf) {}
        @Override public void toBytes(ByteBuf buf) {}
    }

    public static final class ModeHandler implements IMessageHandler<ToggleMode, IMessage> {
        @Override public IMessage onMessage(ToggleMode packet, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (!player.isEntityAlive() || player.isSpectator() || player.hasDisconnected()) return;
                net.minecraft.item.ItemStack tool = player.getHeldItemMainhand();
                if (tool.getItem() != SlimGates.SCREWDRIVER) tool = player.getHeldItemOffhand();
                if (tool.getItem() != SlimGates.SCREWDRIVER) return;
                Screwdriver.toggle(tool);
                player.inventory.markDirty();
                player.inventoryContainer.detectAndSendChanges();
            });
            return null;
        }
    }

    public static void send(GateAdjustment adjustment) {
        Press packet = new Press();
        packet.press = adjustment;
        CHANNEL.sendToServer(packet);
    }

    public static final class Press implements IMessage {
        GateAdjustment press;

        @Override public void fromBytes(ByteBuf buf) {
            if (buf.readableBytes() != 25) return;
            press = new GateAdjustment(buf.readInt(), BlockPos.fromLong(buf.readLong()), buf.readByte(),
                    buf.readByte(), buf.readLong(), buf.readByte(), buf.readShort());
        }

        @Override public void toBytes(ByteBuf buf) {
            buf.writeInt(press.dimension()).writeLong(press.pos().toLong()).writeByte(press.face())
                    .writeByte(press.gate()).writeLong(press.installation()).writeByte(press.row())
                    .writeShort(press.delta());
        }
    }

    public static final class Handler implements IMessageHandler<Press, IMessage> {
        @Override public IMessage onMessage(Press packet, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            if (packet.press != null)
                player.getServerWorld().addScheduledTask(() -> apply(player, packet.press));
            return null;
        }

        private static void apply(EntityPlayerMP player, GateAdjustment press) {
            BlockPos pos = press.pos();
            net.minecraft.world.WorldServer world = player.getServerWorld();
            if (!player.isEntityAlive() || player.isSpectator() || player.hasDisconnected()
                    || !press.reachable(player.dimension, player.getDistanceSqToCenter(pos))
                    || !world.isBlockLoaded(pos) || world.getBlockState(pos).getBlock() != SlimGates.CONTAINER
                    || !world.isBlockModifiable(player,pos)) return;
            FaceTile tile = FaceTile.at(world,pos);
            if (tile == null || tile.isInvalid()) return;
            EnumFacing face = EnumFacing.byIndex(press.face());
            FacePart part = tile.get(face);
            String field = press.field(part, tile.installation(face));
            if (field != null) tile.edit(face,field,press.requested(part));
        }
    }
}
