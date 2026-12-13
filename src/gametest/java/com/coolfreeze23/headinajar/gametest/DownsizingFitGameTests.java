package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.host.HostControl;
import com.coolfreeze23.headinajar.host.HostDefinition;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 0.8.4, Downsizing: the small fittings. A downsized head on a small body rides in its own small fitting, round the
 * Reduced Jar's foot, at the host file's {@code neck_reduced}; a full-size head keeps the full-size fitting and its
 * {@code neck}; and nothing anywhere draws a jar smaller than its head (no fit has a seat {@code scale} below 1, and no
 * reduced fit has one at all: the jar is small because the head is). The fits are client resources, read here from
 * the mod's own files as the Shell Mount's test reads them. The supplier's three small bodies are in
 * {@link SuppliedDownsizingFitGameTests}. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class DownsizingFitGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    /** The vanilla small bodies and where a downsized head's jar sits on each (blocks: x right, y up, z forward). */
    static final Map<EntityType<? extends Mob>, Vec3> SMALL = new LinkedHashMap<>();

    static {
        SMALL.put(EntityType.CAT, new Vec3(0, 0.65, 0.15));
        SMALL.put(EntityType.OCELOT, new Vec3(0, 0.8125, 0.1875));
        SMALL.put(EntityType.FOX, new Vec3(0, 0.8438, -0.0938));
        SMALL.put(EntityType.WOLF, new Vec3(0, 1.0625, 0.1875));
        SMALL.put(EntityType.CHICKEN, new Vec3(0, 0.875, 0.0312));
        SMALL.put(EntityType.CAVE_SPIDER, new Vec3(0, 0.6562, 0.1312));
        SMALL.put(EntityType.BAT, new Vec3(0, 0.6875, 0.375));
        SMALL.put(EntityType.FROG, new Vec3(0, 0.375, -0.0312));
        SMALL.put(EntityType.TURTLE, new Vec3(0, 0.6875, -0.1875));
    }

    static String path(EntityType<?> type) {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
    }

    /** A client resource of the mod's (a host fit), or null. */
    static JsonObject fit(GameTestHelper h, String name) {
        try (var in = DownsizingFitGameTests.class.getResourceAsStream("/assets/headinajar/host_fit/" + name + ".json")) {
            return in == null ? null : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            h.fail("reading the host fit " + name + ": " + e);
            return null;
        }
    }

    /**
     * A small body's reduced fit: there, for that creature, marked reduced, with no seat scale (the jar is small because
     * the head is), held by its own cup (no bayonet ring) and that cup drawn in the seat's frame, at the jar's own size.
     */
    static void assertSmallFit(GameTestHelper h, String name, String entity) {
        JsonObject o = fit(h, name);
        h.assertTrue(o != null, "no small fitting " + name);
        h.assertValueEqual(o.get("entity").getAsString(), entity, name + "'s creature");
        h.assertValueEqual(o.has("size") ? o.get("size").getAsString() : "-", "reduced", name + "'s size");
        h.assertFalse(o.getAsJsonObject("seat").has("scale"), name + " carries a seat scale");
        h.assertValueEqual(o.get("collar").getAsString(), "none", name + "'s collar (its own cup holds the jar)");
        boolean cup = false;
        for (var p : o.getAsJsonArray("pieces")) cup |= p.getAsJsonObject().has("seat") && p.getAsJsonObject().get("seat").getAsBoolean();
        h.assertTrue(cup, name + " has no cup drawn at the seat");
    }

    /** Every vanilla small body's host file says where a downsized head sits, and has its small fitting. */
    @GameTest(template = "platform")
    public static void everySmallBodyHasASmallFitting(GameTestHelper h) {
        SMALL.forEach((type, want) -> {
            Mob mob = h.spawn(type, FLOOR);
            mob.setNoAi(true);
            HostDefinition def = Hosts.definition(mob);
            h.assertTrue(def != null && def.neckReducedOffset() != null, "no neck_reduced for a " + path(type));
            h.assertTrue(def.neckReducedOffset().distanceTo(want) < 1e-6, "the " + path(type) + "'s neck_reduced: " + def.neckReducedOffset());
            h.assertTrue(def.neckOffset() != null && def.neckOffset().distanceTo(def.neckReducedOffset()) > 1e-3,
                    "the " + path(type) + "'s small seat is its full-size one");
            assertSmallFit(h, path(type) + ".reduced", "minecraft:" + path(type));
            mob.discard();
        });
        // a big body has none: a downsized head there takes the Reducer Bushing in the full-size socket
        Mob horse = h.spawn(EntityType.HORSE, FLOOR);
        h.assertTrue(Hosts.definition(horse).neckReducedOffset() == null, "a horse has a neck_reduced");
        h.assertTrue(fit(h, "horse.reduced") == null, "a horse has a small fitting");
        h.succeed();
    }

    /**
     * The head in its jar is always 1:1: no host fit in the mod draws a jar smaller (no seat scale below 1), and no
     * downsized head's fit carries a scale at all.
     */
    @GameTest(template = "platform")
    public static void noFitShrinksAJar(GameTestHelper h) {
        Path root = ModList.get().getModFileById(HeadInAJar.MOD_ID).getFile().findResource("assets", HeadInAJar.MOD_ID, "host_fit");
        List<String> names = new ArrayList<>();
        try (Stream<Path> files = Files.list(root)) {
            files.filter(f -> f.getFileName().toString().endsWith(".json")).forEach(f -> {
                String name = f.getFileName().toString();
                names.add(name);
                try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
                    JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                    JsonObject seat = o.getAsJsonObject("seat");
                    if (seat != null && seat.has("scale")) h.assertTrue(seat.get("scale").getAsFloat() >= 1, name + " draws its jar at " + seat.get("scale"));
                    if (o.has("size")) h.assertFalse(seat != null && seat.has("scale"), name + ": a reduced fit with a seat scale");
                } catch (IOException e) {
                    h.fail("reading " + name + ": " + e);
                }
            });
        } catch (IOException e) {
            h.fail("listing the host fits: " + e);
        }
        long reduced = names.stream().filter(n -> n.contains(".reduced")).count();
        // Nine small bodies, twelve close-fitting collars, the copper golem and both nautiluses with shell and mouth.
        for (String species : List.of("enderman", "creeper", "zombie", "husk", "drowned", "skeleton", "stray",
                "parched", "piglin", "creaking", "villager", "witch")) {
            JsonObject full = fit(h, species);
            JsonObject small = fit(h, species + ".reduced");
            assertSmallFit(h, species + ".reduced", "minecraft:" + species);
            h.assertTrue(small.get("seat").equals(full.get("seat")), species + " changed shoulder position");
            h.assertTrue(!small.get("pieces").equals(full.get("pieces")), species + " still wears full-size clips");
        }
        h.assertTrue(reduced == 26, "small fittings in the mod: " + reduced + " (" + names + ")");
        h.assertTrue(names.size() > 50, "host fits read: " + names.size());
        h.succeed();
    }

    private static Mob host(GameTestHelper h, ServerPlayer p, EntityType<? extends Mob> type, BlockPos at) {
        Mob mob = h.spawn(type, at);
        mob.setNoAi(true);
        mob.setHealth(1);
        SurgicalSawItem.saw(p, new ItemStack(ModRegistry.SURGICAL_SAW.get()), mob, InteractionHand.MAIN_HAND);
        h.assertTrue(Hosts.isHost(mob), "setup: the " + path(type) + " is no host");
        return mob;
    }

    private static Vec3 ride(Mob host) {
        Vec3 r = HostControl.ridingPosition(host).subtract(host.position());
        return r.yRot(host.yBodyRot * ((float) Math.PI / 180f));
    }

    /**
     * Where the server seats a rider follows the head's size: a downsized head on a cat at its neck_reduced (so the eye,
     * the hitbox and the cut's effects follow the small fitting), a full-size head at its neck, and a downsized head on
     * a horse (no small fitting: the Reducer Bushing) at the horse's own neck.
     */
    @GameTest(template = "platform")
    public static void aDownsizedRiderSitsInTheSmallFitting(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.south(3));
        Mob cat = host(h, p, EntityType.CAT, FLOOR);
        Mob horse = host(h, p, EntityType.HORSE, FLOOR.east(4));
        HostDefinition catFile = Hosts.definition(cat);
        // a full-size head on the cat
        h.assertTrue(FormActions.detach(p, 3), "setup: could not take the head off");
        h.assertTrue(FormActions.mountHost(p, cat), "setup: could not ride the cat");
        h.assertFalse(Downsizing.headReduced(cat), "a full-size head reads as downsized");
        h.assertTrue(Hosts.neck(cat).distanceTo(catFile.neckOffset()) < 1e-6, "a full-size head on a cat: " + Hosts.neck(cat));
        h.assertTrue(ride(cat).distanceTo(catFile.neckOffset()) < 1e-4, "a full-size rider on a cat sits at " + ride(cat));
        FormActions.leaveHost(p);
        // the same head downsized
        Downsizing.downsize(p);
        h.assertTrue(FormActions.mountHost(p, cat), "setup: could not ride the cat downsized");
        h.assertTrue(Downsizing.headReduced(cat), "the downsized head on the cat");
        h.assertTrue(Hosts.neck(cat).distanceTo(SMALL.get(EntityType.CAT)) < 1e-6, "a downsized head on a cat: " + Hosts.neck(cat));
        h.assertTrue(ride(cat).distanceTo(SMALL.get(EntityType.CAT)) < 1e-4, "a downsized rider on a cat sits at " + ride(cat));
        h.assertTrue(Hosts.neck(cat, false).distanceTo(catFile.neckOffset()) < 1e-6, "the cat's full-size neck");
        FormActions.leaveHost(p);
        // on a horse: no small fitting, so the horse's own neck
        h.assertTrue(FormActions.mountHost(p, horse), "setup: could not ride the horse");
        Vec3 neck = Hosts.definition(horse).neckOffset();
        h.assertTrue(Hosts.neck(horse).distanceTo(neck) < 1e-6, "a downsized head on a horse: " + Hosts.neck(horse));
        h.assertTrue(Hosts.neck(horse, true).distanceTo(Hosts.neck(horse, false)) < 1e-6, "the horse's neck by the head's size");
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }
}
