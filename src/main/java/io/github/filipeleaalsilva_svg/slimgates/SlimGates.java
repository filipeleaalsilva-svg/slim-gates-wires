package io.github.filipeleaalsilva_svg.slimgates;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

@Mod(modid = SlimGates.ID, name = "Slim Gates & Wires", useMetadata = true,
        acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = SlimGates.ID)
public final class SlimGates {
    public static final String ID = "slimgates";
    public static final FaceBlock CONTAINER = new FaceBlock();
    public static final Item PLACEHOLDER = new FaceItem("placeholder", FacePart.PLACEHOLDER);
    public static final Item RED_ALLOY_WIRE = new FaceItem("red_alloy_wire", FacePart.RED_ALLOY);
    public static final Item INSULATED_WIRE = new FaceItem("insulated_wire", FacePart.INSULATED);
    public static final Item RED_IRON_COMPOUND = material("red_iron_compound");
    public static final Item RED_INGOT = material("red_ingot");
    public static final Item PLATE = material("plate");

    public static final Item CONDUCTIVE_PLATE = material("conductive_plate");
    public static final Item POINTER = material("pointer");
    public static final Item ANODE = material("anode");
    public static final Item CATHODE = material("cathode");
    public static final Item SCREWDRIVER = new Screwdriver();
    public static final Item GATE = new FaceItem("gate", FacePart.GATE);

    private static Item material(String name) {
        return new Item().setRegistryName(ID, name).setTranslationKey(ID + "." + name)
                .setCreativeTab(CreativeTabs.REDSTONE);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(CONTAINER);
        GameRegistry.registerTileEntity(FaceTile.class, new ResourceLocation(ID, "container"));
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(RED_IRON_COMPOUND, RED_INGOT, PLATE, PLACEHOLDER,
                RED_ALLOY_WIRE, INSULATED_WIRE, CONDUCTIVE_PLATE, ANODE, CATHODE, POINTER, SCREWDRIVER, GATE);
        OreDictionary.registerOre("ingotRedAlloy", RED_INGOT);
    }

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        event.getRegistry().register(new UnlinkReceiverRecipe().setRegistryName(ID, "unlink_receiver"));
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new SignalCommand());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GateNetwork.init();
        net.minecraftforge.fml.common.event.FMLInterModComms.sendFunctionMessage("theoneprobe",
                "getTheOneProbe", SlimGates.class.getPackage().getName() + ".ProbeIntegration");
        GameRegistry.addSmelting(RED_IRON_COMPOUND, new ItemStack(RED_INGOT), 0F);
        GameRegistry.addSmelting(Blocks.STONE, new ItemStack(PLATE, 2), 0F);
    }
}
