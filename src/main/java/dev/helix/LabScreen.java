package dev.helix;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid="helix",value=Dist.CLIENT)
public final class LabScreen extends AbstractContainerScreen<LabMenu> {
    static final int INK=0xff14272e, METAL=0xff45616a, PALE=0xffdcf0df, TEAL=0xff60dec6, GOLD=0xffffbe70;
    Button start;
    LabScreen(LabMenu menu,Inventory inventory,Component title) { super(menu,inventory,title,176,202); }
    @SubscribeEvent public static void screens(RegisterMenuScreensEvent e) { e.register(Helix.MENU.get(),LabScreen::new); }
    @SubscribeEvent public static void creatures(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Helix.BAT.get(), context -> new net.minecraft.client.renderer.entity.BatRenderer(context) {
            @Override public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.BatRenderState state) {
                return Helix.id("textures/entity/crystal_bat.png");
            }
        });
    }
    @SubscribeEvent public static void fluids(RegisterFluidModelsEvent e) {
        for(var m:MineralFluids.ALL) {
            var mat=new Material(Helix.id("block/"+m.name+"_nectar"));
            e.register(new FluidModel.Unbaked(mat,mat,null,null,null),m.source,m.flowing);
        }
    }
    @Override protected void init() {
        super.init();
        start=addRenderableWidget(Button.builder(Component.translatable("helix.start"),b ->
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0)).bounds(leftPos+111,topPos+67,56,18).build());
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float dt) {
        super.extractBackground(g,mx,my,dt);
        int x=leftPos,y=topPos;
        boolean scope=menu.data.get(4)==2;
        start.visible=!scope;
        start.setMessage(Component.translatable(menu.data.get(4)==5?"helix.census":"helix.start"));
        g.fill(x,y,x+176,y+202,0xff192e36); g.fill(x+2,y+2,x+174,y+200,0xffb5c6bd);
        g.fill(x+4,y+3,x+172,y+106,INK); g.fill(x+4,y+3,x+7,y+19,TEAL);
        g.fill(x+9,y+20,x+167,y+21,METAL);
        for(int i=0;i<5;i++) if(menu.slots.get(i).isActive()) well(g,x+LabMenu.X[i],y+LabMenu.Y[i],i==3?TEAL:METAL);
        for(int row=0;row<4;row++) for(int col=0;col<9;col++)
            well(g,x+8+18*col,y+120+(row==3?58:18*row),0xff71857e);
        g.fill(x+97,y+42,x+133,y+45,METAL);
        int total=menu.data.get(1);
        int px=total==0?0:35*Math.min(total,menu.data.get(0))/total;
        g.fill(x+97,y+42,x+97+px,y+45,TEAL);
        if(!scope) {
            g.fill(x+39,y+79,x+103,y+82,METAL);
            g.fill(x+39,y+79,x+39+64*menu.data.get(2)/Lab.CAPACITY,y+82,GOLD);
        } else {
            var sample=menu.lab.getItem(0);
            if(Genome.data(sample).contains("flux")) {
                int[] vals=Genome.read(sample).traits();
                int[] colors={GOLD,0xffa5d57e,TEAL,0xffbda7ef};
                for(int i=0;i<4;i++) {
                    int bx=x+9+40*i;
                    g.fill(bx,y+79,bx+34,y+82,METAL); g.fill(bx,y+79,bx+34*vals[i]/100,y+82,colors[i]);
                }
            }
        }
    }
    void well(GuiGraphicsExtractor g,int x,int y,int color) {
        g.fill(x-1,y-1,x+17,y+17,color); g.fill(x,y,x+16,y+16,0xff405357);
    }
    @Override protected void extractLabels(GuiGraphicsExtractor g,int mx,int my) {
        g.text(font,title,11,8,PALE,false);
        String[] names={"A","B","C","OUT"};
        for(int i=0;i<4;i++) if(menu.slots.get(i).isActive()) g.text(font,i==3?Component.translatable("helix.out"):Component.literal(names[i]),LabMenu.X[i],25,i==3?TEAL:PALE,false);
        int station=menu.data.get(4);
        if(station<5 && station!=2) {
            var input=menu.lab.getItem(0);
            String hint=switch(station) {
                case 0 -> input.is(net.minecraft.world.item.Items.DIAMOND) || Helix.is(input,"decagem") || Helix.is(input,"hectagem") ? "compress" : "still";
                case 1 -> {
                    if(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(input.getItem()).toString().equals("agricraft:seed"))
                        yield Helix.is(menu.lab.getItem(1),"colony") ? "select_seed" : "field_dna";
                    yield Helix.is(input,"ovum") ? "embryo" : Helix.is(input,"dna") || Helix.is(input,"field_dna") ? "pool" : "dna";
                }
                case 3 -> Helix.is(input,"colony") && menu.lab.getItem(1).is(net.minecraft.world.item.Items.AMETHYST_SHARD) ? "roost" :
                        Helix.is(input,"embryo") ? "calf" : Helix.is(input,"cell") || Helix.is(input,"colony") ? "cross" : "cell";
                default -> "vial";
            };
            g.text(font,Component.translatable("helix.hint."+hint),9,55,PALE,false);
        }
        if(station==5) g.text(font,Component.translatable("helix.pop",menu.data.get(9),menu.data.get(6),menu.data.get(7),menu.data.get(8),Component.translatable("helix.trait."+Genome.TRAITS[menu.data.get(10)])),9,55,PALE,false);
        if(station==2) {
            var sample=menu.lab.getItem(0);
            if(Genome.data(sample).contains("flux")) {
                var a=Genome.read(sample).traits();
                for(int i=0;i<4;i++) g.text(font,("FBTS".charAt(i))+" "+a[i],9+40*i,68,PALE,false);
            }
            g.text(font,Component.translatable("helix.scan"),9,91,TEAL,false);
        } else {
            g.text(font,station==0?Component.translatable("helix.manual"):Component.literal(menu.data.get(2)+" FE"),39,68,GOLD,false);
            g.text(font,Component.translatable("helix.status."+menu.data.get(3)),9,91,TEAL,false);
        }
        g.text(font,playerInventoryTitle,8,109,INK,false);
    }
}
