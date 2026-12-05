package dev.helix;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

final class Lab extends BaseContainerBlockEntity implements WorldlyContainer {
    static final int CAPACITY=24000;
    static final int READY=0, RUNNING=1, NEED_POWER=2, NEED_FRAME=3, OUTPUT_FULL=4, INVALID=5, FINISHED=6;
    static final int[] SCAN={0};
    static final int[] INPUTS={0,1,2}, OUTPUT={3}, CHARGE={4};
    // Slots 5–7 hold the committed ingredients until delivery. Vanilla drops them if the block breaks.
    private NonNullList<ItemStack> slots=NonNullList.withSize(8,ItemStack.EMPTY);
    final String station;
    final SimpleEnergyHandler energy=new SimpleEnergyHandler(CAPACITY,256,0) {
        @Override protected void onEnergyChanged(int previous) { setChanged(); }
    };
    private ItemStack pending=ItemStack.EMPTY;
    int elapsed,total,cost,status;
    boolean pulse;
    final Habitat habitat=new Habitat(this);
    Lab(BlockPos pos,BlockState state) {
        super(Helix.LAB.get(),pos,state);
        station=BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
    }
    boolean powered() { return !station.equals("scope") && !station.equals("still"); }
    boolean formed() {
        if(!station.equals("incubator")) return true;
        for(Direction d:Direction.Plane.HORIZONTAL)
            if(!level.getBlockState(worldPosition.relative(d)).is(Helix.FRAME.get())) return false;
        return level.getBlockState(worldPosition.above()).is(Blocks.GLASS);
    }
    boolean start() {
        if(level==null || level.isClientSide() || !pending.isEmpty() || station.equals("scope")) return false;
        if(station.equals("vivarium")) { habitat.action(); return false; }
        if(!formed()) { status=NEED_FRAME; return false; }
        var job=Experiments.roll(station,getItem(0),getItem(1),getItem(2),level.getRandom());
        if(job==null) { status=INVALID; return false; }
        if(!fits(job.output())) { status=OUTPUT_FULL; return false; }
        slots.set(5,getItem(0).split(job.a())); slots.set(6,getItem(1).split(job.b())); slots.set(7,getItem(2).split(job.c()));
        pending=job.output(); total=job.ticks(); cost=job.fe(); elapsed=0; status=RUNNING;
        setChanged();
        return true;
    }
    boolean fits(ItemStack result) {
        ItemStack out=getItem(3);
        return out.isEmpty() || (ItemStack.isSameItemSameComponents(out,result) && out.getCount()+result.getCount()<=out.getMaxStackSize());
    }
    void tick() {
        if(station.equals("scope")) return;
        if(powered() && Helix.is(getItem(4),"charge_cell") && energy.getAmountAsInt()<=CAPACITY-2400) {
            getItem(4).shrink(1); energy.set(energy.getAmountAsInt()+2400);
        }
        boolean signal=level.hasNeighborSignal(worldPosition);
        if(signal!=pulse) { pulse=signal; if(signal) start(); setChanged(); }
        if(station.equals("vivarium")) { habitat.tick(); return; }
        if(pending.isEmpty()) return;
        if(!formed()) { status=NEED_FRAME; return; }
        if(elapsed<total) {
            if(energy.getAmountAsInt()<cost) { status=NEED_POWER; return; }
            if(cost>0) energy.set(energy.getAmountAsInt()-cost);
            elapsed++; status=RUNNING; setChanged();
        }
        if(elapsed<total) return;
        if(!fits(pending)) { status=OUTPUT_FULL; return; }
        if(getItem(3).isEmpty()) slots.set(3,pending); else getItem(3).grow(pending.getCount());
        pending=ItemStack.EMPTY;
        for(int i=5;i<=7;i++) slots.set(i,ItemStack.EMPTY);
        status=FINISHED; cost=0; setChanged();
        level.playSound(null,worldPosition,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.55f,1.25f);
        if(level instanceof ServerLevel s) s.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,worldPosition.getX()+.5,worldPosition.getY()+1.1,worldPosition.getZ()+.5,6,.16,.1,.16,.015);
    }
    final ContainerData display=new ContainerData() {
        public int get(int i) { return switch(i) {
            case 0 -> elapsed; case 1 -> total; case 2 -> energy.getAmountAsInt(); case 3 -> status;
            case 4 -> java.util.List.of("still","loom","scope","incubator","prism","vivarium").indexOf(station);
            case 5 -> cost; case 6,7,8 -> habitat.population[i-6]; case 9 -> habitat.epochs%30000; case 10 -> habitat.climate; default -> 0;
        }; }
        public void set(int i,int value) {}
        public int getCount() { return 11; }
    };
    @Override public int[] getSlotsForFace(Direction side) {
        if(station.equals("scope")) return SCAN;
        if(side==Direction.DOWN) return OUTPUT;
        return side==Direction.UP || !powered()?INPUTS:CHARGE;
    }
    @Override public boolean canPlaceItem(int i,ItemStack s) { return (!station.equals("scope") || i==0) && i>=0 && (i<3 || i==4 && powered() && Helix.is(s,"charge_cell")); }
    @Override public boolean canPlaceItemThroughFace(int i,ItemStack s,Direction d) { return canPlaceItem(i,s); }
    @Override public boolean canTakeItemThroughFace(int i,ItemStack s,Direction d) { return i==3 || (station.equals("scope") && i==0); }
    @Override public int getContainerSize() { return 8; }
    @Override protected NonNullList<ItemStack> getItems() { return slots; }
    @Override protected void setItems(NonNullList<ItemStack> items) { slots=items; }
    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected AbstractContainerMenu createMenu(int id,Inventory inv) { return new LabMenu(id,inv,this,display); }
    @Override protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out); if(station.equals("vivarium")) habitat.save(out); ContainerHelper.saveAllItems(out,slots); energy.serialize(out);
        out.store("batch",ItemStack.OPTIONAL_CODEC,pending); out.putInt("elapsed",elapsed); out.putInt("total",total);
        out.putInt("cost",cost); out.putInt("status",status); out.putBoolean("pulse",pulse);
    }
    @Override protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in); if(station.equals("vivarium")) habitat.load(in); ContainerHelper.loadAllItems(in,slots); energy.deserialize(in);
        pending=in.read("batch",ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY); elapsed=in.getIntOr("elapsed",0);
        total=in.getIntOr("total",0); cost=in.getIntOr("cost",0); status=in.getIntOr("status",0); pulse=in.getBooleanOr("pulse",false);
    }
}
