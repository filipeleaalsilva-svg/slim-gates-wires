package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Dimension-local channel reservations. Only loaded receivers are subscribed. */
public final class WirelessLink extends WorldSavedData {
    private static final String NAME = "slimgates_wireless";
    private static final String ITEM_FREQUENCY = "SlimGatesFrequency";
    private final Map<Integer, Channel> channels = new HashMap<>();
    private final Map<Integer, Set<Connections.Node>> receivers = new HashMap<>();

    private static final class Channel {
        final BlockPos pos;
        final EnumFacing face;
        int level;
        boolean linked;
        Channel(BlockPos pos, EnumFacing face, int level) {
            this.pos = pos.toImmutable(); this.face = face; this.level = level;
        }
        boolean owns(BlockPos p, EnumFacing f) { return pos.equals(p) && face == f; }
    }

    public WirelessLink() { super(NAME); }
    public WirelessLink(String name) { super(name); }

    static WirelessLink get(World world) {
        WirelessLink data = (WirelessLink) world.getPerWorldStorage().getOrLoadData(WirelessLink.class, NAME);
        if (data == null) {
            data = new WirelessLink();
            world.getPerWorldStorage().setData(NAME, data);
        }
        return data;
    }

    static int validFrequency(int frequency) { return frequency >= 0 && frequency < 256 ? frequency : -1; }

    boolean full() { return channels.size() == 256; }

    int reserve(BlockPos pos, EnumFacing face) {
        for (int i = 0; i < 256; i++) {
            if (!channels.containsKey(i)) {
                channels.put(i, new Channel(pos, face, 0));
                markDirty();
                return i;
            }
        }
        return -1;
    }

    boolean owns(int frequency, BlockPos pos, EnumFacing face) {
        Channel channel = channels.get(frequency);
        return channel != null && channel.owns(pos, face);
    }

    void linked(int frequency) {
        Channel channel = channels.get(frequency);
        if (channel != null && !channel.linked) {
            channel.linked = true;
            markDirty();
        }
    }

    boolean visible(int frequency) {
        Channel channel = channels.get(frequency);
        return channel != null && channel.linked;
    }

    int level(int frequency) {
        Channel channel = channels.get(frequency);
        return channel == null ? 0 : channel.level;
    }

    void update(World world, int frequency, BlockPos pos, EnumFacing face, int level) {
        Channel channel = channels.get(frequency);
        level = Java8.clamp(level, 0, 15);
        if (channel == null || !channel.owns(pos, face) || channel.level == level) return;
        channel.level = level;
        markDirty();
        notifyReceivers(world, frequency);
    }

    void release(World world, int frequency, BlockPos pos, EnumFacing face) {
        if (!owns(frequency, pos, face)) return;
        channels.remove(frequency);
        markDirty();
        notifyReceivers(world, frequency);
    }

    void subscribe(World world, int frequency, BlockPos pos, EnumFacing face) {
        if (validFrequency(frequency) < 0) return;
        linked(frequency);
        receivers.computeIfAbsent(frequency, k -> new HashSet<>()).add(new Connections.Node(pos.toImmutable(), face));

    }

    void unsubscribe(int frequency, BlockPos pos, EnumFacing face) {
        Set<Connections.Node> set = receivers.get(frequency);
        if (set == null) return;
        set.remove(new Connections.Node(pos, face));
        if (set.isEmpty()) receivers.remove(frequency);
    }

    private void notifyReceivers(World world, int frequency) {
        Set<Connections.Node> set = receivers.get(frequency);
        if (set == null) return;
        WireWorld view = new WireWorld(world);
        for (Connections.Node node : new HashSet<>(set)) {
            FaceTile tile = view.tile(node.pos());
            if (tile != null) tile.wirelessLevel(node.face(), frequency, level(frequency));
        }
    }

    public static int readFrequency(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey(ITEM_FREQUENCY)
                ? validFrequency(stack.getTagCompound().getInteger(ITEM_FREQUENCY)) : -1;
    }

    static void writeFrequency(ItemStack stack, int frequency) {
        if (validFrequency(frequency) < 0) { clearFrequency(stack); return; }
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound().setInteger(ITEM_FREQUENCY, frequency);
    }

    static void bindHeld(net.minecraft.entity.player.EntityPlayer player, net.minecraft.util.EnumHand hand, int frequency) {
        ItemStack held = player.getHeldItem(hand);
        if (held.getCount() == 1) writeFrequency(held, frequency);
        else {
            ItemStack bound = held.copy();
            bound.setCount(1);
            writeFrequency(bound, frequency);
            held.shrink(1);
            if (!player.inventory.addItemStackToInventory(bound)) player.dropItem(bound, false);
        }
        player.inventory.markDirty();
    }

    static void clearFrequency(ItemStack stack) {
        if (stack.hasTagCompound()) stack.getTagCompound().removeTag(ITEM_FREQUENCY);
    }

    @Override public void readFromNBT(NBTTagCompound tag) {
        channels.clear();
        NBTTagCompound data = tag.getCompoundTag("Channels");
        for (String key : data.getKeySet()) {
            try {
                int frequency = validFrequency(Integer.parseInt(key));
                NBTTagCompound entry = data.getCompoundTag(key);
                int face = entry.getInteger("Face");
                if (frequency < 0 || face < 0 || face >= 6) continue;
                Channel channel = new Channel(BlockPos.fromLong(entry.getLong("Pos")),
                        EnumFacing.byIndex(face), Java8.clamp(entry.getInteger("Level"), 0, 15));
                channel.linked = entry.getBoolean("Linked");
                channels.put(frequency, channel);
            } catch (NumberFormatException ignored) { }
        }
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        NBTTagCompound data = new NBTTagCompound();
        channels.forEach((frequency, channel) -> {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setLong("Pos", channel.pos.toLong());
            entry.setInteger("Face", channel.face.getIndex());
            entry.setInteger("Level", channel.level);
            entry.setBoolean("Linked", channel.linked);
            data.setTag(Integer.toString(frequency), entry);
        });
        tag.setTag("Channels", data);
        return tag;
    }
}
