package dev.helix;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;

record Genome(int flux,int bloom,int tide,int stone,int generation,int lineage) {
    static final String[] TRAITS = {"flux","bloom","tide","stone"};
    static final Genome WILD = new Genome(35,35,35,35,0,0);
    int[] traits() { return new int[]{flux,bloom,tide,stone}; }
    int dominant() {
        int[] scores=traits();
        int best=Math.floorMod(lineage,4);
        for(int i=0;i<4;i++) if(scores[i]>scores[best]) best=i;
        return best;
    }
    static CompoundTag data(ItemStack stack) { return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag(); }
    static Genome read(ItemStack stack) {
        CompoundTag d=data(stack);
        return new Genome(score(d,"flux"),score(d,"bloom"),score(d,"tide"),score(d,"stone"),
            Mth.clamp(d.getIntOr("generation",0),0,9999),d.getIntOr("lineage",0));
    }
    static int score(CompoundTag d,String key) { return Mth.clamp(d.getIntOr(key,35),0,100); }
    static int affinity(ItemStack s) {
        if(s.isEmpty()) return -1;
        if(s.is(Items.REDSTONE)||s.is(Items.BLAZE_POWDER)) return 0;
        if(s.is(Items.WHEAT_SEEDS)||s.is(Items.EMERALD)||s.is(Items.MOSS_BLOCK)) return 1;
        if(s.is(Items.LAPIS_LAZULI)||s.is(Items.PRISMARINE_SHARD)) return 2;
        if(s.is(Items.QUARTZ)||s.is(Items.DIAMOND)||s.is(Items.IRON_INGOT)) return 3;
        return Math.floorMod(BuiltInRegistries.ITEM.getKey(s.getItem()).toString().hashCode(),4);
    }
    static Genome cross(Genome left,Genome right,ItemStack catalyst,RandomSource r) {
        int[] a=left.traits(), b=right.traits(), child=new int[4];
        int bias=affinity(catalyst);
        for(int i=0;i<4;i++) {
            int weight=25+r.nextInt(51);
            int change=r.nextInt(21)-10;
            if(r.nextInt(12)==0) change+=r.nextBoolean()?18:-18;
            child[i]=Mth.clamp((a[i]*weight+b[i]*(100-weight))/100 + change + (bias==i?10:0),0,100);
        }
        return new Genome(child[0],child[1],child[2],child[3],Math.min(9999,1+Math.max(left.generation,right.generation)),r.nextInt());
    }
    ItemStack specimen(String name,int count) {
        ItemStack s=Helix.stack(name); s.setCount(count);
        CompoundTag d=new CompoundTag();
        int[] values=traits();
        for(int i=0;i<4;i++) d.putInt(TRAITS[i],values[i]);
        d.putInt("generation",generation); d.putInt("lineage",lineage);
        s.set(DataComponents.CUSTOM_DATA,CustomData.of(d));
        s.set(DataComponents.LORE,new ItemLore(List.of(Component.translatable("helix.line",generation,String.format(Locale.ROOT,"%06X",lineage&0xFFFFFF)).withStyle(ChatFormatting.GRAY),
            Component.translatable("helix.trait."+TRAITS[dominant()]).withStyle(ChatFormatting.AQUA))));
        return s;
    }
    static void tag(ItemStack s,String key,int value) { CustomData.update(DataComponents.CUSTOM_DATA,s,t -> t.putInt(key,value)); }
}
