package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.FacePart;
import io.github.filipeleaalsilva_svg.slimgates.FaceSnapshot;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import io.github.filipeleaalsilva_svg.slimgates.FaceTile;
import io.github.filipeleaalsilva_svg.slimgates.SlimGates;
import io.github.filipeleaalsilva_svg.slimgates.WireAppearance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import io.github.filipeleaalsilva_svg.slimgates.GateNetwork;
import io.github.filipeleaalsilva_svg.slimgates.Screwdriver;
import io.github.filipeleaalsilva_svg.slimgates.WirelessLink;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import io.github.filipeleaalsilva_svg.slimgates.GateLogic;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = SlimGates.ID, value = Side.CLIENT)
public final class ClientEvents {
    private static final KeyBinding MODE = new KeyBinding("key.slimgates.mode",
            net.minecraftforge.client.settings.KeyConflictContext.IN_GAME,
            org.lwjgl.input.Keyboard.KEY_C, "key.categories.slimgates");

    @SubscribeEvent
    public static void modeKey(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        while (MODE.isPressed()) {
            if (mc.player != null && mc.currentScreen == null
                    && (mc.player.getHeldItemMainhand().getItem() == SlimGates.SCREWDRIVER
                    || mc.player.getHeldItemOffhand().getItem() == SlimGates.SCREWDRIVER))
                GateNetwork.toggleMode();
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        java.util.List<String> lines = event.getToolTip();
        if (stack.getItem() == SlimGates.SCREWDRIVER) {
            boolean remove = Screwdriver.dismantling(stack);
            lines.add((remove ? TextFormatting.GOLD : TextFormatting.AQUA)
                    + I18n.format(remove ? "slimgates.mode.dismantle" : "slimgates.mode.normal"));
            lines.add(TextFormatting.GRAY + "[" + MODE.getDisplayName() + "] " + I18n.format("key.slimgates.mode"));
        } else if (stack.getItem() != SlimGates.GATE || stack.getMetadata() != GateLogic.RECEIVER.id) return;
        int frequency = WirelessLink.readFrequency(stack);
        if (frequency >= 0) lines.add(TextFormatting.YELLOW + I18n.format("message.slimgates.frequency", frequency));
    }

    public static void openGate(FaceTile tile, EnumFacing face) {
        if (tile.installation(face) != 0)
            Minecraft.getMinecraft().displayGuiScreen(new GateScreen(tile,face));
    }

    public static RayTraceResult currentHit() {
        return Minecraft.getMinecraft().objectMouseOver;
    }

    @SubscribeEvent
    public static void register(ModelRegistryEvent event) {
        registerModel(SlimGates.RED_IRON_COMPOUND);
        registerModel(SlimGates.RED_INGOT);
        registerModel(SlimGates.PLATE);
        registerModel(SlimGates.CONDUCTIVE_PLATE);
        registerModel(SlimGates.ANODE);
        registerModel(SlimGates.POINTER);
        registerModel(SlimGates.CATHODE);
        ClientRegistry.registerKeyBinding(MODE);
        ModelResourceLocation normal = new ModelResourceLocation(SlimGates.SCREWDRIVER.getRegistryName(), "inventory");
        ModelResourceLocation dismantle = new ModelResourceLocation(SlimGates.ID + ":screwdriver_dismantle", "inventory");
        ModelBakery.registerItemVariants(SlimGates.SCREWDRIVER, normal, dismantle);
        ModelLoader.setCustomMeshDefinition(SlimGates.SCREWDRIVER,
                stack -> Screwdriver.dismantling(stack) ? dismantle : normal);
        ModelBakery.registerItemVariants(SlimGates.GATE);
        ModelLoader.setCustomMeshDefinition(SlimGates.GATE, stack ->
                gateItem(GateLogic.valid(stack.getMetadata()) ? stack.getMetadata() : 0));
        registerModel(SlimGates.PLACEHOLDER);
        registerModel(SlimGates.RED_ALLOY_WIRE);
        ModelBakery.registerItemVariants(SlimGates.INSULATED_WIRE);
        ModelLoader.setCustomMeshDefinition(SlimGates.INSULATED_WIRE, stack ->
                insulatedItem(FacePart.validColor(stack.getMetadata()) ? stack.getMetadata() : 0));
    }

    private static ModelResourceLocation gateItem(int meta) {
        return new ModelResourceLocation(SlimGates.ID + ":gate/" + meta, "inventory");
    }

    private static ModelResourceLocation insulatedItem(int color) {
        return new ModelResourceLocation(SlimGates.ID + ":insulated_wire/" + FacePart.COLORS.get(color), "inventory");
    }

    private static ResourceLocation sprite(int index) {
        return new ResourceLocation(SlimGates.ID, "blocks/insulated/" + FacePart.COLORS.get(index / 2)
                + (index % 2 == 0 ? "off" : "on"));
    }

    @SubscribeEvent
    public static void stitch(TextureStitchEvent.Pre event) {
        for (String name : new String[]{"base", "lever", "yellowchipoff", "yellowchipon", "minuschipoff", "minuschipon", "pluschipoff", "pluschipon", "pointer", "surface/bordermatte", "surface/wirematte-off", "surface/wirematte-on"}) {
            event.getMap().registerSprite(new ResourceLocation(SlimGates.ID, GateModel.ROOT + name));
        }
        for (int i = 0; i < 32; i++) event.getMap().registerSprite(sprite(i));
    }

    private static void registerModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    @SubscribeEvent
    public static void bake(ModelBakeEvent event) {
        net.minecraft.util.registry.IRegistry<net.minecraft.client.renderer.block.model.ModelResourceLocation,net.minecraft.client.renderer.block.model.IBakedModel> models = event.getModelRegistry();
        net.minecraft.client.renderer.block.model.ModelResourceLocation block = new ModelResourceLocation(SlimGates.CONTAINER.getRegistryName(), "normal");
        net.minecraft.client.renderer.block.model.ModelResourceLocation item = new ModelResourceLocation(SlimGates.RED_ALLOY_WIRE.getRegistryName(), "inventory");
        net.minecraft.client.renderer.texture.TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        net.minecraft.client.renderer.texture.TextureAtlasSprite wire = atlas.getAtlasSprite(SlimGates.ID + ":blocks/redalloy");
        net.minecraft.client.renderer.texture.TextureAtlasSprite plate = atlas.getAtlasSprite("minecraft:blocks/redstone_block");
        TextureAtlasSprite[] insulated = new TextureAtlasSprite[32];
        for (int i = 0; i < insulated.length; i++) insulated[i] = atlas.getAtlasSprite(sprite(i).toString());
        net.minecraft.client.renderer.block.model.IBakedModel parent = models.getObject(item);
        io.github.filipeleaalsilva_svg.slimgates.client.GateModel gates = new GateModel();
        ClientRegistry.bindTileEntitySpecialRenderer(FaceTile.class, new PointerRenderer(gates));
        net.minecraft.client.renderer.texture.TextureAtlasSprite base = atlas.getAtlasSprite(SlimGates.ID + ":" + GateModel.ROOT + "base");
        for (GateLogic gate : GateLogic.values()) {
            int state;
            switch (gate) {
            default: state = 0; break;
            case RS_LATCH: state = 0x60; break;
            case COUNTER: state = 0x40; break;
            case NOR: case NAND: case TOGGLE_LATCH: case SEQUENCER: state = 0x10; break;
            case NOT: state = 0xB0; break;
        }
            java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> icon = gates.mesh(gate, EnumFacing.DOWN, 0, 0, state);
            if (gate == GateLogic.COUNTER || gate == GateLogic.TIMER || gate == GateLogic.SEQUENCER)
                icon = gates.withPointer(icon,EnumFacing.DOWN,0,0,gate == GateLogic.COUNTER ? 220 : 0);
            models.putObject(gateItem(gate.id), new FaceModel(base, parent, icon));
        }
        models.putObject(block, new FaceModel(wire, plate, insulated, null, false, gates));
        models.putObject(item, new FaceModel(wire, plate, insulated, parent, false, null));
        for (int i = 0; i < 16; i++) {
            models.putObject(insulatedItem(i), new FaceModel(insulated[2 * i], plate, insulated, parent, true, null));
        }
    }

    @SubscribeEvent
    public static void blockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler((state, world, pos, tint) -> {
            FaceSnapshot snapshot = state instanceof IExtendedBlockState
                    ? ((IExtendedBlockState) state).getValue(FaceSnapshot.PROPERTY) : null;
            if (snapshot == null && world != null && pos != null) {
                FaceTile tile = FaceTile.at(world, pos);
                if (tile != null) snapshot = tile.snapshot();
            }
            return WireAppearance.color(snapshot == null ? 0 : snapshot.signal(tint));
        }, SlimGates.CONTAINER);
    }

    @SubscribeEvent
    public static void itemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, tint) -> 0xC80000, SlimGates.RED_ALLOY_WIRE);
    }
}
