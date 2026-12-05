package dev.helix;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;

// Runs only in the isolated demo-world build. All coordinates are local to this new flat world.
final class FieldStation {
    final ServerLevel level;
    final int floor;
    FieldStation(ServerLevel level,int floor) { this.level=level; this.floor=floor; }
    FieldStation(ServerLevel level) { this.level=level; floor=level.getHeight(Heightmap.Types.WORLD_SURFACE,0,0); }
    BlockPos p(int x,int y,int z) { return new BlockPos(x,floor+y,z); }
    void place(int x,int y,int z,Block b) { level.setBlockAndUpdate(p(x,y,z),b.defaultBlockState()); }
    void fill(int x,int y,int z,int u,int v,int w,Block block) {
        for(var pos:BlockPos.betweenClosed(p(x,y,z),p(u,v,w))) level.setBlock(pos,block.defaultBlockState(),3);
    }
    void lamp(int x,int z) {
        place(x,1,z,Blocks.POLISHED_DEEPSLATE);fill(x,2,z,x,4,z,Blocks.OXIDIZED_COPPER);
        place(x,5,z,Blocks.COPPER_BULB);place(x,6,z,Blocks.SEA_LANTERN);place(x,7,z,Blocks.CUT_COPPER_SLAB);
    }
    Lab station(int x,int z,String name) {
        level.setBlockAndUpdate(p(x,2,z),Helix.machines.get(name).get().defaultBlockState().setValue(LabBlock.FACING,Direction.SOUTH));
        var lab=(Lab)level.getBlockEntity(p(x,2,z));
        if(lab.powered()) lab.energy.set(24000);
        return lab;
    }
    void sign(int x,int z,String station) {
        var pos=p(x,2,z);
        level.setBlockAndUpdate(pos,Blocks.OAK_SIGN.defaultBlockState());
        var s=(SignBlockEntity)level.getBlockEntity(pos);
        var txt=new SignText().setMessage(1,Component.translatable("helix.sign."+station+".title")).setMessage(2,Component.translatable("helix.sign."+station+".detail"));
        s.setText(txt,true); s.setText(txt,false); s.setWaxed(true);
    }
    void build(ServerPlayer visitor) {
        fill(-12,0,-8,12,0,12,Blocks.POLISHED_ANDESITE);
        fill(-11,0,-7,11,0,11,Blocks.SMOOTH_QUARTZ);
        for(int x:new int[]{-9,9}) fill(x,0,-6,x,0,10,Blocks.WAXED_OXIDIZED_CUT_COPPER);
        for(int z:new int[]{-7,0,7}) {
            for(int x:new int[]{-11,11}) {
                fill(x,1,z,x,5,z,Blocks.WAXED_WEATHERED_COPPER);
                place(x,2,z,Blocks.CHISELED_COPPER);place(x,4,z,Blocks.SEA_LANTERN);
            }
            fill(-11,6,z,11,6,z,Blocks.WAXED_OXIDIZED_CUT_COPPER);
            fill(-9,7,z,9,7,z,Blocks.WAXED_CUT_COPPER_SLAB);
        }
        for(int x:new int[]{-11,11}) fill(x,6,-7,x,6,7,Blocks.WAXED_OXIDIZED_CUT_COPPER);
        for(int x:new int[]{-8,-4,0,4,8}) fill(x,7,-6,x,7,6,Blocks.CYAN_STAINED_GLASS);
        fill(-10,1,-7,10,2,-7,Blocks.WAXED_CUT_COPPER);
        fill(-10,3,-7,10,5,-7,Blocks.LIGHT_BLUE_STAINED_GLASS);
        for(int z:new int[]{-4,2}) {
            fill(-8,1,z,8,1,z,Blocks.POLISHED_DEEPSLATE);
            for(int x:new int[]{-7,0,7}) place(x,1,z,Blocks.SEA_LANTERN);
        }
        var still=station(-6,2,"still");still.setItem(0,new ItemStack(Items.WHEAT_SEEDS,16));still.setItem(1,new ItemStack(Items.SUGAR,16));
        var loom=station(0,2,"loom");loom.setItem(0,Helix.stack("protein"));loom.setItem(1,Helix.stack("protein"));loom.setItem(2,new ItemStack(Items.LAPIS_LAZULI));
        var scope=station(6,2,"scope");scope.setItem(0,new Genome(28,62,78,35,3,0x62c99a).specimen("dna",1));
        var incubator=station(-6,-4,"incubator");
        for(var d:Direction.Plane.HORIZONTAL) level.setBlockAndUpdate(incubator.getBlockPos().relative(d),Helix.FRAME.get().defaultBlockState());
        level.setBlockAndUpdate(incubator.getBlockPos().above(),Blocks.GLASS.defaultBlockState());
        incubator.setItem(0,Helix.stack("pool"));incubator.setItem(1,new ItemStack(Items.CLAY_BALL));
        var prism=station(0,-4,"prism");prism.setItem(0,Helix.stack("colony"));prism.setItem(1,new ItemStack(Items.QUARTZ));prism.setItem(2,new ItemStack(Items.GLOWSTONE_DUST,3));
        var habitat=station(6,-4,"vivarium");habitat.setItem(0,new Genome(18,73,55,30,4,0x57bc75).specimen("colony",2));habitat.setItem(1,new ItemStack(Items.WHEAT_SEEDS,64));place(7,2,-4,Blocks.MOSS_BLOCK);
        sign(-8,2,"still");sign(-2,2,"loom");sign(4,2,"scope");
        sign(-8,-4,"incubator");sign(-2,-4,"prism");sign(4,-4,"vivarium");
        for(int x:new int[]{-9,9}) {
            lamp(x,10); place(x,1,7,Blocks.POTTED_FERN);
        }
        fill(-3,0,12,3,0,17,Blocks.WAXED_OXIDIZED_CUT_COPPER);
        for(int x:new int[]{-4,4}) for(int z=12;z<=16;z+=2) place(x,1,z,Blocks.LANTERN);
        // West pasture has both donor roles, so the tutorial works on the first visit.
        fill(-22,0,-5,-14,0,6,Blocks.GRASS_BLOCK);
        for(int x=-22;x<=-14;x++) for(int z=-5;z<=6;z++) if(x==-22||x==-14||z==-5||z==6) place(x,1,z,Blocks.OAK_FENCE);
        place(-14,1,2,Blocks.OAK_FENCE_GATE);
        for(int i=0;i<2;i++) {
            Cow cow=EntityType.COW.create(level,EntitySpawnReason.COMMAND);
            cow.setUUID(new UUID(0x6264697374616e74L,0x14523L+i));cow.snapTo(p(-20+i*3,1,1),0,0);
            cow.setPersistenceRequired(); level.addFreshEntity(cow);
        }
        // A second enclosure exhibits all three adult mineral phenotypes.
        fill(14,0,-5,22,0,6,Blocks.GRASS_BLOCK);
        for(int x=14;x<=22;x++) for(int z=-5;z<=6;z++) if(x==14||x==22||z==-5||z==6) place(x,1,z,Blocks.OAK_FENCE);
        place(14,1,2,Blocks.OAK_FENCE_GATE);
        for(int i=0;i<3;i++) {
            var mineral=MineralFluids.ALL.get(i);
            Cow cow=EntityType.COW.create(level,EntitySpawnReason.COMMAND);
            cow.setVariant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.COW_VARIANT).getOrThrow(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.COW_VARIANT,Helix.id(mineral.name))));
            cow.setCustomName(Component.translatable("helix.cow."+mineral.name));cow.setPersistenceRequired();
            cow.snapTo(p(17+i,1,-3+i*3),80,0);level.addFreshEntity(cow);
        }
        place(8,1,6,Blocks.BARREL);
        var crate=(BarrelBlockEntity)level.getBlockEntity(p(8,1,6));
        int slot=0;
        for(String id:List.of("field_notes","sampler","ovum","pollen","copper_genome","emerald_genome","diamond_genome","charge_cell","colony","pool","dna","cell"))
            crate.setItem(slot++,Helix.stack(id).copyWithCount(id.equals("charge_cell")?32:1));
        for(var item:List.of(Items.BUCKET,Items.HAY_BLOCK,Items.WHEAT,Items.CLAY_BALL,Items.SUGAR,Items.GLOWSTONE_DUST,Items.REDSTONE,Items.LAPIS_LAZULI))
            crate.setItem(slot++,new ItemStack(item,8));
        level.getGameRules().set(net.minecraft.world.level.gamerules.GameRules.RESPAWN_RADIUS,0,level.getServer());
        var spawn=p(0,1,10);
        level.setRespawnData(LevelData.RespawnData.of(level.dimension(),spawn,180,4));
        visitor.teleportTo(level,.5,spawn.getY(),10.5,Set.of(),180,4,true);
    }
}
