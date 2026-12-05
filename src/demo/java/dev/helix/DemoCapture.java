package dev.helix;

import java.nio.file.*;
import java.util.Set;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="helix",value=Dist.CLIENT)
public final class DemoCapture {
    static final String WORLD="Helixwild Field Station";
    static int phase, ticks, watch;
    static volatile boolean built,shot;
    static boolean backupRequested;
    static FieldStation station;
    static CrystalBat exhibitBat;
    static void snap(Minecraft mc,String filename) {
        shot=false;
        Screenshot.grab(mc.gameDirectory,filename,mc.getMainRenderTarget(),1,message -> { System.out.println("HELIX_CAPTURE "+message.getString()); shot=true; });
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        var mc=Minecraft.getInstance();
        if(++watch%300==0) System.out.println("HELIX_PREVIEW_STATE "+phase+" "+(mc.screen==null?"world":mc.screen.getClass().getName()));
        if(mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen || watch>3600) { mc.stop(); return; }
        if(phase==0 && mc.screen instanceof TitleScreen && mc.getOverlay()==null) {
            if(Boolean.getBoolean("helix.verifyWorld")) {
                phase=1; mc.createWorldOpenFlows().openWorld(WORLD,() -> mc.stop()); return;
            }
            if(Files.exists(mc.gameDirectory.toPath().resolve("saves").resolve(WORLD))) throw new IllegalStateException("Use a fresh demoBuild directory");
            phase=1;
            var settings=new LevelSettings(WORLD,GameType.CREATIVE,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(WORLD,settings,new WorldOptions(683721,false,false),
                reg -> reg.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
        }
        if(phase==1 && Boolean.getBoolean("helix.verifyWorld") && !backupRequested &&
            mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen backup) {
            for(var child:backup.children()) if(child instanceof net.minecraft.client.gui.components.Button button &&
                button.getMessage().equals(net.minecraft.client.gui.screens.BackupConfirmScreen.BACKUP_AND_JOIN)) {
                backupRequested=true; button.onPress(new net.minecraft.client.input.KeyEvent(257,0,0)); break;
            }
        }
        if(mc.player==null || mc.getSingleplayerServer()==null) return;
        var server=mc.getSingleplayerServer();
        if(phase==1 && mc.screen==null) {
            phase=2; var uuid=mc.player.getUUID();
            server.execute(() -> { if(Boolean.getBoolean("helix.verifyWorld")) {
                    station=new FieldStation(server.overworld(),server.overworld().getRespawnData().pos().getY()-1);
                } else { station=new FieldStation(server.overworld()); station.build(server.getPlayerList().getPlayer(uuid)); }
                built=true; });
        } else if(phase==2 && built && ++ticks>100) {
            if (Boolean.getBoolean("helix.verifyWorld")) verifyEnglishCatalog(mc);
            for(int i=1;i<=(Boolean.getBoolean("helix.verifyWorld")?23:20);i++) {
                    var page=net.minecraft.network.chat.Component.translatable("helix.page."+i);
                    int lines=mc.font.split(page,114).size();
                    if(lines>14) System.out.println("HELIX_ATLAS_OVERFLOW "+i+" "+lines);
            }
            mc.options.hideGui=true; phase=3; ticks=0;
        } else if(phase==3 && ++ticks>25) {
            snap(mc,"field-station.png"); phase=4;
        } else if(phase==4 && shot) {
            mc.options.hideGui=false; phase=5; ticks=0; var uuid=mc.player.getUUID();
            server.execute(() -> {
                var p=server.getPlayerList().getPlayer(uuid);
                var pos=station.p(0,2,2);
                p.teleportTo(server.overworld(),.5,pos.getY(),4,Set.of(),180,8,true);
                p.openMenu((Lab)server.overworld().getBlockEntity(pos));
            });
        } else if(phase==5 && mc.screen instanceof LabScreen && ++ticks>20) {
            snap(mc,"helix-loom.png"); phase=6;
        } else if(phase==6 && shot) {
            phase=9; ticks=0;
            mc.player.closeContainer(); var uuid=mc.player.getUUID();
            server.execute(() -> {
                var p=server.getPlayerList().getPlayer(uuid);var pasture=station.p(16,1,4);
                p.teleportTo(server.overworld(),pasture.getX(),pasture.getY()+1,pasture.getZ()+2,Set.of(),-148,14,true);
            });
        } else if(phase==9 && ++ticks>45) { mc.options.hideGui=true; phase=10;ticks=0;
        } else if(phase==10 && ++ticks>10) { snap(mc,"mineral-herd.png");phase=11;
        } else if(phase==11 && shot) { mc.options.hideGui=false; phase=7;ticks=0;var uuid=mc.player.getUUID();
            server.execute(() -> {var p=server.getPlayerList().getPlayer(uuid);var spawn=station.p(0,1,10);
                p.teleportTo(server.overworld(),.5,spawn.getY(),10.5,Set.of(),180,4,true);
            });
        } else if(phase==7 && ++ticks>30) {
            if(!Boolean.getBoolean("helix.verifyWorld")) { phase=8; mc.stop(); return; }
            phase=12; ticks=0; var uuid=mc.player.getUUID();
            server.execute(() -> {
                var p=server.getPlayerList().getPlayer(uuid);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,Helix.stack("field_notes"));
                p.containerMenu.broadcastChanges();
            });
        } else if(phase==12 && ++ticks>10 && Helix.is(mc.player.getMainHandItem(),"field_notes")) {
            mc.gameMode.useItem(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND);
            phase=13; ticks=0;
        } else if(phase==13 && mc.screen instanceof net.minecraft.client.gui.screens.inventory.BookViewScreen && ++ticks>10) {
            snap(mc,"field-atlas.png"); phase=14;
        } else if(phase==14 && shot) {
            var book=(net.minecraft.client.gui.screens.inventory.BookViewScreen)mc.screen;
            if(!book.setPage(23)) throw new IllegalStateException("AgriCraft atlas chapter missing");
            phase=15; ticks=0;
        } else if(phase==15 && ++ticks>10) {
            snap(mc,"field-selection.png"); phase=16;
        } else if(phase==16 && shot) {
            var adv=mc.getConnection().getAdvancements();
            mc.setScreen(new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(adv));
            var root=adv.getTree().get(Helix.id("field/field_notes"));
            if(root==null) throw new IllegalStateException("Field atlas tab missing");
            adv.setSelectedTab(root.holder(),true);
            phase=17; ticks=0;
        } else if(phase==17 && ++ticks>15) {
            snap(mc,"field-advancements.png"); phase=18;
        } else if(phase==18 && shot) {
            mc.setScreen(null); mc.options.hideGui=true; phase=19; ticks=0; var uuid=mc.player.getUUID();
            server.execute(() -> {
                var p=server.getPlayerList().getPlayer(uuid);
                var level=server.overworld();
                p.teleportTo(level,.5,station.p(0,1,10).getY(),10.5,Set.of(),180,0,true);
                exhibitBat=Helix.BAT.get().create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                exhibitBat.snapTo(.5,p.getEyeY()-.42,8.55,45,0);
                exhibitBat.setYBodyRot(45); exhibitBat.setYHeadRot(45);
                exhibitBat.setNoAi(true); exhibitBat.setNoGravity(true); exhibitBat.setResting(false);
                level.addFreshEntity(exhibitBat);
            });
        } else if(phase==19) {
            if(++ticks>=30 && ticks<40 && ticks%2==0) snap(mc,"crystal-bat-"+ticks+".png");
            if(ticks==40) { snap(mc,"crystal-bat.png"); phase=20; }
        } else if(phase==20 && shot) {
            server.execute(() -> exhibitBat.discard());
            mc.options.hideGui=false;
            System.out.println("HELIX_GUIDE_VERIFIED"); phase=8; mc.stop();
        }
    }

    private static void verifyEnglishCatalog(Minecraft mc) {
        if (!mc.getLanguageManager().getSelected().equals("en_us")) throw new IllegalStateException("Expected English QA profile");
        var language=net.minecraft.locale.Language.getInstance();
        for (var entry: Helix.catalog.entrySet()) {
            var item=Helix.stack(entry.getKey());
            String key=(item.getItem() instanceof net.minecraft.world.item.BlockItem ? "block.helix." : "item.helix.")+entry.getKey();
            if (!language.has(key) || !language.getOrDefault(key).equals(item.getHoverName().getString()))
                throw new IllegalStateException("Unresolved item name for "+key+": "+item.getHoverName().getString());
        }
        var sign=(net.minecraft.world.level.block.entity.SignBlockEntity)mc.level.getBlockEntity(station.p(-8,2,2));
        if (sign==null || !sign.getText(true).getMessage(1,false).getString().equals("01 · STILL"))
            throw new IllegalStateException("Incorrect field station sign");
        System.out.println("HELIXWILD_ENGLISH_VERIFIED "+Helix.catalog.size()+" items, station signs and locale");
    }
}
