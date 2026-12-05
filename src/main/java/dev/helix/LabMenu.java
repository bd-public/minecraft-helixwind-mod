package dev.helix;

import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

final class LabMenu extends AbstractContainerMenu {
    final Container lab;
    final ContainerData data;
    static final int[] X={17,45,73,144,17};
    static final int[] Y={35,35,35,35,68};
    LabMenu(int id,Inventory inv) { this(id,inv,new SimpleContainer(8),new SimpleContainerData(11)); }
    LabMenu(int id,Inventory inv,Container container,ContainerData data) {
        super(Helix.MENU.get(),id); this.lab=container; this.data=data;
        for(int i=0;i<5;i++) {
            int index=i;
            addSlot(new Slot(container,index,X[i],Y[i]) {
                @Override public boolean isActive() {
                    int station=data.get(4);
                    return index==0 || (station!=2 && (index!=4 || station!=0));
                }
                @Override public boolean mayPlace(ItemStack s) {
                    if(!isActive()) return false;
                    if(index==3) return false;
                    if(index==4) return data.get(4)!=0 && data.get(4)!=2 && Helix.is(s,"charge_cell");
                    return true;
                }
            });
        }
        addStandardInventorySlots(inv,8,120);
        addDataSlots(data);
    }
    @Override public boolean stillValid(Player player) { return lab.stillValid(player); }
    @Override public boolean clickMenuButton(Player player,int button) {
        if(button==0 && lab instanceof Lab machine && stillValid(player)) {
            if(machine.start() && machine.station.equals("incubator")) Atlas.award(player,"formed");
            return true;
        }
        return false;
    }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        var slot=slots.get(index); if(!slot.hasItem()) return ItemStack.EMPTY;
        var source=slot.getItem(); var original=source.copy();
        boolean moved;
        if(index<5) moved=moveItemStackTo(source,5,41,true);
        else if(Helix.is(source,"charge_cell") && slots.get(4).mayPlace(source)) moved=moveItemStackTo(source,4,5,false);
        else moved=moveItemStackTo(source,0,3,false);
        if(!moved) return ItemStack.EMPTY;
        if(source.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,source); return original;
    }
}
