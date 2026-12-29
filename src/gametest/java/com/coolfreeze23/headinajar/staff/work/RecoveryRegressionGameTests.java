package com.coolfreeze23.headinajar.staff.work;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.entity.*;
import com.coolfreeze23.headinajar.form.*;
import com.coolfreeze23.headinajar.genetics.*;
import com.coolfreeze23.headinajar.mecha.*;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.module.*;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import java.util.function.Consumer;

/** Ownership, payment and recovery regressions. Each scenario runs on a server. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class RecoveryRegressionGameTests {
    static final BlockPos AT = new BlockPos(7, 2, 7);
    static ServerPlayer player(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        p.spawnInvulnerableTime = 0;
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(AT.east(3)));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        return p;
    }
    static void done(GameTestHelper h, ServerPlayer p) {
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }
    static AssemblyGantryBlockEntity prepare(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.ASSEMBLY_GANTRY.get());
        var be = (AssemblyGantryBlockEntity) h.getBlockEntity(AT);
        be.energy().set(50000);
        be.items().setStackInSlot(0, new ItemStack(ModRegistry.frameItem(MechaFrame.HOPPER)));
        be.items().setStackInSlot(2, new ItemStack(ModRegistry.mechaModule(MechaModule.HYDRAULIC_LEGS)));
        return be;
    }

    @GameTest(template = "platform")
    public static void breakDuringBuild(GameTestHelper h) {
        var p = player(h);
        var be = prepare(h);
        h.assertTrue(be.button(p, AssemblyGantryMenu.ASSEMBLE), "the Gantry did not start the Hopper build");
        h.setBlock(AT, Blocks.AIR);
        h.runAfterDelay(14, () -> {
            h.assertTrue(dropped(h, ModRegistry.frameItem(MechaFrame.HOPPER)) == 1
                    && dropped(h, ModRegistry.mechaModule(MechaModule.HYDRAULIC_LEGS)) == 1
                    && h.getEntities(ModRegistry.mechaType(MechaFrame.HOPPER)).isEmpty(), "lost or duplicated pending build");
            done(h, p);
        });
    }

    @GameTest(template = "platform")
    public static void changeFrame(GameTestHelper h) {
        var p = player(h);
        var be = prepare(h);
        int slot = 2 + MechaFrame.HOPPER.firstIndex(MechaModule.Slot.CORE);
        var core = new ItemStack(ModRegistry.mechaModule(MechaModule.GALVANIC_STACK));
        h.assertTrue(be.items().insertItem(slot, core, false).isEmpty(), "the Hopper rejected the first Galvanic Stack");
        be.items().extractItem(0, 1, false);
        be.items().insertItem(0, new ItemStack(ModRegistry.frameItem(MechaFrame.BULWARK)), false);
        h.assertTrue(!be.items().isItemValid(slot, core), "the Bulwark still accepts a core in the old Hopper slot");
        h.assertTrue(be.items().insertItem(slot+1, core.copy(), false).isEmpty(), "the Bulwark rejected the second Galvanic Stack");
        h.assertFalse(be.button(p, AssemblyGantryMenu.ASSEMBLE), "assembled invalid mixed sockets");
        h.assertTrue(be.items().getStackInSlot(slot).is(core.getItem()) && be.items().getStackInSlot(slot+1).is(core.getItem())
                && be.frame() == MechaFrame.BULWARK && be.energy().getEnergyStored() == 50000, "invalid build took parts or power");
        done(h, p);

    }

    @GameTest(template = "platform")
    public static void replacedMachine(GameTestHelper h) {
        var p = player(h);
        var be = prepare(h);
        var menu = be.createMenu(13, p.getInventory(), p);
        h.setBlock(AT, Blocks.CHEST);
        h.assertFalse(menu.stillValid(p), "old menu is still valid");
        p.getInventory().items.set(8, new ItemStack(ModRegistry.frameItem(MechaFrame.KITE)));
        h.assertTrue(menu.quickMoveStack(p, menu.slots.size()-1).isEmpty(), "old menu accepted an item");
        h.assertTrue(be.isRemoved() && p.getInventory().items.get(8).is(ModRegistry.frameItem(MechaFrame.KITE)), "stale transfer took the frame");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void cancelledBody(GameTestHelper h) {
        var p = player(h);
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        var state = FormActions.state(p);
        state.setForm(Form.LINKED);
        state.setCarryingHead(true);
        Consumer<EntityJoinLevelEvent> deny = ev -> {if (ev.getEntity() instanceof HeadlessBody) ev.setCanceled(true); };
        NeoForge.EVENT_BUS.addListener(deny);
        try {
            h.assertFalse(FormActions.linkedToJar(p), "swap succeeded despite veto");
            h.assertTrue(p.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE) && state.body() == null
                    && state.form() == Form.LINKED && state.carryingHead(), "rejected swap changed gear or form");
            h.assertFalse(FormActions.bodyDied(p), "rejected corpse consumed a death");
            h.assertTrue(p.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), "rejected death lost equipment");
        } finally { NeoForge.EVENT_BUS.unregister(deny); }
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void chairCommitBoundary(GameTestHelper h) {
        var p = player(h);
        h.setBlock(AT, ModRegistry.SEPARATION_CHAIR.get());
        var c = (SeparationChairBlockEntity)h.getBlockEntity(AT);
        c.items().setStackInSlot(0, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        c.items().setStackInSlot(1, new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        c.items().setStackInSlot(2, new ItemStack(ModRegistry.COLLAR_CAM.get()));
        c.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 4));
        c.energy().set(50000);
        var seat = SeatEntity.at(h.getLevel(), h.absolutePos(AT), net.minecraft.core.Direction.NORTH);
        h.assertTrue(p.startRiding(seat, true) && c.sign(p), "the patient could not sit and sign for separation");
        for (int i = 0;i<SeparationChairBlockEntity.CUT_TICK;i++)
            SeparationChairBlockEntity.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        h.assertTrue(c.opTick() == SeparationChairBlockEntity.CUT_TICK, "the chair did not reach CUT_TICK before finishNow");
        c.finishNow(p);
        var s = FormActions.state(p);
        h.assertTrue(!c.running() && s.form() == Form.BODY && c.energy().getEnergyStored() == 50000 - SeparationChairBlockEntity.energyCost()/4
                && !c.items().getStackInSlot(0).isEmpty() && !c.items().getStackInSlot(1).isEmpty()
                && !c.items().getStackInSlot(2).isEmpty() && c.items().getStackInSlot(3).getCount() == 4, "unpaid procedure finished");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void trustAfterBoarding(GameTestHelper h) {
        var p = player(h);
        var rider = player(h);
        var s = FormActions.state(p);
        s.setForm(Form.JAR);
        s.setCharge(5000);
        s.setModule(0, new ItemStack(ModRegistry.module(ModuleType.TELEKINESIS)));
        var horse = h.spawn(EntityType.HORSE, AT);
        h.assertTrue(Telekinesis.whyNot(p, horse) == null, "the unmounted horse was already ineligible for Telekinesis");
        s.setHeldEntity(horse.getId());
        h.assertTrue(rider.startRiding(horse, true) && Telekinesis.whyNot(p, horse) != null,
                "the rider could not board or did not block Telekinesis");
        Telekinesis.tick(p, s);
        h.assertTrue(s.heldEntity() < 0 && s.charge() == 5000, "held untrusted passenger");
        s.setHeldEntity(horse.getId());
        Telekinesis.throwHeld(p, s);
        h.assertTrue(s.heldEntity() < 0 && s.charge() == 5000, "threw untrusted passenger");
        h.getLevel().getServer().getPlayerList().remove(rider);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void prematureRegrowth(GameTestHelper h) {
        var p = player(h);
        var genes = p.getData(ModRegistry.GENES);
        genes.serums.add(new Serum(java.util.List.of(new Serum.Entry(Gene.REGROWTH, 1f)), 100));
        genes.changed();
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        p.doTick(); // LivingEntity applies equipment modifiers during the equipment update.
        h.assertTrue(p.getArmorValue() == 8, "diamond armour was not applied before damage");
        p.setHealth(10);
        p.hurt(h.getLevel().damageSources().mobAttack(h.spawn(EntityType.COW, AT)), 10);
        h.assertTrue(p.isAlive() && p.getHealth() < 10 && !p.getPersistentData().contains(GeneEvents.REGROWTH_READY), "armour did not save Regrowth");
        p.invulnerableTime = 0;
        p.hurt(h.getLevel().damageSources().generic(), 100);
        h.assertTrue(p.isAlive() && Math.abs(p.getHealth() - p.getMaxHealth() * 0.3f) < 0.01f
                && p.getPersistentData().getLong(GeneEvents.REGROWTH_READY) > h.getLevel().getGameTime(), "lethal hit did not use Regrowth");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void passengerCourier(GameTestHelper h) {
        var p = player(h);
        var state = FormActions.state(p);
        state.setForm(Form.JAR);
        var b = h.spawn(ModRegistry.HEADLESS_BODY.get(), AT.west(5));
        b.setOwner(p.getUUID(), "Test");
        state.setBody(b.getUUID());
        var cart = h.spawn(EntityType.MINECART, AT.west(5));
        h.assertTrue(b.startRiding(cart, true), "body did not board cart");
        HeadRegistry.get(p).setBody(p.getUUID(), new HeadRegistry.Body(b.getUUID(), HeadRegistry.Spot.of(b), false));
        h.assertTrue(Courier.deliver(p), "courier failed");
        h.runAfterDelay(3, () -> {
            h.assertTrue(!b.isPassenger() && b.distanceTo(p) < 4, "body returned to its vehicle");
            done(h, p);
        });
    }

    @GameTest(template = "platform")
    public static void lowPowerThrow(GameTestHelper h) {
        var p = player(h);
        var state = FormActions.state(p);
        state.setForm(Form.JAR);
        state.setCharge(1);
        state.setModule(0, new ItemStack(ModRegistry.module(ModuleType.TELEKINESIS)));
        var cow = h.spawn(EntityType.COW, AT);
        state.setHeldEntity(cow.getId());
        Telekinesis.throwHeld(p, state);
        h.assertTrue(cow.getDeltaMovement().length() < 0.1 && state.charge() == 1 && state.heldEntity() < 0, "underpaid throw");
        state.setHeldEntity(cow.getId());
        state.setCharge(2000);
        Telekinesis.throwHeld(p, state);
        h.assertTrue(cow.getDeltaMovement().length() > 1.5 && state.charge() == 0, "exactly funded throw failed");
        done(h, p);
    }

    static int dropped(GameTestHelper h, Item i) {
        return h.getEntities(EntityType.ITEM).stream().filter(e->e.getItem().is(i)).mapToInt(e->e.getItem().getCount()).sum();
    }

    @GameTest(template = "platform")
    public static void foxDelivery(GameTestHelper h) {
        var p = player(h);
        var fox = h.spawn(EntityType.FOX, AT.east(2));
        var d = Workforce.hire(p, fox);
        d.carried.add(new ItemStack(Items.DIAMOND));
        com.coolfreeze23.headinajar.staff.work.jobs.Jobs.showCarry(fox, d);
        Detail.join(p, fox, d, new java.util.ArrayList<>());
        Pets.think(fox, d, Detail.member(fox), p, Detail.mode(p), 1);
        Workforce.letGo(p, fox);
        h.assertTrue(dropped(h, Items.DIAMOND) == 1, "fox lost or copied cargo");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void bystanderArmour(GameTestHelper h) {
        var p = player(h);
        var other = player(h);
        var z = h.spawn(EntityType.ZOMBIE, AT);
        Workforce.hire(p, z);
        h.assertTrue(!Workforce.mayOrder(z, other), "the bystander can issue orders to another player's zombie");
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_CHESTPLATE));
        p.interactOn(z, net.minecraft.world.InteractionHand.MAIN_HAND);
        other.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.LEATHER_CHESTPLATE));
        other.interactOn(z, net.minecraft.world.InteractionHand.MAIN_HAND);
        h.assertTrue(!other.getInventory().hasAnyMatching(st -> st.is(Items.DIAMOND_CHESTPLATE))
                && z.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), "stolen uniform");
        h.getLevel().getServer().getPlayerList().remove(other);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void duringNotice(GameTestHelper h) {
        var p = player(h);
        var cow = h.spawn(EntityType.COW, AT);
        Workforce.hire(p, cow);
        Workforce.letGo(p, cow);
        var lanyard = com.coolfreeze23.headinajar.registry.WorkRegistry.STAFF_LANYARD.get();
        h.assertTrue(p.getInventory().hasAnyMatching(s->s.is(lanyard)), "Let Go did not return the Staff Lanyard");
        cow.hurt(h.getLevel().damageSources().generic(), 1000f);
        h.assertTrue(dropped(h, lanyard) == 0, "a second lanyard dropped");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void conversion(GameTestHelper h) {
        var p = player(h);
        var v = h.spawn(EntityType.VILLAGER, AT);
        var z = h.spawn(EntityType.ZOMBIE, AT.west());
        var d = Workforce.hire(p, v);
        d.carried.add(new ItemStack(Items.DIAMOND));
        var server = h.getLevel().getServer();
        var old = h.getLevel().getDifficulty();
        try {
            server.setDifficulty(net.minecraft.world.Difficulty.HARD, true);
            v.hurt(h.getLevel().damageSources().mobAttack(z), 1000f);
            var converted = h.getEntities(EntityType.ZOMBIE_VILLAGER);
            h.assertTrue(converted.size() == 1, "expected exactly one zombie villager after conversion");
            h.assertTrue(d.carried.isEmpty() && Workforce.data(converted.getFirst()) == null && dropped(h, Items.DIAMOND) == 1, "conversion lost or copied cargo");
        } finally {server.setDifficulty(old, true);}
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void loneGraft(GameTestHelper h) {
        var m = h.spawn(ModRegistry.mechaType(MechaFrame.CHIMERA), AT);
        var gene = Chimera.geneOf(EntityType.HORSE, new boolean[2]);
        h.assertTrue(gene == Gene.EQUINE_GAIT, "the horse did not supply Equine Gait");
        m.setBattery(5000);
        m.setGraft(h.getLevel().getGameTime(), gene, 0);
        Chimera.genes(m);
        h.assertTrue(GeneEffects.has(m, gene), "the Chimera's gene effects omitted its active graft");
        var speed = m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        var key = HeadInAJar.id("gene_equine_gait");
        GeneEffects.tick(m);
        h.assertTrue(speed.hasModifier(key), "timed graft required another gene");
        Genetics.genes(m).mutations.add(Gene.GILLS);
        Genetics.genes(m).changed();
        GeneEffects.tick(m);
        h.assertTrue(speed.hasModifier(key), "unrelated gene did not restore speed");
        m.setGraft(-1, null, 0);
        Chimera.genes(m);
        GeneEffects.tick(m);
        h.assertFalse(speed.hasModifier(key), "expired graft retained speed");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void rejectedCheckout(GameTestHelper h) {
        var p = player(h);
        h.setBlock(AT, ModRegistry.BODY_LOCKER.get());
        var locker = (com.coolfreeze23.headinajar.block.BodyLockerBlockEntity)h.getBlockEntity(AT);
        var cow = h.spawn(EntityType.COW, AT.west(2));
        com.coolfreeze23.headinajar.host.Hosts.data(cow).host = true;
        locker.use(p);
        h.assertTrue(locker.full() && cow.isRemoved(), "the Body Locker should be full and the cow removed");
        Consumer<EntityJoinLevelEvent> deny = ev -> { if (ev.getEntity().getUUID().equals(cow.getUUID())) ev.setCanceled(true); };
        NeoForge.EVENT_BUS.addListener(deny);
        try {
            locker.use(p);
            h.assertTrue(locker.full() && h.getLevel().getEntity(cow.getUUID()) == null, "veto lost the stored host");
        } finally { NeoForge.EVENT_BUS.unregister(deny); }
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void teslaTrickle(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.TESLA_NODE.get());
        h.setBlock(AT.east(3), ModRegistry.TESLA_NODE.get());
        var one = (com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode)h.getBlockEntity(AT);
        var two = (com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode)h.getBlockEntity(AT.east(3));
        one.link(two.getBlockPos());
        one.energy().set(1000);
        for (int i = 0;i<100;i++){
            two.energy().set(9999);
            com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode.tick(h.getLevel(), one.getBlockPos(), one.getBlockState(), one);
            h.assertTrue(two.energy().getEnergyStored() == 10000, "the receiving Tesla Node did not fill its last unit of energy");
        }
        h.assertTrue(one.energy().getEnergyStored() == 894, "trickle lost the wrong amount of power");

        h.succeed();
    }

    @GameTest(template = "platform")
    public static void sameTickTrade(GameTestHelper h) {
        var p = player(h);
        var v = h.spawn(EntityType.VILLAGER, AT.north(2));
        v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN));
        h.assertTrue(!v.getOffers().isEmpty(), "the librarian had no offers before the head was stored");
        var stack = com.coolfreeze23.headinajar.item.JarredHeadItem.of(v);
        v.discard();
        h.setBlock(AT, ModRegistry.JARRED_HEAD_BLOCK.get());
        var block = (com.coolfreeze23.headinajar.block.JarredHeadBlockEntity)h.getBlockEntity(AT);
        block.load(stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag());
        h.assertTrue(block.trade(p), "could not open the jarred librarian's trades");
        var live = block.standIn();
        var offer = live.getOffers().getFirst();
        int uses = offer.getUses();
        live.notifyTrade(offer);
        h.assertTrue(offer.getUses() == uses+1, "trade not recorded on stand-in");
        p.closeContainer();
        h.assertTrue(block.trade(p), "could not reopen the jarred librarian's trades in the same tick");
        h.assertTrue(block.standIn().getOffers().getFirst().getUses() == uses + 1, "opening the same tick rewound a trade");
        p.closeContainer();
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void noGravity(GameTestHelper h) {
        var p = player(h);
        var state = FormActions.state(p);
        state.setForm(Form.JAR);
        var cow = h.spawn(EntityType.COW, AT);
        cow.setNoGravity(true);
        state.setHeldEntity(cow.getId());
        Telekinesis.release(p, state);
        h.assertTrue(cow.isNoGravity(), "removed the original NoGravity flag");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void revokeCorpseAccess(GameTestHelper h) {
        var p = player(h);
        var guest = player(h);
        var b = h.spawn(ModRegistry.HEADLESS_BODY.get(), AT);
        b.setOwner(p.getUUID(), "Test");
        b.becomeCorpse(null, false);
        var registry = HeadRegistry.get(p);
        registry.setTrust(p.getUUID(), guest.getUUID(), true);
        h.assertTrue(b.belongings().stillValid(guest), "trusted viewer denied");
        registry.setTrust(p.getUUID(), guest.getUUID(), false);
        h.assertFalse(b.belongings().stillValid(guest), "revoked viewer retained access");
        h.assertTrue(b.belongings().stillValid(p), "owner lost access");
        h.getLevel().getServer().getPlayerList().remove(guest);
        done(h, p);
    }
}
