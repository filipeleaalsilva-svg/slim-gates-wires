package io.github.filipeleaalsilva_svg.slimgates.client;

import io.github.filipeleaalsilva_svg.slimgates.FacePart;
import io.github.filipeleaalsilva_svg.slimgates.FaceSnapshot;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import io.github.filipeleaalsilva_svg.slimgates.FaceTile;
import io.github.filipeleaalsilva_svg.slimgates.RedLogicSlim;
import io.github.filipeleaalsilva_svg.slimgates.WireAppearance;
import net.minecraft.client.Minecraft;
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
@Mod.EventBusSubscriber(modid = RedLogicSlim.ID, value = Side.CLIENT)
public final class ClientEvents {
    public static void openGate(FaceTile tile, EnumFacing face) {
        if (tile.installation(face) != 0)
            Minecraft.getMinecraft().displayGuiScreen(new GateScreen(tile,face));
    }

    public static RayTraceResult currentHit() {
        return Minecraft.getMinecraft().objectMouseOver;
    }

    @SubscribeEvent
    public static void register(ModelRegistryEvent event) {
        registerModel(RedLogicSlim.RED_IRON_COMPOUND);
        registerModel(RedLogicSlim.RED_INGOT);
        registerModel(RedLogicSlim.PLATE);
        registerModel(RedLogicSlim.CONDUCTIVE_PLATE);
        registerModel(RedLogicSlim.ANODE);
        registerModel(RedLogicSlim.POINTER);
        registerModel(RedLogicSlim.CATHODE);
        registerModel(RedLogicSlim.SCREWDRIVER);
        ModelBakery.registerItemVariants(RedLogicSlim.GATE);
        ModelLoader.setCustomMeshDefinition(RedLogicSlim.GATE, stack ->
                gateItem(GateLogic.valid(stack.getMetadata()) ? stack.getMetadata() : 0));
        registerModel(RedLogicSlim.PLACEHOLDER);
        registerModel(RedLogicSlim.RED_ALLOY_WIRE);
        ModelBakery.registerItemVariants(RedLogicSlim.INSULATED_WIRE);
        ModelLoader.setCustomMeshDefinition(RedLogicSlim.INSULATED_WIRE, stack ->
                insulatedItem(FacePart.validColor(stack.getMetadata()) ? stack.getMetadata() : 0));
    }

    private static ModelResourceLocation gateItem(int meta) {
        return new ModelResourceLocation(RedLogicSlim.ID + ":gate/" + meta, "inventory");
    }

    private static ModelResourceLocation insulatedItem(int color) {
        return new ModelResourceLocation(RedLogicSlim.ID + ":insulated_wire/" + FacePart.COLORS.get(color), "inventory");
    }

    private static ResourceLocation sprite(int index) {
        return new ResourceLocation(RedLogicSlim.ID, "blocks/insulated/" + FacePart.COLORS.get(index / 2)
                + (index % 2 == 0 ? "off" : "on"));
    }

    @SubscribeEvent
    public static void stitch(TextureStitchEvent.Pre event) {
        for (String name : new String[]{"base", "lever", "yellowchipoff", "yellowchipon", "minuschipoff", "minuschipon", "pluschipoff", "pluschipon", "pointer", "surface/bordermatte", "surface/wirematte-off", "surface/wirematte-on"}) {
            event.getMap().registerSprite(new ResourceLocation(RedLogicSlim.ID, GateModel.ROOT + name));
        }
        for (int i = 0; i < 32; i++) event.getMap().registerSprite(sprite(i));
    }

    private static void registerModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    @SubscribeEvent
    public static void bake(ModelBakeEvent event) {
        var models = event.getModelRegistry();
        var block = new ModelResourceLocation(RedLogicSlim.CONTAINER.getRegistryName(), "normal");
        var item = new ModelResourceLocation(RedLogicSlim.RED_ALLOY_WIRE.getRegistryName(), "inventory");
        var atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        var wire = atlas.getAtlasSprite(RedLogicSlim.ID + ":blocks/redalloy");
        var plate = atlas.getAtlasSprite("minecraft:blocks/redstone_block");
        TextureAtlasSprite[] insulated = new TextureAtlasSprite[32];
        for (int i = 0; i < insulated.length; i++) insulated[i] = atlas.getAtlasSprite(sprite(i).toString());
        var parent = models.getObject(item);
        var gates = new GateModel();
        ClientRegistry.bindTileEntitySpecialRenderer(FaceTile.class, new PointerRenderer(gates));
        var base = atlas.getAtlasSprite(RedLogicSlim.ID + ":" + GateModel.ROOT + "base");
        for (GateLogic gate : GateLogic.values()) {
            int state = switch (gate) {
                default -> 0;
                case RS_LATCH -> 0x60;
                case COUNTER -> 0x40;
                case NOR, NAND, TOGGLE_LATCH, SEQUENCER -> 0x10;
                case NOT -> 0xB0;
            };
            var icon = gates.mesh(gate, EnumFacing.DOWN, 0, 0, state);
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
            FaceSnapshot snapshot = state instanceof IExtendedBlockState ext
                    ? ext.getValue(FaceSnapshot.PROPERTY) : null;
            if (snapshot == null && world != null && pos != null && world.getTileEntity(pos) instanceof FaceTile tile) {
                snapshot = tile.snapshot();
            }
            return WireAppearance.color(snapshot == null ? 0 : snapshot.signal(tint));
        }, RedLogicSlim.CONTAINER);
    }

    @SubscribeEvent
    public static void itemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, tint) -> 0xC80000, RedLogicSlim.RED_ALLOY_WIRE);
    }
}
