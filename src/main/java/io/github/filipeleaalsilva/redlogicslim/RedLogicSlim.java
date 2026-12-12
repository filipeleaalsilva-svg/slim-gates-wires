package io.github.filipeleaalsilva.redlogicslim;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;

@Mod(modid = RedLogicSlim.ID, name = "RedLogic Slim", useMetadata = true,
        acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = RedLogicSlim.ID)
public final class RedLogicSlim {
    public static final String ID = "redlogicslim";
    public static final Block TEST_BLOCK = new Block(Material.ROCK)
            .setTranslationKey(ID + ".test_block").setCreativeTab(CreativeTabs.REDSTONE)
            .setHardness(1.0F).setRegistryName(ID, "test_block");
    public static final Item TEST_ITEM = new Item()
            .setTranslationKey(ID + ".test_item").setCreativeTab(CreativeTabs.REDSTONE)
            .setRegistryName(ID, "test_item");

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(TEST_BLOCK);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                new ItemBlock(TEST_BLOCK).setRegistryName(TEST_BLOCK.getRegistryName()), TEST_ITEM);
    }

    @Mod.EventHandler
    public void loaded(FMLLoadCompleteEvent event) {
        LogManager.getLogger(ID).info("Loaded {} and {}", TEST_BLOCK.getRegistryName(), TEST_ITEM.getRegistryName());
    }
}
