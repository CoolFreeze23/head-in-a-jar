package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.BodyPrinterBlockEntity;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.FormEvents;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class HeadContinuityGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 7);

    private static void vetoHeads(ServerPlayer owner, Runnable action) {
        Consumer<EntityJoinLevelEvent> veto = event -> {
            if (event.getEntity() instanceof HeadJarEntity head && owner.getUUID().equals(head.ownerId())) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            action.run();
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }
    }

    @GameTest(template = "platform")
    public static void offlinePersonalPrintWaitsThroughReload(GameTestHelper h) {
        var level = h.getLevel();
        var access = level.registryAccess();
        var owner = UUID.randomUUID();
        var heads = HeadRegistry.get(level.getServer());
        h.setBlock(AT, ModRegistry.BODY_PRINTER.get());
        var printer = (BodyPrinterBlockEntity) h.getBlockEntity(AT);
        var tag = printer.saveWithoutMetadata(access);
        tag.putUUID("Client", owner);
        tag.putInt("Progress", BodyPrinterBlockEntity.TICKS - 1);
        printer.loadWithComponents(tag, access);
        printer.energy().set(1000);
        BodyPrinterBlockEntity.serverTick(level, printer.getBlockPos(), printer.getBlockState(), printer);
        int power = printer.energy().getEnergyStored();
        printer.loadWithComponents(printer.saveWithoutMetadata(access), access);
        h.runAfterDelay(25, () -> {
            h.assertTrue(printer.progress() == BodyPrinterBlockEntity.TICKS && heads.body(owner) == null,
                    "released an absent player's body or lost the paid job");
            h.assertValueEqual(printer.energy().getEnergyStored(), power, "paid twice while offline");
            h.assertTrue(owner.equals(printer.saveWithoutMetadata(access).getUUID("Client")), "lost the customer's ID");
            h.succeed();
        });
    }

    @GameTest(template = "platform")
    public static void onlyConfirmedHeadLossAppliesOnLogin(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT);
        var heads = HeadRegistry.get(p);
        var id = p.getUUID();
        var entity = UUID.randomUUID();
        var login = new PlayerEvent.PlayerLoggedInEvent(p);
        FormActions.state(p).setForm(Form.LINKED);
        heads.setHead(id, new HeadRegistry.Head(HeadRegistry.Where.ENTITY, HeadRegistry.Spot.of(p), entity));
        h.assertFalse(heads.headDestroyed(id, UUID.randomUUID(), false), "a stale jar claimed the live one");
        FormEvents.loggedIn(login);
        h.assertTrue(p.isAlive() && heads.head(id) != null, "an unloaded head was treated as destroyed");
        h.assertTrue(heads.headDestroyed(id, entity, true), "loss not recorded");
        var saved = heads.save(new CompoundTag(), h.getLevel().registryAccess());
        h.assertTrue(saved.getList("lostHeads", Tag.TAG_COMPOUND).stream().anyMatch(row ->
                row instanceof CompoundTag loss && id.equals(loss.getUUID("player")) && loss.getBoolean("heat")), "loss did not persist");
        FormEvents.loggedIn(login);
        h.assertTrue(!p.isAlive() && heads.body(id) == null, "head destruction did not produce a real death");
        var after = heads.save(new CompoundTag(), h.getLevel().registryAccess());
        h.assertTrue(after.getList("lostHeads", Tag.TAG_COMPOUND).stream().noneMatch(row ->
                row instanceof CompoundTag loss && id.equals(loss.getUUID("player"))), "death would repeat on login");
        TestPlayers.done(h, p);
    }

    @GameTest(template = "platform")
    public static void failedSeparationReturnsTheWholePayment(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT.east(3));
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        h.setBlock(AT, ModRegistry.SEPARATION_CHAIR.get());
        var chair = (SeparationChairBlockEntity) h.getBlockEntity(AT);
        var access = h.getLevel().registryAccess();
        var tag = chair.saveWithoutMetadata(access);
        tag.putUUID("Patient", p.getUUID());
        tag.putInt("OpTick", 150);
        tag.putBoolean("Botched", true);
        tag.put("InJar", new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()).saveOptional(access));
        tag.put("InGoggles", new ItemStack(ModRegistry.RELAY_GOGGLES.get()).saveOptional(access));
        var collar = new ItemStack(ModRegistry.COLLAR_CAM.get());
        tag.put("InCollar", collar.saveOptional(access));
        tag.put("InSaline", new ItemStack(ModRegistry.SALINE_BOTTLE.get(), SeparationChairBlockEntity.SALINE_NEEDED).saveOptional(access));
        chair.loadWithComponents(tag, access);
        vetoHeads(p, () -> chair.finishNow(p));
        h.assertTrue(!chair.running() && !chair.committed() && FormActions.state(p).form() == Form.BODY, "failed cut left patient linked");
        h.assertTrue(p.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET) && HeadRegistry.get(p).head(p.getUUID()) == null,
                "failed cut took helmet or published a phantom jar");
        var slots = chair.items();
        h.assertTrue(slots.getStackInSlot(SeparationChairBlockEntity.SLOT_JAR).is(ModRegistry.LIFE_SUPPORT_JAR.get())
                && slots.getStackInSlot(SeparationChairBlockEntity.SLOT_GOGGLES).is(ModRegistry.RELAY_GOGGLES.get())
                && ItemStack.matches(collar, slots.getStackInSlot(SeparationChairBlockEntity.SLOT_COLLAR))
                && slots.getStackInSlot(SeparationChairBlockEntity.SLOT_SALINE).getCount() == SeparationChairBlockEntity.SALINE_NEEDED,
                "missing payment or damaged collar");
        h.assertValueEqual(chair.energy().getEnergyStored(), SeparationChairBlockEntity.energyCost(), "lost operation power");
        TestPlayers.done(h, p);
    }

    @GameTest(template = "platform")
    public static void refusedCradleSatchelAndSwapKeepExactlyOneHead(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT.east(3));
        var heads = HeadRegistry.get(p);
        var id = p.getUUID();
        var state = FormActions.state(p);
        var at = h.absoluteVec(Vec3.atBottomCenterOf(AT));
        h.setBlock(AT, ModRegistry.CRADLE.get());
        var cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(AT);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()),
                new ItemStack(ModRegistry.RELAY_GOGGLES.get()), new ItemStack(ModRegistry.COLLAR_CAM.get()), at, cradle),
                        "Could not dock the player's head in the Cradle");
        vetoHeads(p, () -> {
            h.setBlock(AT, Blocks.AIR);
            h.assertTrue(state.carryingHead() && heads.head(id).where() == HeadRegistry.Where.CARRIED, "broken cradle lost its head");
            h.assertFalse(FormActions.setDownHeadAt(p, at), "set down a vetoed head");
            h.assertTrue(state.carryingHead() && heads.head(id).where() == HeadRegistry.Where.CARRIED, "lost carried head");
            h.assertTrue(FormActions.linkedToJar(p), "cannot wake up in the rescued jar");
            var body = heads.body(id);
            h.assertFalse(FormActions.jarToLinked(p), "linked despite rejected jar");
            h.assertTrue(state.form() == Form.JAR && heads.head(id).where() == HeadRegistry.Where.PLAYER
                    && body.equals(heads.body(id)) && h.getLevel().getEntity(body.entity()) != null, "failed swap lost a form");
        });
        // A world saved by the previous printer could have only the registry ID on the first tick after login.
        state.setBody(null);
        h.assertTrue(FormActions.jarToLinked(p), "retry did not restore link");
        h.assertTrue(heads.body(id) == null && h.getLevel().getEntity(heads.head(id).entity()) instanceof HeadJarEntity,
                "retry left a duplicate body or missing jar");
        heads.clear(id);
        TestPlayers.done(h, p);
    }
}
