package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.BigHeads;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.SawTable;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 0.8.4, big heads at their true size (form/BigHeads.java): the giants are reduced on intake at the saw, on their
 * record and in their file; an oversize head is not (its bell is drawn, nothing is stored); a giant's head cut before
 * 0.8.4 loads as it was and reads as reduced "before records began"; the Tank and the Cradle refuse what intake made
 * final. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class BigHeadGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ItemStack head(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        ItemStack head = JarredHeadItem.of(mob);
        mob.discard();
        return head;
    }

    /** The ghast's head, cut by the saw into an Executive jar, is reduced on intake: 15%, on its record and in its file. */
    @GameTest(template = "platform")
    public static void aGhastIsReducedOnIntakeAtTheSaw(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR);
        SawTableGameTests.arm(p, new ItemStack(ModRegistry.EXECUTIVE_JAR.get()));
        var ghast = SawTableGameTests.weak(h, EntityType.GHAST, FLOOR.east(3).above(2));
        p.interactOn(ghast, InteractionHand.MAIN_HAND);
        ItemStack head = SawTableGameTests.head(p);
        h.assertValueEqual(SawTableGameTests.data(head).getString("Type"), "minecraft:ghast", "the ghast's head");
        h.assertValueEqual(BigHeads.recorded(head), 15, "the intake on record");
        StaffFile file = Staff.of(head);
        h.assertTrue(file != null, "the ghast's head has no file");
        h.assertTrue(file.history.stream().anyMatch(e -> e.k().equals("intake") && e.a().equals("15")), "no intake line in its history: " + file.history);
        // placed and broken again, the record is kept
        h.setBlock(FLOOR.north(3), ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity placed = (JarredHeadBlockEntity) h.getBlockEntity(FLOOR.north(3));
        placed.load(SawTableGameTests.data(head));
        h.assertValueEqual(placed.intake(), 15, "the placed head's intake");
        h.assertValueEqual(BigHeads.recorded(placed.toItem()), 15, "the intake after breaking it");
        // and through a save
        CompoundTag saved = placed.saveWithoutMetadata(h.getLevel().registryAccess());
        h.assertValueEqual(saved.getInt(BigHeads.KEY), 15, "the intake in the block's save");
        SawTableGameTests.done(h, p);
    }

    /** The ravager's head is oversize, not a giant: it is kept whole (its bell is drawn), nothing goes on its record. */
    @GameTest(template = "platform")
    public static void aRavagerKeepsItsSizeAndGetsNoIntake(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR);
        SawTableGameTests.arm(p, new ItemStack(ModRegistry.EXECUTIVE_JAR.get()));
        var ravager = SawTableGameTests.weak(h, EntityType.RAVAGER, FLOOR.east(3));
        p.interactOn(ravager, InteractionHand.MAIN_HAND);
        ItemStack head = SawTableGameTests.head(p);
        h.assertValueEqual(SawTableGameTests.data(head).getString("Type"), "minecraft:ravager", "the ravager's head");
        h.assertValueEqual(BigHeads.recorded(head), -1, "an intake on a ravager");
        h.assertTrue(!SawTableGameTests.data(head).contains(BigHeads.KEY), "the ravager's record has an Intake key");
        h.assertTrue(BigHeads.oversize(EntityType.RAVAGER, null) && !BigHeads.giant(EntityType.RAVAGER), "the ravager is not oversize");
        StaffFile file = Staff.of(head);
        h.assertTrue(file == null || file.history.stream().noneMatch(e -> e.k().equals("intake")), "an intake line in a ravager's file");
        SawTableGameTests.done(h, p);
    }

    /** A ghast's head cut before 0.8.4 (no record) loads as it was: nothing added, nothing lost, reduced by the same rule. */
    @GameTest(template = "platform")
    public static void anOldGhastHeadLoadsAsItWas(GameTestHelper h) {
        ItemStack old = head(h, EntityType.GHAST);
        CompoundTag before = SawTableGameTests.data(old);
        h.assertValueEqual(BigHeads.recorded(old), -1, "an old head with a record");
        h.assertTrue(BigHeads.reduced(old), "an old ghast's head does not read as reduced on intake");
        h.assertValueEqual(BigHeads.percent(EntityType.GHAST), 15, "the rule's size for a ghast");
        h.setBlock(FLOOR, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity placed = (JarredHeadBlockEntity) h.getBlockEntity(FLOOR);
        placed.load(before);
        h.assertValueEqual(placed.intake(), -1, "an old head placed gained a record");
        CompoundTag after = SawTableGameTests.data(placed.toItem());
        h.assertTrue(!after.contains(BigHeads.KEY), "an old head broken again gained a record");
        h.assertValueEqual(after.getString("Type"), before.getString("Type"), "the type");
        h.assertValueEqual(after.getCompound("Entity").getFloat("Health"), before.getCompound("Entity").getFloat("Health"), "the record's health");
        // an old ravager's head likewise: nothing stored, so nothing to change
        ItemStack ravager = head(h, EntityType.RAVAGER);
        h.assertTrue(!BigHeads.reduced(ravager) && BigHeads.recorded(ravager) == -1, "an old ravager's head changed");
        h.succeed();
    }

    /** The Tank: an oversize head would not fit the Reduced Jar's glass; a giant's was already reduced; a zombie's goes ahead. */
    @GameTest(template = "platform")
    public static void theTankRefusesOversizeAndIntakeHeads(GameTestHelper h) {
        h.assertValueEqual(Downsizing.refusal(head(h, EntityType.PIGLIN)), "downsizing.oversize", "a piglin's head");
        h.assertValueEqual(Downsizing.refusal(head(h, EntityType.HORSE)), "downsizing.oversize", "a horse's head");
        h.assertValueEqual(Downsizing.refusal(head(h, EntityType.GUARDIAN)), "downsizing.already", "a guardian's head");
        h.assertValueEqual(Downsizing.refusal(head(h, EntityType.RAVAGER)), "downsizing.heavy", "a ravager's head (an Executive jar's)");
        h.assertTrue(Downsizing.refusal(head(h, EntityType.ZOMBIE)) == null, "a zombie's head was refused");
        h.assertTrue(Downsizing.refusal(head(h, EntityType.VILLAGER)) == null, "a villager's head was refused");
        // a slime by its size: a size-1 slime is standard, a size-2 is oversize
        Slime slime = EntityType.SLIME.create(h.getLevel());
        slime.setSize(1, false);
        h.assertTrue(!BigHeads.oversize(EntityType.SLIME, JarredHeadItem.entityTag(JarredHeadItem.of(slime))), "a size-1 slime is oversize");
        slime.setSize(2, false);
        h.assertTrue(BigHeads.oversize(EntityType.SLIME, JarredHeadItem.entityTag(JarredHeadItem.of(slime))), "a size-2 slime is not oversize");
        slime.setSize(3, false);
        h.assertTrue(BigHeads.oversize(EntityType.SLIME, JarredHeadItem.entityTag(JarredHeadItem.of(slime))), "a size-3 slime is not oversize");
        // a size-4 slime is past the biggest bell (the M): a giant, reduced on intake by its size
        slime.setSize(4, false);
        ItemStack big = JarredHeadItem.of(slime);
        CompoundTag bigTag = JarredHeadItem.entityTag(big);
        h.assertTrue(BigHeads.giant(EntityType.SLIME, bigTag) && !BigHeads.oversize(EntityType.SLIME, bigTag), "a size-4 slime is not a giant");
        h.assertValueEqual(BigHeads.percent(EntityType.SLIME, bigTag), 35, "a size-4 slime's size after intake");
        BigHeads.admit(big, h.getLevel(), null);
        h.assertValueEqual(BigHeads.recorded(big), 35, "the intake on a size-4 slime's record");
        h.assertValueEqual(Downsizing.refusal(head(h, EntityType.STRIDER)), "downsizing.already", "a strider's head");
        slime.discard();
        h.succeed();
    }

    /** The Cradle will not rehydrate a giant's head: reduction on intake is final. */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void theCradleRefusesAnIntakeHead(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.south(2));
        h.setBlock(FLOOR, ModRegistry.CRADLE.get());
        LifeSupportCradleBlockEntity c = (LifeSupportCradleBlockEntity) h.getBlockEntity(FLOOR);
        c.energy().set(50_000);
        c.saline().fill(new FluidStack(ModFluids.SALINE.source.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        ItemStack guardian = head(h, EntityType.GUARDIAN);
        p.setItemInHand(InteractionHand.MAIN_HAND, guardian);
        BlockPos pos = c.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), guardian, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        h.assertValueEqual(Refusals.lastDelivered(p), "therapy.intake", "the Cradle's line");
        h.assertTrue(!c.inTherapy(), "the Cradle took a giant's head");
        SawTableGameTests.done(h, p);
    }

    /**
     * The tags: exactly the giants are reduced on intake (the six too big for any bell, and the strider and the camel, too
     * big for the biggest, the M; the happy ghast and the camel husk where they are supplied); none is also oversize.
     */
    @GameTest(template = "platform")
    public static void theGiantsAreExactlyTheListed(GameTestHelper h) {
        Set<String> giants = BuiltInRegistries.ENTITY_TYPE.stream().filter(t -> t.is(SawTable.INTAKE))
                .map(t -> BuiltInRegistries.ENTITY_TYPE.getKey(t).toString()).collect(Collectors.toSet());
        Set<String> want = new java.util.HashSet<>(Set.of("minecraft:ghast", "minecraft:elder_guardian", "minecraft:giant", "minecraft:guardian", "minecraft:warden",
                "minecraft:strider", "minecraft:camel"));
        for (String supplied : new String[]{"happy_ghast", "camel_husk"}) {
            if (BuiltInRegistries.ENTITY_TYPE.containsKey(net.minecraft.resources.ResourceLocation.withDefaultNamespace(supplied))) want.add("minecraft:" + supplied);
        }
        h.assertValueEqual(BigHeads.percent(EntityType.STRIDER), 39, "the strider's size after intake");
        h.assertValueEqual(BigHeads.percent(EntityType.CAMEL), 49, "the camel's size after intake");
        h.assertValueEqual(giants, want, "the giants");
        for (var t : BuiltInRegistries.ENTITY_TYPE) {
            h.assertTrue(!(t.is(SawTable.INTAKE) && t.is(SawTable.OVERSIZE)), BuiltInRegistries.ENTITY_TYPE.getKey(t) + " is both a giant and oversize");
        }
        for (EntityType<?> t : new EntityType<?>[]{EntityType.ZOMBIE, EntityType.COW, EntityType.VILLAGER, EntityType.CAT, EntityType.SKELETON, EntityType.CREEPER}) {
            h.assertTrue(!BigHeads.oversize(t, null) && !BigHeads.giant(t), t.getDescriptionId() + " is not standard");
        }
        h.assertTrue(h.getLevel().registryAccess().registryOrThrow(Registries.ENTITY_TYPE).getTag(SawTable.OVERSIZE).isPresent(), "no oversize tag");
        h.succeed();
    }
}
