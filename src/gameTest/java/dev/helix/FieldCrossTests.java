package dev.helix;

import com.agricraft.agricraft.api.AgriApi;
import com.agricraft.agricraft.api.genetic.AgriGenome;
import com.agricraft.agricraft.api.registries.AgriCraftStats;
import com.agricraft.agricraft.common.item.AgriSeedItem;
import com.agricraft.agricraft.common.registry.AgriBlocks;
import com.agricraft.agricraft.common.registry.AgriDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

final class FieldCrossTests {
    static void plant(GameTestHelper h) {
        var base=new AgriGenome(Identifier.withDefaultNamespace("wheat"));
        var builder=new AgriGenome.Builder();
        base.chromosomes().forEach(pair -> builder.add(pair.gene(),pair));
        var gain=AgriCraftStats.GAIN.get().getGene();
        builder.add(gain,gain.chromosome(6,2));
        var seed=AgriSeedItem.toStack(builder.build());
        var rng=h.getLevel().getRandom();
        var sample=Experiments.roll("loom",seed,Helix.stack("protein"),ItemStack.EMPTY,rng).output();
        var stats=gain.stat();
        int expected=(int)Math.round(100*((14.0/3)-stats.getMin())/(stats.getMax()-stats.getMin()));
        h.assertTrue(Helix.is(sample,"field_dna") && Genome.read(sample).bloom()==expected,"Seed alleles lost in translation");
        h.assertTrue(Helix.is(Experiments.roll("loom",sample,Helix.stack("dna"),ItemStack.EMPTY,rng).output(),"pool"),"Field sample cannot cross with lab DNA");
        var colony=new Genome(15,100,20,10,3,37).specimen("colony",1);
        var selected=Experiments.roll("loom",seed,colony,new ItemStack(Items.HONEYCOMB),rng).output();
        var genome=selected.get(AgriDataComponents.GENOME);
        h.assertTrue(genome.gain().recessive()==3 && genome.gain().dominant()==6 && seed.get(AgriDataComponents.GENOME).gain().recessive()==2,"Selection altered parent or wrong alleles");
        h.assertTrue(genome.species().equals(base.species()) && genome.getResistance().equals(base.getResistance()),"Species or unrelated stat changed");
        var pos=new BlockPos(2,2,2);
        h.setBlock(pos.below(),Blocks.FARMLAND);
        h.setBlock(pos,AgriBlocks.CROP.get());
        var crop=AgriApi.get().getCrop(h.getLevel(),h.absolutePos(pos)).orElseThrow();
        var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setItemInHand(hand,selected);
        var target=h.absolutePos(pos);
        var hit=new net.minecraft.world.phys.BlockHitResult(target.getCenter(),net.minecraft.core.Direction.UP,target,false);
        var result=selected.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,hit));
        h.assertTrue(result.consumesAction() && selected.isEmpty() && crop.hasPlant() && crop.getGenome().equals(genome),"Could not replant selected seed on crop sticks");
    }
}
