package verify;
import net.minecraft.world.WorldServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.block.*;
import net.minecraft.tileentity.*;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import io.github.filipeleaalsilva_svg.slimgates.*;
import static net.minecraft.util.EnumFacing.*;
@Mod.EventBusSubscriber(modid="recipeprobe")
public class Analog {
 static WorldServer w;static int t=-10; static BlockPos base; static EntityItemFrame frame;
 static BlockPos p(int i){return base.add(i*7,0,0);}
 static void set(BlockPos p,Block b){w.setBlockState(p,b.getDefaultState());}
 static void piece(BlockPos p,String face,int type,int shape){
   set(p,SlimGates.CONTAINER);
   var tile=w.getTileEntity(p);var tag=tile.writeToNBT(new NBTTagCompound());
   var a=new NBTTagCompound();a.setInteger("Type",type);if(type==2)a.setInteger("Color",3);a.setInteger("Gate",26);a.setInteger("Shape",shape);
   tag.getCompoundTag("Faces").setTag(face,a);tile.readFromNBT(tag);tile.markDirty();
 }
 static void fill(BlockPos p,int stacks){
   IInventory inv=(IInventory)w.getTileEntity(p); inv.clear();
   for(int i=0;i<stacks;i++)inv.setInventorySlotContents(i,new ItemStack(Blocks.STONE,64));
   inv.markDirty();
 }
 static void check(boolean ok,String msg){System.out.println("ANALOG "+(ok?"PASS ":"FAIL ")+msg);}
 static void output(int i,int expect){
  var part=((FaceTile)w.getTileEntity(p(i))).get(i==8?NORTH:DOWN);
  int analog=part.memory()&15;
  var state=w.getBlockState(p(i));
  var side=i==8?UP:SOUTH;
  check(analog==expect&&state.getStrongPower(w,p(i),side)==expect&&state.getWeakPower(w,p(i),side)==expect,"t="+t+" index="+i+" expect="+expect+" memory="+Integer.toHexString(part.memory()));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)public static void run(TickEvent.WorldTickEvent e){
  if(e.world.isRemote||e.world.provider.getDimension()!=0||e.phase!=TickEvent.Phase.END)return;
  w=(WorldServer)e.world;
  if(++t<0||t>36)return;
  if(t==0){
    base=w.getSpawnPoint().add(-32,38,14);
    for(int i=0;i<14;i++){
      var a=p(i);set(a.down(),Blocks.STONE);set(a.north().down(),Blocks.STONE);
      if(i==8)set(a.north(),Blocks.STONE);
      piece(a,i==8?"north":"down",3,i==10?1:0);
      if(i==8){set(a.up(),Blocks.CHEST);continue;}
      if(i==6||i==7){set(a.south(),Blocks.STONE);if(i==6)set(a.south(2),Blocks.CHEST);continue;}
      set(a.south(),i==4?Blocks.HOPPER:i==5?Blocks.FURNACE:Blocks.CHEST);
    }
    set(p(0).north(),Blocks.REDSTONE_LAMP);
    w.setBlockState(p(1).north(),Blocks.PISTON.getDefaultState().withProperty(BlockPistonBase.FACING,NORTH));
    w.setBlockState(p(2).north(),Blocks.UNPOWERED_REPEATER.getDefaultState().withProperty(BlockRedstoneDiode.FACING,SOUTH));
    w.setBlockState(p(3).north(),Blocks.UNPOWERED_COMPARATOR.getDefaultState().withProperty(BlockRedstoneDiode.FACING,SOUTH));
    piece(p(9).north(),"down",1,0);
    frame=new EntityItemFrame(w,p(7).south(2),SOUTH);w.spawnEntity(frame);
    for(int i:new int[]{10,11}){
      var a=p(i);
      set(a.east().down(),Blocks.STONE);set(a.west().down(),Blocks.STONE);
      set(a.east(2).down(),Blocks.STONE);set(a.west(2).down(),Blocks.STONE);piece(a.east(),"down",1,0);piece(a.west(),"down",1,0);
      w.setBlockState(a.east(2),Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.getStateFromMeta(3));
      w.setBlockState(a.west(2),Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.getStateFromMeta(5));
    }
    set(p(12).east(),Blocks.REDSTONE_BLOCK);
    w.setBlockState(p(13).east(),Blocks.LEVER.getDefaultState().withProperty(BlockLever.FACING,BlockLever.EnumOrientation.EAST).withProperty(BlockLever.POWERED,true),2);
  }
  if(t==1){
    for(int j=0;j<4;j++)for(int k=0;k<2;k++){
     var a=base.add(k*(5+j%2*2),0,-12-j*7);
     for(int x=-1;x<=1;x++)set(a.add(x,-1,0),Blocks.STONE);
     piece(a,"down",3,1);
     for(var d:new net.minecraft.util.EnumFacing[]{EAST,WEST}){
      var b=a.offset(d,2);if(j>=2)set(b.down(),Blocks.STONE);
      piece(a.offset(d),"down",1,0);
      w.setBlockState(b,Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.getStateFromMeta(d==EAST?3:5));
     }
    }
    for(int j=0;j<11;j++){
     var a=base.add(j*6,0,-45);var b=a.east();
     for(int x=0;x<=2;x++)set(a.add(x,-1,0),Blocks.STONE);
     piece(a,"down",3,0);
     switch(j){
      case 0 -> {piece(b,"down",1,0);set(b.east(),Blocks.REDSTONE_BLOCK);}
      // An insulated wire needs a connectable source. Use a powered lever.
      case 1 -> {piece(b,"down",2,0);w.setBlockState(b.east(),Blocks.LEVER.getStateFromMeta(13));}
      case 2,3 -> {w.setBlockState(b,(j==2?Blocks.UNPOWERED_REPEATER:Blocks.UNPOWERED_COMPARATOR).getDefaultState().withProperty(BlockRedstoneDiode.FACING,EAST));set(b.east(),Blocks.REDSTONE_BLOCK);}
      case 4 -> w.setBlockState(b,Blocks.LEVER.getStateFromMeta(13));
      case 5 -> w.setBlockState(b,Blocks.STONE_BUTTON.getStateFromMeta(13));
      case 6 -> w.setBlockState(b,Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.getStateFromMeta(6));
      case 7 -> set(b,Blocks.REDSTONE_BLOCK);
      case 8 -> set(b,Blocks.REDSTONE_TORCH);
      case 9 -> {set(b,Blocks.REDSTONE_WIRE);set(b.east(),Blocks.REDSTONE_BLOCK);}
      case 10 -> {set(b,Blocks.STONE);set(b.east(),Blocks.REDSTONE_BLOCK);}
     }
    }
  }
  if(t==4){
   for(int i=0;i<14;i++)if(i!=7)fill(i==8?p(i).up():i==6?p(i).south(2):p(i).south(),i==10||i==11?13:1);
   frame.setDisplayedItem(new ItemStack(Blocks.STONE));
  }
  if(t==6)output(0,0);
  if(t==7)output(0,1);
  if(t==12){
   for(int i:new int[]{10,11})for(var d:new net.minecraft.util.EnumFacing[]{EAST,WEST}){var q=p(i).offset(d);int v=((FaceTile)w.getTileEntity(q)).signal(DOWN); check(v==(d==EAST?51:85),"side "+d+" "+v+" "+w.getBlockState(q.offset(d)));}for(int j=0;j<4;j++){
      var a=base.add(0,0,-12-j*7);
      System.out.println("CONTROL "+j+" "+w.getBlockState(a.east(2))+" "+Integer.toHexString(((FaceTile)w.getTileEntity(a)).get(DOWN).memory()));
   }
   for(int j=0;j<11;j++){
      var a=base.add(j*6,0,-45);var b=a.east();
      int m=((FaceTile)w.getTileEntity(a)).get(DOWN).memory();
      int v=Math.max(m>>4&15,m>>12&15);
      check(v==(j==6?6:j==10?0:15),"SOURCE "+j+" B="+v+" "+w.getBlockState(b)+" world="+w.getRedstonePower(b,EAST)+" strong="+w.getBlockState(b).getStrongPower(w,b,EAST));
   }
   int[] levels={1,1,1,1,3,5,1,1,1,1,2,7,0,0};
   for(int i=0;i<levels.length;i++)output(i,levels[i]);
   check(w.getBlockState(p(0).north()).getBlock()==Blocks.LIT_REDSTONE_LAMP,"lamp");
   check(w.getBlockState(p(1).north()).getValue(BlockPistonBase.EXTENDED),"piston");
   check(w.getBlockState(p(2).north()).getBlock()==Blocks.POWERED_REPEATER,"repeater");
   check(((TileEntityComparator)w.getTileEntity(p(3).north())).getOutputSignal()==1,"vanilla comparator");
   check(((FaceTile)w.getTileEntity(p(9).north())).signal(DOWN)==17,"wire 17");
   frame.setItemRotation(6);
   for(int i:new int[]{0,3,6,8,9})fill(i==8?p(i).up():i==6?p(i).south(2):p(i).south(),27);
  }
  if(t==20){
   for(int i:new int[]{0,3,6,8,9})output(i,15);
   output(7,7);
   check(((TileEntityComparator)w.getTileEntity(p(3).north())).getOutputSignal()==15,"vanilla comparator 15");
   check(((FaceTile)w.getTileEntity(p(9).north())).signal(DOWN)==255,"wire 255");
   frame.setDisplayedItem(ItemStack.EMPTY);
   for(int i:new int[]{0,1,2,3,6,8,9})fill(i==8?p(i).up():i==6?p(i).south(2):p(i).south(),0);
  }
  if(t==34){
   for(int i:new int[]{0,1,2,3,6,7,8,9})output(i,0);
   check(w.getBlockState(p(0).north()).getBlock()==Blocks.REDSTONE_LAMP,"lamp off");
   check(!w.getBlockState(p(1).north()).getValue(BlockPistonBase.EXTENDED),"piston off");
   check(w.getBlockState(p(2).north()).getBlock()==Blocks.UNPOWERED_REPEATER,"repeater off");
   check(((TileEntityComparator)w.getTileEntity(p(3).north())).getOutputSignal()==0,"vanilla comparator off");
  }
 }
}
