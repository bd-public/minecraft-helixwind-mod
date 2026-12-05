package dev.helix;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

final class Specimens {
    static final List<Holder<MobEffect>> EFFECTS=List.of(MobEffects.SPEED,MobEffects.REGENERATION,MobEffects.WATER_BREATHING,MobEffects.RESISTANCE);
    static int seconds(ItemStack s) {
        var g=Genome.read(s); int dose=Mth.clamp(Genome.data(s).getIntOr("dose",1),1,3);
        return (20+g.traits()[g.dominant()]/3+10*Genome.data(s).getIntOr("refined",0))*dose;
    }
    static void append(ItemStack s,Component text) {
        var lines=new ArrayList<>(s.getOrDefault(DataComponents.LORE,ItemLore.EMPTY).lines());
        lines.add(text); s.set(DataComponents.LORE,new ItemLore(lines));
    }
    static void describeVial(ItemStack s) {
        append(s,Component.translatable("helix.vial",Genome.data(s).getIntOr("dose",1),seconds(s),EFFECTS.get(Genome.read(s).dominant()).value().getDisplayName()));
    }
    static void markMineral(ItemStack s,int mineral) {
        Genome.tag(s,"mineral",mineral);
        append(s,Component.translatable("helix.cow."+MineralFluids.ALL.get(mineral).name));
    }
    static class Vial extends Item {
        Vial(Properties p) { super(p); }
        @Override public InteractionResult use(Level level,Player player,InteractionHand hand) {
            ItemStack s=player.getItemInHand(hand);
            if(!level.isClientSide()) {
                Genome g=Genome.read(s);
                int amp=Genome.data(s).getIntOr("refined",0)==1 && g.traits()[g.dominant()]>=75?1:0;
                player.addEffect(new MobEffectInstance(EFFECTS.get(g.dominant()),20*seconds(s),amp));
                level.playSound(null,player.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.7f,1.6f);
                s.consume(1,player);
            }
            return InteractionResult.SUCCESS;
        }
    }
    static class Capsule extends Item {
        Capsule(Properties p) { super(p); }
        @Override public InteractionResult useOn(UseOnContext c) {
            var level=c.getLevel();
            if(!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
            var pos=c.getClickedPos().relative(c.getClickedFace());
            if(!level.getWorldBorder().isWithinBounds(pos) || c.getPlayer()==null || !c.getPlayer().mayUseItemAt(pos,c.getClickedFace(),c.getItemInHand())) return InteractionResult.FAIL;
            int idx=Mth.clamp(Genome.data(c.getItemInHand()).getIntOr("mineral",0),0,2);
            var mineral=MineralFluids.ALL.get(idx);
            Cow cow=EntityType.COW.create(server,EntitySpawnReason.SPAWN_ITEM_USE);
            if(cow==null) return InteractionResult.FAIL;
            cow.setBaby(true); cow.snapTo(pos,0,0);
            if(!server.noCollision(cow)) return InteractionResult.FAIL;
            cow.setVariant(server.registryAccess().lookupOrThrow(Registries.COW_VARIANT).getOrThrow(ResourceKey.create(Registries.COW_VARIANT,Helix.id(mineral.name))));
            cow.setCustomName(Component.translatable("helix.cow."+mineral.name)); cow.setPersistenceRequired();
            var g=Genome.read(c.getItemInHand());
            cow.getPersistentData().put("helix_genes",Genome.data(c.getItemInHand()));
            cow.getPersistentData().putInt("helix_yield",g.stone());
            if(!server.addFreshEntity(cow)) return InteractionResult.FAIL;
            Atlas.award(c.getPlayer(),"birth");
            c.getItemInHand().consume(1,c.getPlayer());
            return InteractionResult.SUCCESS;
        }
    }
    static Genome donor(Cow cow) {
        var d=cow.getPersistentData().getCompoundOrEmpty("helix_genes");
        if(d.contains("flux")) return new Genome(Genome.score(d,"flux"),Genome.score(d,"bloom"),Genome.score(d,"tide"),Genome.score(d,"stone"),d.getIntOr("generation",0),d.getIntOr("lineage",0));
        var r=RandomSource.create(cow.getUUID().getLeastSignificantBits());
        return new Genome(20+r.nextInt(51),20+r.nextInt(51),20+r.nextInt(51),20+r.nextInt(51),0,r.nextInt());
    }
    static void breed(net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent e) {
        if(e.getParentA() instanceof Cow a && e.getParentB() instanceof Cow b && e.getChild() instanceof Cow child &&
            child.getVariant().unwrapKey().map(k -> k.identifier().getNamespace().equals("helix")).orElse(false)) {
            Genome g=Genome.cross(donor(a),donor(b),ItemStack.EMPTY,child.getRandom());
            child.getPersistentData().put("helix_genes",Genome.data(g.specimen("cell",1)));
            child.getPersistentData().putInt("helix_yield",g.stone());
        }
    }
    static void interact(PlayerInteractEvent.EntityInteract e) {
        if(!(e.getTarget() instanceof Cow cow)) return;
        var player=e.getEntity(); ItemStack held=e.getItemStack();
        boolean sample=Helix.is(held,"sampler");
        var key=cow.getVariant().unwrapKey().orElseThrow().identifier();
        var mineral=MineralFluids.ALL.stream().filter(m -> key.equals(Helix.id(m.name))).findFirst();
        if(!sample && !(held.is(Items.BUCKET) && mineral.isPresent())) return;
        e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS);
        if(!(cow.level() instanceof ServerLevel level)) return;
        if(cow.isBaby()) { player.sendOverlayMessage(Component.translatable("helix.young")); return; }
        String timer=sample?"helix_sample_at":"helix_milk_at";
        long wait=cow.getPersistentData().getLongOr(timer,0L)-level.getGameTime();
        if(wait>0) { player.sendOverlayMessage(Component.translatable("helix.wait",(wait+19)/20)); return; }
        if(sample) {
            String role=(cow.getUUID().getLeastSignificantBits()&1)==0?"ovum":"pollen";
            ItemStack result=donor(cow).specimen(role,1);
            if(!player.getInventory().add(result)) player.drop(result,false);
            player.sendOverlayMessage(Component.translatable("helix.sampled",Helix.stack(role).getHoverName()));
            cow.getPersistentData().putLong(timer,level.getGameTime()+1200);
        } else {
            player.setItemInHand(e.getHand(),ItemUtils.createFilledResult(held,player,new ItemStack(mineral.orElseThrow().bucket.get())));
            level.playSound(null,cow.blockPosition(),SoundEvents.COW_MILK,SoundSource.NEUTRAL,.9f,1f);
            cow.getPersistentData().putLong(timer,level.getGameTime()+6000-30*Mth.clamp(cow.getPersistentData().getIntOr("helix_yield",35),0,100));
        }
    }
}
