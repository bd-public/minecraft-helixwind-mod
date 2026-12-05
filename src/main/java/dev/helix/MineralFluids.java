package dev.helix;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.registries.*;

final class MineralFluids {
    static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES,"helix");
    static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(Registries.FLUID,"helix");
    static final List<MineralFluids> ALL=List.of(new MineralFluids("copper"),new MineralFluids("emerald"),new MineralFluids("diamond"));
    final String name;
    final Supplier<FluidType> type;
    final Supplier<BaseFlowingFluid.Source> source;
    final Supplier<BaseFlowingFluid.Flowing> flowing;
    final Supplier<LiquidBlock> block;
    final DeferredItem<BucketItem> bucket;
    MineralFluids(String name) {
        this.name=name;
        String id=name+"_nectar";
        type=TYPES.register(id,() -> new FluidType(FluidType.Properties.create().density(1500).viscosity(2100).lightLevel(3)));
        source=FLUIDS.register(id,() -> new BaseFlowingFluid.Source(properties()));
        flowing=FLUIDS.register("flowing_"+id,() -> new BaseFlowingFluid.Flowing(properties()));
        block=Helix.BLOCKS.registerBlock(id,p -> new LiquidBlock(source.get(),p),() -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
        bucket=Helix.ITEMS.registerItem(id+"_bucket",p -> new BucketItem(source.get(),p),p -> p.stacksTo(1).craftRemainder(Items.BUCKET));
        Helix.catalog.put(id+"_bucket",bucket);
    }
    BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(type,source,flowing).block(block).bucket(bucket).tickRate(12).levelDecreasePerBlock(2);
    }
    static int genome(ItemStack stack) {
        for(int i=0;i<ALL.size();i++) if(Helix.is(stack,ALL.get(i).name+"_genome")) return i;
        return -1;
    }
    static void register(IEventBus bus) { TYPES.register(bus); FLUIDS.register(bus); }
}
