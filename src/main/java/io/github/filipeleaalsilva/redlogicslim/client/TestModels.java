package io.github.filipeleaalsilva.redlogicslim.client;

import io.github.filipeleaalsilva.redlogicslim.RedLogicSlim;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = RedLogicSlim.ID, value = Side.CLIENT)
public final class TestModels {
    @SubscribeEvent
    public static void register(ModelRegistryEvent event) {
        registerModel(Item.getItemFromBlock(RedLogicSlim.TEST_BLOCK));
        registerModel(RedLogicSlim.TEST_ITEM);
    }

    private static void registerModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
