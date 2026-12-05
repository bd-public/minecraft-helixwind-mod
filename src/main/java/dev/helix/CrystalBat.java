package dev.helix;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

final class CrystalBat extends Bat {
    CrystalBat(EntityType<? extends Bat> type, Level level) { super(type, level); }

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(Helix.BAT.get(), Bat.createAttributes().build());
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack food = player.getItemInHand(hand);
        if (!food.is(Items.SWEET_BERRIES)) return super.mobInteract(player, hand);
        if (level() instanceof ServerLevel server) {
            var data = getPersistentData();
            long remaining = data.getLongOr("helix_next_shed", 0) - server.getGameTime();
            if (remaining > 0) {
                player.sendOverlayMessage(Component.translatable("helix.wait", (remaining + 19) / 20));
            } else {
                ItemStack shard = new ItemStack(Items.AMETHYST_SHARD);
                food.consume(1, player);
                if (!player.getInventory().add(shard)) player.drop(shard, false);
                int stone = Genome.score(data.getCompoundOrEmpty("helix_genes"), "stone");
                data.putLong("helix_next_shed", server.getGameTime() + 4800 - stone * 24);
                Atlas.award(player, "crystal_harvest");
            }
        }
        return InteractionResult.SUCCESS;
    }

    static final class Roost extends Item {
        Roost(Properties properties) { super(properties); }
        @Override public InteractionResult useOn(UseOnContext ctx) {
            if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
            var player = ctx.getPlayer();
            var pos = ctx.getClickedPos().relative(ctx.getClickedFace());
            var stack = ctx.getItemInHand();
            if (player == null || !level.getWorldBorder().isWithinBounds(pos) || !player.mayUseItemAt(pos,ctx.getClickedFace(),stack)) return InteractionResult.FAIL;
            var bat = Helix.BAT.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            if (bat == null) return InteractionResult.FAIL;
            bat.snapTo(pos, 0, 0);
            if (!level.noCollision(bat)) return InteractionResult.FAIL;
            bat.setResting(false);
            bat.setPersistenceRequired();
            bat.getPersistentData().put("helix_genes", Genome.data(stack));
            if (!level.addFreshEntity(bat)) return InteractionResult.FAIL;
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
        }
    }
}
