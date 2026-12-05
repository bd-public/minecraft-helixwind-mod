package dev.helix;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.*;

@Mod("helix")
public final class Helix {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("helix");
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("helix");
    static final DeferredRegister.Entities CREATURES = DeferredRegister.createEntities("helix");
    static final DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<CrystalBat>> BAT =
        CREATURES.registerEntityType("crystal_bat", CrystalBat::new, net.minecraft.world.entity.MobCategory.CREATURE, b -> b.sized(.5f,.9f).clientTrackingRange(8));
    static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "helix");
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU,"helix");
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"helix");
    static final Map<String, DeferredItem<? extends Item>> catalog = new LinkedHashMap<>();
    static final Map<String, DeferredBlock<LabBlock>> machines = new LinkedHashMap<>();
    static final DeferredBlock<Block> FRAME = BLOCKS.registerSimpleBlock("chamber_frame", p -> p.strength(3).sound(SoundType.COPPER));
    static {
        for (String name : List.of("still","loom","scope","incubator","prism","vivarium")) {
            var block = BLOCKS.registerBlock(name, LabBlock::new, p -> p.strength(3).sound(SoundType.COPPER).noOcclusion());
            machines.put(name,block);
            catalog.put(name,ITEMS.registerSimpleBlockItem(block));
        }
        catalog.put("chamber_frame",ITEMS.registerSimpleBlockItem(FRAME));
        for (String name : List.of("protein","dna","pool","cell","colony","ovum","pollen","embryo","decagem","hectagem","diamond_genome","copper_genome","emerald_genome","charge_cell"))
            catalog.put(name,ITEMS.registerSimpleItem(name));
        catalog.put("sampler",ITEMS.registerSimpleItem("sampler",p -> p.stacksTo(1)));
        catalog.put("field_dna",ITEMS.registerSimpleItem("field_dna"));
        catalog.put("crystal_roost",ITEMS.registerItem("crystal_roost",CrystalBat.Roost::new,p -> p.stacksTo(16)));
        catalog.put("field_notes",ITEMS.registerItem("field_notes",Atlas::new,p -> p.stacksTo(1)));
        catalog.put("echo_virus",ITEMS.registerItem("echo_virus",Specimens.Vial::new,p -> p.stacksTo(16)));
        catalog.put("calf_capsule",ITEMS.registerItem("calf_capsule",Specimens.Capsule::new,p -> p.stacksTo(16)));
    }
    static final Supplier<BlockEntityType<Lab>> LAB = ENTITIES.register("lab",() -> new BlockEntityType<>(Lab::new,
        machines.values().stream().map(Supplier::get).toArray(Block[]::new)));
    static final Supplier<MenuType<LabMenu>> MENU = MENUS.register("lab",() -> new MenuType<>(LabMenu::new, FeatureFlags.DEFAULT_FLAGS));
    static {
        TABS.register("foundry",() -> CreativeModeTab.builder().title(Component.translatable("tab.helix"))
            .icon(() -> stack("dna")).displayItems((params,out) -> catalog.values().forEach(i -> out.accept(i.get()))).build());
    }
    public Helix(IEventBus bus) {
        MineralFluids.register(bus);
        CREATURES.register(bus);
        bus.addListener(CrystalBat::attributes);
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); MENUS.register(bus); TABS.register(bus);
        bus.addListener(Helix::capabilities);
        NeoForge.EVENT_BUS.addListener(Specimens::interact); NeoForge.EVENT_BUS.addListener(Specimens::breed);
        NeoForge.EVENT_BUS.addListener(Atlas::firstLogin);
        if(net.neoforged.fml.ModList.get().isLoaded("agricraft")) FieldCross.registerTooltips();
    }
    static void capabilities(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.Item.BLOCK, LAB.get(), (lab,side) -> new net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper(lab,side==null ? net.minecraft.core.Direction.UP : side));
        e.registerBlockEntity(Capabilities.Energy.BLOCK, LAB.get(), (lab,side) -> lab.powered() ? lab.energy : null);
        
    }
    static Identifier id(String path) { return Identifier.fromNamespaceAndPath("helix",path); }
    static ItemStack stack(String id) { return new ItemStack(catalog.get(id).get()); }
    static boolean is(ItemStack stack,String id) { return stack.is(catalog.get(id).get()); }
}
