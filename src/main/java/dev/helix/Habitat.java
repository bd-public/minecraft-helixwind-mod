package dev.helix;

import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.*;

// Three competing families share the same carrying capacity and food supply.
final class Habitat {
    final Lab lab;
    final ItemStack[] families={ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY};
    final int[] population=new int[3];
    int epochs,clock,climate;
    Habitat(Lab lab) { this.lab=lab; }
    int total() { return population[0]+population[1]+population[2]; }
    void action() {
        ItemStack stock=lab.getItem(0);
        if(Helix.is(stock,"colony")) {
            int slot=0;
            for(int i=1;i<3;i++) if(population[i]<population[slot]) slot=i;
            families[slot]=stock.copyWithCount(1); population[slot]=8; stock.shrink(1);
            lab.status=Lab.RUNNING; lab.setChanged(); return;
        }
        if(total()==0) { lab.status=Lab.INVALID; return; }
        int best=0;
        for(int i=1;i<3;i++) if(population[i]>population[best]) best=i;
        if(population[best]<2) { lab.status=Lab.INVALID; return; }
        ItemStack sample=families[best].copyWithCount(1);
        if(!lab.fits(sample)) { lab.status=Lab.OUTPUT_FULL; return; }
        if(lab.getItem(3).isEmpty()) lab.setItem(3,sample); else lab.getItem(3).grow(1);
        population[best]--; lab.status=Lab.FINISHED; lab.setChanged();
    }
    int climate() {
        var level=lab.getLevel(); var pos=lab.getBlockPos();
        for(Direction dir:Direction.values()) {
            var state=level.getBlockState(pos.relative(dir));
            if(state.is(Blocks.MAGMA_BLOCK) || state.getFluidState().is(FluidTags.LAVA)) return 0;
            if(state.getFluidState().is(FluidTags.WATER)) return 2;
            if(state.is(Blocks.MOSS_BLOCK)) return 1;
            if(state.is(Blocks.AMETHYST_BLOCK)) return 3;
        }
        return level.canSeeSky(pos.above()) && level.isBrightOutside()?1:3;
    }
    void tick() {
        if(total()==0) return;
        if(++clock<200) return;
        clock=0; climate=climate();
        if(lab.energy.getAmountAsInt()<200) { lab.status=Lab.NEED_POWER; lab.setChanged(); return; }
        lab.energy.set(lab.energy.getAmountAsInt()-200);
        ItemStack food=lab.getItem(1);
        boolean fed=food.is(Items.WHEAT_SEEDS) || food.is(Items.KELP);
        if(fed) food.shrink(1);
        var r=lab.getLevel().getRandom();
        int totalBefore=total();
        for(int i=0;i<3;i++) {
            if(population[i]==0) continue;
            var g=Genome.read(families[i]);
            int fit=g.traits()[climate];
            int growth=fed ? 1+(fit+r.nextInt(45))/25-totalBefore/14 : -(2+r.nextInt(3));
            population[i]=Math.clamp(population[i]+growth,0,32);
            if(population[i]==0) families[i]=ItemStack.EMPTY;
        }
        if(fed && total()>2) {
            int parent=weighted(r), mate=weighted(r), weak=0;
            for(int i=1;i<3;i++) if(population[i]<population[weak]) weak=i;
            if(population[weak]==0 || r.nextInt(4)==0) {
                var child=Genome.cross(Genome.read(families[parent]),Genome.read(families[mate]),lab.getItem(2),r);
                families[weak]=child.specimen("colony",1); population[weak]=Math.max(2,population[weak]/2);
            }
        }
        epochs++; lab.status=total()==0?9:fed?7:8; lab.setChanged();
    }
    private int weighted(RandomSource r) {
        int draw=r.nextInt(total());
        for(int i=0;i<3;i++) { draw-=population[i]; if(draw<0) return i; }
        throw new IllegalStateException();
    }
    void save(ValueOutput out) {
        for(int i=0;i<3;i++) { out.store("family"+i,ItemStack.OPTIONAL_CODEC,families[i]); out.putInt("pop"+i,population[i]); }
        out.putInt("epochs",epochs); out.putInt("clock",clock); out.putInt("climate",climate);
    }
    void load(ValueInput in) {
        for(int i=0;i<3;i++) { families[i]=in.read("family"+i,ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
            population[i]=families[i].isEmpty()?0:Math.clamp(in.getIntOr("pop"+i,0),0,32); }
        epochs=in.getIntOr("epochs",0); clock=in.getIntOr("clock",0); climate=in.getIntOr("climate",0);
    }
}
