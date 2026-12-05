package dev.helix;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid="helix")
public final class FoundryTests {
    static final Map<String,Consumer<GameTestHelper>> TESTS=Map.of("chamber",FoundryTests::chamber,"inheritance",FoundryTests::inheritance,
        "habitat",FoundryTests::habitat,"herd",FoundryTests::herd,"power",FoundryTests::power,"recipes",FoundryTests::recipes,"fluids",FoundryTests::fluids,"automation",FoundryTests::automation,"donors",FoundryTests::donors,"fieldwork",FoundryTests::fieldwork);
    static final BlockPos P=new BlockPos(2,2,2);
    @SubscribeEvent public static void functions(RegisterEvent e) {
        e.register(Registries.TEST_FUNCTION,r -> TESTS.forEach((n,f) -> r.register(Helix.id(n),f)));
    }
    @SubscribeEvent public static void tests(RegisterGameTestsEvent e) {
        var env=e.registerEnvironment(Helix.id("lab_test_env"),new TestEnvironmentDefinition.Functions(Optional.empty(),Optional.empty()));
        TESTS.keySet().forEach(n -> e.registerTest(Helix.id(n),new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION,Helix.id(n)),
            new TestData<>(env,Helix.id("empty"),100,1,true))));
    }
    static Lab machine(GameTestHelper h,String id) {
        h.setBlock(P,Helix.machines.get(id).get()); return h.getBlockEntity(P,Lab.class);
    }
    static void chamber(GameTestHelper h) {
        var l=machine(h,"incubator"); l.setItem(0,Helix.stack("pool")); l.setItem(1,new ItemStack(Items.CLAY_BALL)); l.start();
        h.assertTrue(l.status==Lab.NEED_FRAME && !l.getItem(0).isEmpty(),"Incomplete chamber must keep the culture");
        for(Direction d:Direction.Plane.HORIZONTAL) h.setBlock(P.relative(d),Helix.FRAME.get());
        h.setBlock(P.above(),Blocks.GLASS); l.start(); l.tick();
        h.assertTrue(l.status==Lab.NEED_POWER && l.elapsed==0,"Zero FE must pause the batch");
        l.energy.set(1000); l.tick(); h.setBlock(P.above(),Blocks.AIR); l.tick();
        h.assertTrue(l.elapsed==1 && l.energy.getAmountAsInt()==994,"Broken roof must pause progress and FE");
        var saved=l.saveWithoutMetadata(h.getLevel().registryAccess());
        var restored=new Lab(l.getBlockPos(),l.getBlockState()); restored.setLevel(h.getLevel());
        restored.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING,h.getLevel().registryAccess(),saved));
        h.setBlock(P.above(),Blocks.GLASS);
        for(int i=0;i<159;i++) restored.tick();
        h.assertTrue(Helix.is(restored.getItem(3),"cell") && restored.getItem(3).getCount()==2 && restored.energy.getAmountAsInt()==40,"Restored batch must deliver once and spend exactly 960 FE");
        h.succeed();
    }
    static void power(GameTestHelper h) {
        var l=machine(h,"loom");
        var cap=h.getLevel().getCapability(Capabilities.Energy.BLOCK,l.getBlockPos(),Direction.DOWN);
        h.assertTrue(cap!=null,"Missing sided NeoForge energy capability");
        try(var tx=Transaction.openRoot()) { cap.insert(160,tx); }
        h.assertTrue(l.energy.getAmountAsInt()==0,"Aborted FE transaction changed the buffer");
        try(var tx=Transaction.openRoot()) { cap.insert(160,tx); tx.commit(); }
        l.setItem(4,Helix.stack("charge_cell")); l.tick();
        h.assertTrue(l.energy.getAmountAsInt()==2560 && l.getItem(4).isEmpty(),"Pellet and committed FE did not accumulate"); h.succeed();
    }
    static void inheritance(GameTestHelper h) {
        var r=RandomSource.create(273);
        var pr=Experiments.roll("still",new ItemStack(Items.KELP),new ItemStack(Items.SUGAR),ItemStack.EMPTY,r).output();
        var dna=Experiments.roll("loom",pr,pr,new ItemStack(Items.LAPIS_LAZULI),r).output();
        var pool=Experiments.roll("loom",dna,dna,ItemStack.EMPTY,r).output();
        var cell=Experiments.roll("incubator",pool,new ItemStack(Items.CLAY_BALL),ItemStack.EMPTY,r).output();
        var col=Experiments.roll("incubator",cell,cell,new ItemStack(Items.QUARTZ),r).output();
        h.assertTrue(Genome.read(col).generation()==4,"Broken generation chain");
        var dust=new ItemStack(Items.GLOWSTONE_DUST,3);
        var three=Experiments.roll("prism",col,new ItemStack(Items.QUARTZ),dust,RandomSource.create(2)).output();
        dust.setCount(1);
        var one=Experiments.roll("prism",col,new ItemStack(Items.QUARTZ),dust,RandomSource.create(2)).output();
        h.assertTrue(Specimens.seconds(three)==3*Specimens.seconds(one),"Dose scaling");
        var p=h.makeMockPlayer(GameType.SURVIVAL); p.setItemInHand(InteractionHand.MAIN_HAND,three);
        three.getItem().use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.hasEffect(Specimens.EFFECTS.get(Genome.read(one).dominant())) && three.isEmpty(),"Vial must apply effect and be consumed");
        Set<Integer> lines=new HashSet<>();
        for(int i=0;i<100;i++) lines.add(Genome.cross(Genome.read(col),Genome.read(cell),ItemStack.EMPTY,r).lineage());
        h.assertTrue(lines.size()>95,"Lineage identity must vary"); h.succeed();
    }
    static void habitat(GameTestHelper h) {
        var l=machine(h,"vivarium"); l.energy.set(24000);
        l.setItem(0,Genome.WILD.specimen("colony",3)); l.start(); l.start(); l.start();
        h.setBlock(P.east(),Blocks.MAGMA_BLOCK); l.setItem(1,new ItemStack(Items.KELP,10));
        for(int i=0;i<600;i++) l.tick();
        h.assertTrue(l.habitat.epochs==3 && l.habitat.climate==0 && l.getItem(1).getCount()==7,"Climate, clock or food wrong");
        l.start(); h.assertTrue(Helix.is(l.getItem(3),"colony"),"Expected living sample");
        l.setItem(1,ItemStack.EMPTY); for(int i=0;i<5000;i++) l.tick();
        h.assertTrue(l.habitat.total()==0,"Unfed populations should go extinct"); h.succeed();
    }
    static void herd(GameTestHelper h) {
        var level=h.getLevel(); var player=h.makeMockPlayer(GameType.SURVIVAL);
        var egg=Experiments.roll("loom",Helix.stack("ovum"),Helix.stack("pollen"),Helix.stack("colony"),level.getRandom()).output();
        var cap=Experiments.roll("incubator",egg,Helix.stack("diamond_genome"),new ItemStack(Items.HAY_BLOCK),level.getRandom()).output();
        var p=h.absolutePos(P); player.setItemInHand(InteractionHand.MAIN_HAND,cap);
        var hit=new BlockHitResult(p.getCenter(),Direction.UP,p,false);
        cap.getItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
        var cows=level.getEntities(EntityType.COW,new AABB(p.above()).inflate(.5),x -> true);
        h.assertTrue(cows.size()==1 && cows.getFirst().isBaby(),"Calf was not born");
        var cow=cows.getFirst(); cow.setAge(0);
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BUCKET));
        Specimens.interact(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,cow));
        h.assertTrue(Helix.is(player.getMainHandItem(),"diamond_nectar_bucket"),"Milk must be liquid diamond");
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BUCKET));
        Specimens.interact(new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,cow));
        h.assertTrue(player.getMainHandItem().is(Items.BUCKET),"Cooldown allowed double milking"); h.succeed();
    }
    static void donors(GameTestHelper h) {
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,Helix.stack("sampler"));
        for(int i=0;i<2;i++) {
            var cow=EntityType.COW.create(h.getLevel(),EntitySpawnReason.COMMAND); cow.setUUID(new UUID(42,10+i));
            var e=new PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,cow);
            Specimens.interact(e); Specimens.interact(e);
        }
        int a=0,b=0;
        for(int i=0;i<player.getInventory().getContainerSize();i++) {
            var s=player.getInventory().getItem(i); if(Helix.is(s,"ovum")) a+=s.getCount(); if(Helix.is(s,"pollen")) b+=s.getCount();
        }
        h.assertTrue(a==1 && b==1,"Donor roles or cooldown failed"); h.succeed();
    }
    static void fluids(GameTestHelper h) {
        for(var mineral:MineralFluids.ALL) {
            var bucket=new ItemStack(mineral.bucket.get());
            var inventory=new SimpleContainer(bucket);
            var access=net.neoforged.neoforge.transfer.access.ItemAccess.forHandlerIndexStrict(
                net.neoforged.neoforge.transfer.item.VanillaContainerWrapper.of(inventory),0);
            var handler=bucket.getCapability(Capabilities.Fluid.ITEM,access);
            h.assertTrue(handler!=null && handler.getAmountAsLong(0)==1000 && handler.getResource(0).getFluid()==mineral.source.get(),"Tank cannot read "+mineral.name);
            try(var tx=Transaction.openRoot()) {
                h.assertTrue(handler.extract(0,handler.getResource(0),1000,tx)==1000,"Bucket drain failed"); tx.commit();
            }
            h.assertTrue(access.getResource().is(Items.BUCKET),"Expected empty bucket after transfer");
            h.setBlock(P,mineral.block.get());
            var state=h.getBlockState(P);
            h.assertTrue(state.getFluidState().isSource(),"Missing fluid source");
            var picked=mineral.block.get().pickupBlock(null,h.getLevel(),h.absolutePos(P),state);
            h.assertTrue(picked.is(mineral.bucket.get()) && h.getBlockState(P).isAir(),"World bucket pickup failed");
        }
        h.succeed();
    }
    static void automation(GameTestHelper h) {
        var lab=machine(h,"still"); lab.setItem(0,new ItemStack(Items.WHEAT)); lab.setItem(1,new ItemStack(Items.SUGAR));
        h.setBlock(P.west(),Blocks.REDSTONE_BLOCK); lab.tick();
        h.assertTrue(!lab.getItem(5).isEmpty() && lab.elapsed==1,"Redstone pulse must seal a batch");
        var level=h.getLevel();
        var up=level.getCapability(Capabilities.Item.BLOCK,lab.getBlockPos(),Direction.UP);
        var internal=level.getCapability(Capabilities.Item.BLOCK,lab.getBlockPos(),null);
        h.assertTrue(up.size()==3 && internal.size()==3,"Hidden reserved slots exposed");
        for(int i=0;i<59;i++) lab.tick();
        var down=level.getCapability(Capabilities.Item.BLOCK,lab.getBlockPos(),Direction.DOWN);
        try(var tx=Transaction.openRoot()) {
            h.assertTrue(down.extract(0,down.getResource(0),2,tx)==2,"Failed to extract finished protein");tx.commit();
        }
        h.assertTrue(lab.getItem(3).isEmpty(),"Duplicate output after extraction"); h.succeed();
    }
    static void recipes(GameTestHelper h) {
        var level=h.getLevel();
        for(String id:List.of("still","scope","loom","incubator","prism","charge_cell","sampler","copper_genome","diamond_crystallization","vivarium"))
            h.assertTrue(level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE,Helix.id(id))).isPresent(),"Missing recipe "+id);
        ItemStack input=new ItemStack(Items.DIAMOND,10);
        for(String next:List.of("decagem","hectagem","diamond_genome")) {
            var result=Experiments.roll("still",input,ItemStack.EMPTY,ItemStack.EMPTY,level.getRandom());
            h.assertTrue(result.a()==10 && Helix.is(result.output(),next),"Invalid compression step "+next);
            input=result.output().copyWithCount(10);
        }
        if(net.neoforged.fml.ModList.get().isLoaded("agricraft")) {
            var key=ResourceKey.create(Registries.RECIPE,net.minecraft.resources.Identifier.fromNamespaceAndPath("agricraft","magnifying_helmet"));
            var recipe=level.recipeAccess().byKey(key).orElseThrow().value();
            var buf=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),level.registryAccess(),
                net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
            try {
                net.minecraft.world.item.crafting.Recipe.STREAM_CODEC.encode(buf,recipe);
                h.assertTrue(net.minecraft.world.item.crafting.Recipe.STREAM_CODEC.decode(buf).equals(recipe),"SMFT helmet recipe network round trip failed");
            } finally { buf.release(); }
        }
        h.succeed();
    }
    static void fieldwork(GameTestHelper h) {
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        Atlas.giveOnce(player);
        Atlas.giveOnce(player);
        h.assertTrue(player.getInventory().countItem(Helix.catalog.get("field_notes").get())==1,"Repeat login duplicated or lost atlas");
        boolean agri=net.neoforged.fml.ModList.get().isLoaded("agricraft");
        h.assertTrue(Atlas.contents(agri).pages().size()==(agri?24:21),"Incorrect chapter count");
        var advancements=h.getLevel().getServer().getAdvancements();
        for (String key:List.of("field_notes","read_atlas","still","protein","scope","formed","cell","colony","birth","crystal_roost","crystal_harvest"))
            h.assertTrue(advancements.get(Helix.id("field/"+key))!=null,"Missing chapter "+key);
        h.assertTrue((advancements.get(Helix.id("field/selected_seed"))!=null)==agri,"Optional branch mismatch");
        var culture=new Genome(10,20,30,100,5,91).specimen("colony",1);
        var job=Experiments.roll("incubator",culture,new ItemStack(Items.AMETHYST_SHARD),new ItemStack(Items.SWEET_BERRIES),h.getLevel().getRandom());
        var cocoon=job.output();
        h.assertTrue(job.ticks()*job.fe()==2400 && Genome.read(cocoon).stone()==100,"Crystal creature lost inherited trait");
        player.setItemInHand(InteractionHand.MAIN_HAND,cocoon);
        var pos=h.absolutePos(P);
        cocoon.getItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(pos.getCenter(),Direction.UP,pos,false)));
        var bats=h.getLevel().getEntities(Helix.BAT.get(),new AABB(pos.above()).inflate(.5),b -> true);
        h.assertTrue(bats.size()==1 && cocoon.isEmpty(),"Custom bat failed to emerge");
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.SWEET_BERRIES,3));
        var bat=bats.getFirst();
        bat.mobInteract(player,InteractionHand.MAIN_HAND);
        bat.mobInteract(player,InteractionHand.MAIN_HAND);
        h.assertTrue(player.getInventory().countItem(Items.AMETHYST_SHARD)==1 && player.getMainHandItem().getCount()==2,"Harvest cooldown failed");
        h.assertTrue(bat.getPersistentData().getLongOr("helix_next_shed",0)-h.getLevel().getGameTime()==2400,"Inherited cooldown failed");
        if(agri) FieldCrossTests.plant(h);
        h.succeed();
    }
}
