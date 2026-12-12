package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Graduates;
import com.coolfreeze23.headinajar.airship.Rideshare;
import com.coolfreeze23.headinajar.airship.Therapy;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.entity.RedundancyPackageEntity;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DeliveryAndRigGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 7);

    private static ItemStack head(GameTestHelper h) {
        var cow = EntityType.COW.create(h.getLevel());
        var head = JarredHeadItem.of(cow);
        cow.discard();
        return head;
    }

    @GameTest(template = "platform")
    public static void paidTherapySurvivesVetoAndReload(GameTestHelper h) {
        var level = h.getLevel();
        h.setBlock(AT, ModRegistry.CRADLE.get());
        var cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(AT);
        cradle.admitHead(Downsizing.downsize(head(h), level), UUID.randomUUID(), "Nurse");
        cradle.therapy(Therapy.STAGES, Therapy.STAGE_TICKS - 10, true);
        cradle.energy().set(Therapy.FE_PER_SECOND);
        var box = new AABB(cradle.getBlockPos()).inflate(2);
        Consumer<EntityJoinLevelEvent> veto = event -> {
            if (event.getEntity() instanceof ItemEntity item && box.contains(item.position())) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            Therapy.tick(level, cradle);
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }
        h.assertTrue(cradle.inTherapy() && !cradle.patient().isEmpty(), "veto consumed the patient");
        h.assertTrue(cradle.stageTicks() >= Therapy.STAGE_TICKS && cradle.energy().getEnergyStored() == 0, "last payment missing");
        var saved = cradle.saveWithoutMetadata(level.registryAccess());
        cradle.loadWithComponents(saved, level.registryAccess());
        Therapy.tick(level, cradle);
        Therapy.tick(level, cradle);
        var drops = level.getEntitiesOfClass(ItemEntity.class, box, i -> i.getItem().is(ModRegistry.JARRED_HEAD.get()));
        h.assertTrue(!cradle.inTherapy() && drops.size() == 1, "retry should produce exactly one head without further power");
        h.assertFalse(Downsizing.reduced(drops.getFirst().getItem()), "output still reduced");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void trickleChargeWaitsBeforeTakingSaline(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.CRADLE.get());
        var cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(AT);
        cradle.admitHead(Downsizing.downsize(head(h), h.getLevel()), UUID.randomUUID(), "Nurse");
        cradle.saline().fill(new FluidStack(ModFluids.SALINE.source.get(), Therapy.STAGE_SALINE), IFluidHandler.FluidAction.EXECUTE);
        cradle.energy().set(Therapy.FE_PER_SECOND - 1);
        Therapy.tick(h.getLevel(), cradle);
        h.assertValueEqual(cradle.saline().getFluidAmount(), Therapy.STAGE_SALINE, "stalled stage took saline");
        cradle.energy().set(Therapy.FE_PER_SECOND);
        Therapy.tick(h.getLevel(), cradle);
        h.assertTrue(cradle.stageTicks() == 20 && cradle.saline().getFluidAmount() == 0, "failed to resume");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void vetoedPackageReturnsItsOneHead(GameTestHelper h) {
        var level = h.getLevel();
        var at = Vec3.atCenterOf(h.absolutePos(AT));
        var head = head(h);
        Consumer<EntityJoinLevelEvent> veto = event -> {
            if (event.getEntity() instanceof RedundancyPackageEntity pkg && pkg.distanceToSqr(at) < 1) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            var launched = RedundancyPackageEntity.launch(level, at, Vec3.ZERO, 0, head, UUID.randomUUID());
            h.assertTrue(launched == null, "rejected package reported success");
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(1),
                i -> ItemStack.isSameItemSameComponents(i.getItem(), head));
        h.assertValueEqual(drops.size(), 1, "expected a single intact fallback");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void landingVetoLeavesTheHeadInThePackage(GameTestHelper h) {
        var level = h.getLevel();
        h.setBlock(AT, net.minecraft.world.level.block.Blocks.WATER);
        Vec3 at = Vec3.atCenterOf(h.absolutePos(AT));
        var head = head(h);
        var pkg = RedundancyPackageEntity.launch(level, at, Vec3.ZERO, 0, head, UUID.randomUUID());
        boolean[] attempted = {false};
        Consumer<EntityJoinLevelEvent> veto = event -> {
            if (event.getEntity() instanceof ItemEntity item && item.distanceToSqr(at) < 1) {
                attempted[0] = true;
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            pkg.tick();
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }
        h.assertTrue(attempted[0] && !pkg.isRemoved() && ItemStack.isSameItemSameComponents(head, pkg.head()),
                "a vetoed water landing erased the head");
        var saved = pkg.saveWithoutId(new CompoundTag());
        h.assertTrue(saved.contains("Head"), "undelivered head not saved");
        pkg.discard();
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void rideVetoPreservesFlight(GameTestHelper h) {
        var rider = TestPlayers.at(h, "Aviator", AT);
        var ride = h.spawn(EntityType.HORSE, AT.east());
        rider.getAbilities().flying = true;
        Consumer<EntityMountEvent> veto = event -> {
            if (event.isMounting() && event.getEntityMounting() == rider) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            h.assertFalse(Rideshare.board(rider, ride), "veto ignored");
            h.assertTrue(rider.getAbilities().flying, "refusal removed flight");
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
            h.getLevel().getServer().getPlayerList().remove(rider);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void immediateHireKeepsTheShadowedJob(GameTestHelper h) {
        // A tagged ageable stand-in exercises the same graduate record without an optional species.
        var boss = TestPlayers.at(h, "Tutor", AT);
        var pupil = h.spawn(EntityType.COW, AT.east());
        pupil.setBaby(true);
        var level = h.getLevel();
        Graduates.born(level, pupil, null, boss.getUUID(), "Tutor", "cradle");
        CompoundTag record = pupil.getPersistentData().getCompound(Graduates.TAG);
        String mentor = UUID.randomUUID().toString();
        CompoundTag with = new CompoundTag(), jobs = new CompoundTag();
        with.putInt(mentor, Graduates.NEEDED / Graduates.CHECK);
        jobs.putString(mentor, WorkTable.FARMING);
        record.put("with", with);
        record.put("jobs", jobs);
        pupil.setAge(0);
        Workforce.hire(boss, pupil);
        h.assertValueEqual(Staff.of(pupil).career.shadowed, WorkTable.FARMING, "immediate hire erased the job");
        h.assertFalse(Graduates.inNursery(level, pupil.getUUID()), "adult still in nursery");
        var other = h.spawn(EntityType.COW, AT.west());
        other.setBaby(true);
        Graduates.born(level, other, null, boss.getUUID(), "Tutor", "cradle");
        other.discard();
        h.assertFalse(Graduates.inNursery(level, other.getUUID()), "discarded graduate still in nursery");
        level.getServer().getPlayerList().remove(boss);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void siteBucketsFollowOwnershipAcrossChunkBoundaries(GameTestHelper h) {
        SiteIndex sites = new SiteIndex();
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        BlockPos site = new BlockPos(-1, 60, 0), across = site.east();
        sites.add(site, first, "First");
        h.assertValueEqual(sites.around(across, first).size(), 1, "missed neighbour chunk");
        sites.add(site, second, "Second");
        h.assertTrue(sites.around(across, first).isEmpty(), "old owner remained indexed");
        h.assertValueEqual(sites.around(across, second).size(), 1, "new owner missing");
        sites.remove(site);
        h.assertTrue(sites.around(across, second).isEmpty(), "removed site remained indexed");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void shouldersAndForearmsHaveIndependentTargets(GameTestHelper h) {
        var frame = ModRegistry.mechaType(MechaFrame.COLOSSUS).create(h.getLevel());
        for (int i = 0; i < 4; i++) frame.setBeamHeld(i, 200 + i);
        for (int i = 0; i < 4; i++) h.assertValueEqual(frame.beamHeld(i), 200 + i, "socket " + i);
        frame.setBeamHeld(2, -1);
        h.assertTrue(frame.beamHeld(2) == -1 && frame.beamHeld(1) == 201 && frame.beamHeld(3) == 203, "release leaked across arms");
        frame.discard();
        h.succeed();
    }
}
