package dev.helix;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class Atlas extends Item {
    Atlas(Properties properties) { super(properties); }
    static WrittenBookContent contents(boolean field) {
        List<Filterable<Component>> pages = new ArrayList<>();
        var index = Component.translatable("helix.index").append("\n");
        int[] targets = {2,6,7,10,12,17,21,22};
        for (int i=0;i<(field ? targets.length : targets.length-1);i++) {
            final int target = targets[i];
            index.append("\n").append(Component.translatable("helix.index."+i).withStyle(
                style -> style.withColor(0x246766).withUnderlined(true).withClickEvent(new ClickEvent.ChangePage(target))));
        }
        pages.add(Filterable.passThrough(index));
        for (int i=1;i<=(field ? 23 : 20);i++)
            pages.add(Filterable.passThrough(Component.translatable("helix.page."+i)));
        return new WrittenBookContent(Filterable.passThrough("Helixwild Field Atlas"),"Helixwild",0,pages,true);
    }
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand) {
        if (player instanceof ServerPlayer server) {
            var book=player.getItemInHand(hand);
            book.set(DataComponents.WRITTEN_BOOK_CONTENT,contents(net.neoforged.fml.ModList.get().isLoaded("agricraft")));
            server.containerMenu.broadcastChanges();
            player.openItemGui(book,hand);
            award(player,"read_atlas");
        }
        return InteractionResult.SUCCESS;
    }
    static void award(Player player,String id) {
        if (player instanceof ServerPlayer server) {
            var entry=server.level().getServer().getAdvancements().get(Helix.id("field/"+id));
            if (entry!=null) server.getAdvancements().award(entry,"act");
        }
    }
    static void firstLogin(PlayerEvent.PlayerLoggedInEvent event) {
        giveOnce(event.getEntity());
    }
    static void giveOnce(Player player) {
        var root=player.getPersistentData();
        var persistent=root.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        if(persistent.getBooleanOr("helix_atlas",false)) return;
        ItemStack book=Helix.stack("field_notes");
        if(!player.getInventory().contains(s -> Helix.is(s,"field_notes")) && !player.getInventory().add(book)) player.drop(book,false);
        player.sendSystemMessage(Component.translatable("helix.welcome"));
        persistent.putBoolean("helix_atlas",true); root.put(Player.PERSISTED_NBT_TAG,persistent);
    }
}
