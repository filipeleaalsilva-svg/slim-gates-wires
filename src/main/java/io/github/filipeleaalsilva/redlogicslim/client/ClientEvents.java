package io.github.filipeleaalsilva.redlogicslim.client;

import io.github.filipeleaalsilva.redlogicslim.FaceSnapshot;
import io.github.filipeleaalsilva.redlogicslim.FaceTile;
import io.github.filipeleaalsilva.redlogicslim.RedLogicSlim;
import io.github.filipeleaalsilva.redlogicslim.WireAppearance;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = RedLogicSlim.ID, value = Side.CLIENT)
public final class ClientEvents {
    public static RayTraceResult currentHit() {
        return Minecraft.getMinecraft().objectMouseOver;
    }

    @SubscribeEvent
    public static void register(ModelRegistryEvent event) {
        registerModel(RedLogicSlim.RED_IRON_COMPOUND);
        registerModel(RedLogicSlim.RED_INGOT);
        registerModel(RedLogicSlim.PLATE);
        registerModel(RedLogicSlim.PLACEHOLDER);
        registerModel(RedLogicSlim.RED_ALLOY_WIRE);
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
        models.putObject(block, new FaceModel(wire, plate, null));
        models.putObject(item, new FaceModel(wire, plate, models.getObject(item)));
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
