package dev.helix;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;

final class Experiments {
    // Each accepted job seals its rolled result once, before the first powered tick.
    record Job(ItemStack output,int ticks,int fe,int a,int b,int c) {}
    static Job roll(String station,ItemStack a,ItemStack b,ItemStack c,RandomSource r) {
        boolean solo=b.isEmpty() && c.isEmpty();
        if(station.equals("still")) {
            if(solo && a.getCount()>=10) {
                if(a.is(Items.DIAMOND)) return press("decagem");
                if(Helix.is(a,"decagem")) return press("hectagem");
                if(Helix.is(a,"hectagem")) return press("diamond_genome");
            }
            if(c.isEmpty() && (a.is(Items.WHEAT_SEEDS)||a.is(Items.WHEAT)||a.is(Items.KELP)||a.is(Items.BEETROOT_SEEDS)) && b.is(Items.SUGAR)) {
                ItemStack p=Helix.stack("protein"); p.setCount(2);
                return new Job(p,60,0,1,1,0);
            }
        }
        if(station.equals("loom")) {
            if(net.neoforged.fml.ModList.get().isLoaded("agricraft")) {
                Job field = FieldCross.roll(a,b,c,r);
                if(field != null) return field;
            }
            if(Helix.is(a,"protein") && Helix.is(b,"protein") && !c.isEmpty())
                return breed("dna",2,a,b,c,100,4,r);
            if(isDna(a) && isDna(b))
                return breed("pool",2,a,b,c,140,6,r);
            if(Helix.is(a,"ovum") && Helix.is(b,"pollen") && Helix.is(c,"colony")) {
                Genome child=Genome.cross(Genome.read(c),Genome.cross(Genome.read(a),Genome.read(b),ItemStack.EMPTY,r),ItemStack.EMPTY,r);
                return new Job(child.specimen("embryo",1),200,10,1,1,1);
            }
        }
        if(station.equals("incubator")) {
            if(Helix.is(a,"colony") && b.is(Items.AMETHYST_SHARD) && c.is(Items.SWEET_BERRIES))
                return new Job(Genome.read(a).specimen("crystal_roost",1),300,8,1,1,1);
            if(Helix.is(a,"pool") && b.is(Items.CLAY_BALL))
                return breed("cell",2,a,a,c,160,6,r);
            if(Helix.is(a,"cell") && Helix.is(b,"cell"))
                return breed("colony",2,a,b,c,240,8,r);
            if(Helix.is(a,"colony") && Helix.is(b,"colony"))
                return breed("colony",3,a,b,c,260,10,r);
            if(Helix.is(a,"embryo") && c.is(Items.HAY_BLOCK)) {
                int mineral=MineralFluids.genome(b);
                if(mineral>=0) {
                    ItemStack out=Genome.read(a).specimen("calf_capsule",1);
                    Specimens.markMineral(out,mineral);
                    return new Job(out,600,20,1,1,1);
                }
            }
        }
        if(station.equals("prism") && (Helix.is(a,"cell") || Helix.is(a,"colony")) && !b.isEmpty() && c.is(Items.GLOWSTONE_DUST)) {
            Genome g=Genome.cross(Genome.read(a),Genome.read(a),b,r);
            int dose=Math.min(3,c.getCount());
            ItemStack vial=g.specimen("echo_virus",1);
            Genome.tag(vial,"dose",dose);
            Genome.tag(vial,"refined",Helix.is(a,"colony")?1:0);
            Specimens.describeVial(vial);
            return new Job(vial,80*dose,8,1,1,dose);
        }
        return null;
    }
    private static Job press(String out) { return new Job(Helix.stack(out),80,0,10,0,0); }
    private static boolean isDna(ItemStack s) { return Helix.is(s,"dna") || Helix.is(s,"field_dna"); }
    private static Job breed(String name,int n,ItemStack left,ItemStack right,ItemStack catalyst,int ticks,int fe,RandomSource r) {
        Genome g=Genome.cross(Genome.read(left),Genome.read(right),catalyst,r);
        return new Job(g.specimen(name,n),ticks,fe,1,1,catalyst.isEmpty()?0:1);
    }
}
