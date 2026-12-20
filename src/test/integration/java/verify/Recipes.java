package verify;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraft.item.*;
import net.minecraft.inventory.*;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.init.*;
import net.minecraft.util.NonNullList;
import net.minecraft.creativetab.CreativeTabs;
import static io.github.filipeleaalsilva_svg.slimgates.SlimGates.*;
@Mod(modid="recipeprobe",name="Recipe probe",version="1",acceptableRemoteVersions="*")
public class Recipes {
 @Mod.EventHandler public void run(FMLServerStartedEvent e){
  try {
   var w=FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
   var inv=new InventoryCrafting(new Container(){public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p){return true;}},3,3);
   NonNullList<ItemStack> items=NonNullList.create();
   INSULATED_WIRE.getSubItems(CreativeTabs.REDSTONE,items);
   if(items.size()!=16)throw new AssertionError("tabs");
   for(int i=0;i<16;i++){
    if(items.get(i).getMetadata()!=i)throw new AssertionError("order");
    for(int j=0;j<9;j++)inv.setInventorySlotContents(j,j%3==1?new ItemStack(RED_INGOT):new ItemStack(Blocks.WOOL,1,i));
    check(CraftingManager.findMatchingResult(inv,w),i,12);
    inv.clear();
    inv.setInventorySlotContents(8,new ItemStack(Items.DYE,1,15-i));
    for(int j=0;j<16;j++){
     inv.setInventorySlotContents(1,new ItemStack(INSULATED_WIRE,1,j));
     check(CraftingManager.findMatchingResult(inv,w),i,1);
    }
    for(ItemStack invalid:new ItemStack[]{new ItemStack(RED_ALLOY_WIRE),new ItemStack(INSULATED_WIRE,1,16)}){
     inv.setInventorySlotContents(1,invalid);
     if(!CraftingManager.findMatchingResult(inv,w).isEmpty())throw new AssertionError("invalid "+invalid);
    }
    inv.clear();
   }
   var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(w);
   var hand=net.minecraft.util.EnumHand.MAIN_HAND;
   var up=net.minecraft.util.EnumFacing.UP;
   for(int i=0;i<16;i++){
    var pos=w.getSpawnPoint().add(i-8,12,0);
    w.setBlockToAir(pos);
    w.setBlockState(pos.down(),Blocks.STONE.getDefaultState());
    player.setHeldItem(hand,new ItemStack(INSULATED_WIRE,2,i));
    if(player.getHeldItemMainhand().onItemUse(player,w,pos.down(),hand,up,.5f,1,.5f)!=net.minecraft.util.EnumActionResult.SUCCESS)throw new AssertionError("place "+i);
    var tile=(io.github.filipeleaalsilva_svg.slimgates.FaceTile)w.getTileEntity(pos);
    var part=tile.get(up.getOpposite());
    check(part.stack(),i,1);
    check(player.getHeldItemMainhand(),i,1);
    w.setBlockToAir(pos.down());
    if(!w.isAirBlock(pos))throw new AssertionError("support "+i);
   }
   items.clear(); GATE.getSubItems(CreativeTabs.REDSTONE,items);
   if(items.size()!=14)throw new AssertionError("gates tab");
   int idx=0;
   for(String grid:new String[]{"PCPWCWPWP","PAPWCWPWP","PCPCACPWP","ACACCCPWP","AAACCCPWP","r..P.....",".r.rrrPPP","t..P.....","i...ib.bi","ACACACWWP","PCAACPPWP","ACWWPWWCA","CPPWLWCPP","PEPWWWEWE","ACAWTWPWP","PCPCTCPCP","PCPWWTPCP","WCWQWQPWP","s..t..P.."}){
    inv.clear();
    for(int k=0;k<9;k++)inv.setInventorySlotContents(k,switch(grid.charAt(k)){
     case 'Q'->new ItemStack(Items.QUARTZ);case 'P'->new ItemStack(PLATE); case 'A'->new ItemStack(ANODE);case 'C'->new ItemStack(CATHODE);
     case 'W'->new ItemStack(CONDUCTIVE_PLATE); case 'r'->new ItemStack(Items.REDSTONE);
     case 'i'->new ItemStack(Items.IRON_INGOT);case 'b'->new ItemStack(Items.DYE,1,4);
     case 'L'->new ItemStack(Blocks.LEVER);case 's'->new ItemStack(Blocks.STONE);case 'E'->new ItemStack(Items.GLOWSTONE_DUST);case 'T'->new ItemStack(POINTER);case 't'->new ItemStack(Blocks.REDSTONE_TORCH); default->ItemStack.EMPTY;});
    ItemStack out=CraftingManager.findMatchingResult(inv,w);
    if(out.getItem()!=new Item[]{GATE,GATE,GATE,GATE,GATE,CONDUCTIVE_PLATE,ANODE,CATHODE,SCREWDRIVER,GATE,GATE,GATE,GATE,GATE,GATE,GATE,GATE,GATE,POINTER}[idx]||out.getMetadata()!=(idx<5?idx:idx<9||idx==18?0:items.get(idx-4).getMetadata())||out.getCount()!=(idx==6?3:1))throw new AssertionError(grid+" "+out);
    idx++;
   }
   for(int meta=0;meta<7;meta++){
     var stone=new ItemStack(Blocks.STONE,1,meta);inv.setInventorySlotContents(0,stone);
     boolean match=CraftingManager.findMatchingResult(inv,w).getItem()==POINTER;
     boolean expected=java.util.Arrays.stream(net.minecraftforge.oredict.OreDictionary.getOreIDs(stone)).anyMatch(id->"stone".equals(net.minecraftforge.oredict.OreDictionary.getOreName(id)));
     if(match!=expected)throw new AssertionError("ore "+meta);
     System.out.println("STONE "+meta+" "+match);
   }
   System.out.println("P3 PASS recipes 19");
   for(int i=0;i<14;i++){
    var pos=w.getSpawnPoint().add(0,12,1);
    w.setBlockToAir(pos);w.setBlockState(pos.down(),Blocks.GLASS.getDefaultState());
    player.setPosition(pos.getX()+.5,pos.getY()+.6,pos.getZ()+.5);
    player.rotationPitch=0;player.rotationYaw=0;player.setSneaking(false);
    player.setHeldItem(hand,items.get(i).copy());
    if(player.getHeldItemMainhand().onItemUse(player,w,pos.down(),hand,up,.5f,1,.5f)!=net.minecraft.util.EnumActionResult.SUCCESS)throw new AssertionError("gate placement "+i);
    var tile=(io.github.filipeleaalsilva_svg.slimgates.FaceTile)w.getTileEntity(pos);
    var face=up.getOpposite();
    var p=tile.get(face);
    if(p.gate().id!=items.get(i).getMetadata())throw new AssertionError("meta");
    player.rotationPitch=90;
    player.setHeldItem(hand,new ItemStack(SCREWDRIVER));
    for(int k=0;k<2;k++){
     player.setSneaking(k==1);
     if(!CONTAINER.onBlockActivated(w,pos,w.getBlockState(pos),player,hand,up,.5f,.125f,.5f))throw new AssertionError("click "+k);
    }
    var q=tile.get(face);
    if(q.shape()!=(i==5||i==8||i==10?0:1)||q.rotation()!=((p.rotation()+1)&3)||player.getHeldItemMainhand().getItemDamage()!=2)throw new AssertionError("configure "+q+" "+player.getHeldItemMainhand());
    if (i==6 || i==8) {
     player.setHeldItem(hand,ItemStack.EMPTY);player.setSneaking(false);
     CONTAINER.onBlockActivated(w,pos,w.getBlockState(pos),player,hand,up,.5f,.125f,.5f);
     if(i==6?tile.get(face).shape()!=2:tile.get(face).memory()!=1)throw new AssertionError("click");
    }
    w.setBlockToAir(pos.down());
   }
   System.out.println("P3 PASS placement glass and screwdriver 14");
   System.out.println("PLACEMENT PASS 16");
   System.out.println("P2 PASS production 16 recolor 256 rejected 32");
  }catch(Throwable t){System.out.println("P2 FAIL "+t);t.printStackTrace();}
 }
 void check(ItemStack stack,int i,int n){if(stack.getItem()!=INSULATED_WIRE||stack.getMetadata()!=i||stack.getCount()!=n)throw new AssertionError("expected "+i+" "+n+" got "+stack);}
}
