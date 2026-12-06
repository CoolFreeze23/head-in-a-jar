package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.host.HostDefinition;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.supplier.Supplier;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Map;

/**
 * 0.8.4, Downsizing: the supplier's small bodies' small fittings (the copper golem, the nautilus and the zombie
 * nautilus), as {@link DownsizingFitGameTests} has the vanilla ones. Registered only when every new arrival is (as
 * {@link SuppliedSpeciesGameTests} is). {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedDownsizingFitGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedDownsizingFitGameTests.class);
    }

    /** Each one's host file says where a downsized head sits, and it has its small fitting. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theSuppliedSmallBodiesHaveSmallFittings(GameTestHelper h) {
        Map<String, Vec3> small = Map.of("copper_golem", new Vec3(0, 0.9375, 0), "nautilus", new Vec3(0, 1.25, 0),
                "zombie_nautilus", new Vec3(0, 1.25, 0));
        small.forEach((path, want) -> {
            Mob mob = SuppliedSpeciesGameTests.spawn(h, path, FLOOR);
            HostDefinition def = Hosts.definition(mob);
            h.assertTrue(def != null && def.neckReducedOffset() != null, "no neck_reduced for a " + path);
            h.assertTrue(def.neckReducedOffset().distanceTo(want) < 1e-6, "the " + path + "'s neck_reduced: " + def.neckReducedOffset());
            h.assertTrue(Hosts.neck(mob, true).distanceTo(want) < 1e-6, "a downsized head on a " + path + ": " + Hosts.neck(mob, true));
            h.assertTrue(Hosts.neck(mob, false).distanceTo(def.neckOffset()) < 1e-6, "a full-size head on a " + path);
            DownsizingFitGameTests.assertSmallFit(h, path + ".reduced", "minecraft:" + path);
            mob.discard();
        });
        h.succeed();
    }

    /**
     * The nautilus's fitting is still the player's choice for a downsized head: the Shell (default) is a cut-down Crown
     * Cradle on the crown, 20 px over the feet (the host file's neck_reduced); the Mouth (the alternative) seats the
     * Reduced Jar in the shell's mouth where the head was, facing out of it. Its base centre, in the model (y down, the
     * feet at 24): the head part (`body`) is at y 29 - 8.5 = 20.5, z -6 + 12.3 = 6.3; the aperture is the shell's lower
     * box's back face, z -6 + 5 + 13 = 12, from y 16 to 24. So the jar stands on the opening's floor, 2 px over the feet,
     * its back (4.5 px behind its centre) against the opening.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aDownsizedHeadRidesInTheNautilusMouth(GameTestHelper h) {
        for (String path : new String[]{"nautilus", "zombie_nautilus"}) {
            JsonObject shell = DownsizingFitGameTests.fit(h, path + ".reduced");
            h.assertValueEqual(shell.get("variant").getAsString(), "shell", "the " + path + "'s small default");
            h.assertFalse(shell.has("alternative"), "the " + path + "'s small Shell Mount is an alternative");
            JsonObject seat = shell.getAsJsonObject("seat");
            h.assertValueEqual(seat.getAsJsonObject("bone").get("path").getAsString(), "shell", "a " + path + "'s small cradle is on its shell");
            float y = seat.getAsJsonArray("at").get(1).getAsFloat();
            h.assertTrue(Math.abs((24 - (29 - 13 + y)) / 16.0 - 1.25) < 1e-6, "the " + path + "'s small Shell Mount and neck_reduced agree");

            DownsizingFitGameTests.assertSmallFit(h, path + ".reduced.mouth", "minecraft:" + path);
            JsonObject mouth = DownsizingFitGameTests.fit(h, path + ".reduced.mouth");
            h.assertValueEqual(mouth.get("variant").getAsString(), "mouth", "the " + path + "'s small alternative");
            h.assertTrue(mouth.get("alternative").getAsBoolean(), "the " + path + "'s small Mouth Mount is the alternative");
            JsonObject ms = mouth.getAsJsonObject("seat");
            h.assertValueEqual(ms.getAsJsonObject("bone").get("path").getAsString(), "body", "the small Mouth Mount rides the old head");
            JsonArray at = ms.getAsJsonArray("at"), rot = ms.getAsJsonArray("rot");
            float baseY = 20.5f + at.get(1).getAsFloat(), baseZ = 6.3f + at.get(2).getAsFloat();
            h.assertTrue(baseY > 16 && baseY <= 24, "the jar's foot is in the opening's height: model y " + baseY);
            h.assertTrue(baseZ - 4.5f >= 12 && baseZ - 4.5f <= 13, "the jar's back is at the opening (z 12): " + (baseZ - 4.5f));
            h.assertTrue(Math.abs(Math.abs(rot.get(1).getAsFloat()) - 180) < 1e-3, "the jar faces out of the mouth");
        }
        h.succeed();
    }
}
