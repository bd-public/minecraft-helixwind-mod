package dev.helix;

import com.agricraft.agricraft.api.genetic.AgriGenome;
import com.agricraft.agricraft.api.registries.AgriCraftStats;
import com.agricraft.agricraft.api.stat.AgriStat;
import com.agricraft.agricraft.common.registry.AgriDataComponents;
import com.agricraft.agricraft.common.registry.AgriItems;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;

/** Loaded only on profiles that have AgriCraft. Both directions use its native chromosomes. */
final class FieldCross {
    static void registerTooltips() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(FieldCross::tooltip);
    }
    private static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        if (!event.getItemStack().is(AgriItems.SEED.get())) return;
        var data=Genome.data(event.getItemStack());
        if (!data.contains("helix_field_axis")) return;
        var trait=Genome.TRAITS[Mth.clamp(data.getIntOr("helix_field_axis",0),0,3)];
        event.getToolTip().add(Component.translatable("helix.plant.report",Component.translatable("helix.trait."+trait),
                data.getIntOr("helix_field_before",0),data.getIntOr("helix_field_after",0)));
    }
    static List<AgriStat> stats() {
        return List.of(AgriCraftStats.GROWTH.get(), AgriCraftStats.GAIN.get(),
                AgriCraftStats.FERTILITY.get(), AgriCraftStats.STRENGTH.get());
    }

    static Experiments.Job roll(ItemStack seed, ItemStack culture, ItemStack reagent, RandomSource random) {
        if (!seed.is(AgriItems.SEED.get())) return null;
        AgriGenome plant = seed.get(AgriDataComponents.GENOME);
        if (plant == null || plant.species() == null) return null;
        var stats = stats();
        if (stats.stream().anyMatch(stat -> plant.getStatChromosome(stat) == null)) return null;
        if (Helix.is(culture, "protein") && reagent.isEmpty()) {
            int[] scores = new int[4];
            for (int i=0; i<scores.length; i++) {
                var stat = stats.get(i);
                var pair = plant.getStatChromosome(stat);
                // Express both alleles. The visible trait contributes twice as much.
                double mean = (2.0 * pair.dominant() + pair.recessive()) / 3;
                int range = Math.max(1, stat.getMax() - stat.getMin());
                scores[i] = Mth.clamp((int)Math.round(100 * (mean - stat.getMin()) / range), 0, 100);
            }
            var sample = new Genome(scores[0],scores[1],scores[2],scores[3],1,random.nextInt()).specimen("field_dna",2);
            Specimens.append(sample,Component.translatable("helix.plant.source",plant.species().trait()));
            return new Experiments.Job(sample,120,6,1,1,0);
        }
        if (Helix.is(culture, "colony") && reagent.is(Items.HONEYCOMB)) {
            var colony = Genome.read(culture);
            var stat = stats.get(colony.dominant());
            var original = plant.getStatChromosome(stat);
            int target = stat.getMin() + Math.round(colony.traits()[colony.dominant()] / 100f * (stat.getMax()-stat.getMin()));
            int adjusted = Mth.clamp(original.recessive() + Integer.compare(target, original.recessive()),stat.getMin(),stat.getMax());
            var selected = new AgriGenome.Builder();
            plant.chromosomes().forEach(pair -> selected.add(pair.gene(),pair));
            selected.add(stat.getGene(),stat.getGene().chromosome(original.dominant(),adjusted));
            ItemStack child = seed.copyWithCount(1);
            child.set(AgriDataComponents.GENOME,selected.build());
            Genome.tag(child,"helix_selected",1);
            Genome.tag(child,"helix_field_axis",colony.dominant());
            Genome.tag(child,"helix_field_before",original.recessive());
            Genome.tag(child,"helix_field_after",adjusted);
            return new Experiments.Job(child,200,8,1,1,1);
        }
        return null;
    }
}
