package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.LookFrames;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3f;

import java.util.List;

/**
 * 0.8.4, the statues' and the furniture's looks: the numbers under them (the looks themselves are proven on boards and
 * films). They run without the supplier: where a look goes is plain arithmetic on the statue's pose and the shelf's
 * slots, and a Records Clerk's stage is read from its record whoever wrote it.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CopperLooksGameTests {
    private static final float EPS = 0.01f;

    private static boolean near(Vector3f v, float x, float y, float z) {
        return Math.abs(v.x - x) < EPS && Math.abs(v.y - y) < EPS && Math.abs(v.z - z) < EPS;
    }

    /**
     * The Badge Stays On and Week Dressing: a look authored on the standing golem stays where it was put on a standing
     * or star statue; on a sitting one the body is 4 px lower and its front 1.2 px further out (the deeper sitting
     * body), the head 4 px lower; on a running one the head is 1.8 px forward of the lean and the body only turned a
     * few degrees, never stretched.
     */
    @GameTest(template = "platform")
    public static void aLookFollowsTheStatuesPose(GameTestHelper h) {
        for (int pose : new int[]{Copper.STANDING, Copper.STAR}) {
            for (int part : new int[]{LookFrames.BODY, LookFrames.HEAD}) {
                Vector3f v = LookFrames.place(pose, part, 1, 8, -3);
                h.assertTrue(near(v, 1, 8, -3), "pose " + pose + " part " + part + " moved a look: " + v);
            }
        }
        Vector3f card = LookFrames.place(Copper.SITTING, LookFrames.BODY, -1, 7, -4);
        h.assertTrue(near(card, -1, 3, -5.2f), "the sitting card is off the sitting body's front: " + card);
        Vector3f eye = LookFrames.place(Copper.SITTING, LookFrames.HEAD, 2, 13, -5);
        h.assertTrue(near(eye, 2, 9, -5.2f), "the sitting lids are off the sitting head: " + eye);
        Vector3f head = LookFrames.place(Copper.RUNNING, LookFrames.HEAD, 0, 13, -5);
        h.assertTrue(near(head, 0.364f, 12.7f, -6.8f), "the running head's lids are off its face: " + head);
        // the running body is turned, not stretched: two points keep their distance
        Vector3f a = LookFrames.place(Copper.RUNNING, LookFrames.BODY, -4, 5, -3), b = LookFrames.place(Copper.RUNNING, LookFrames.BODY, 4, 11, 3);
        float d = a.distance(b), d0 = new Vector3f(-4, 5, -3).distance(4, 11, 3);
        h.assertTrue(Math.abs(d - d0) < EPS, "the running frame stretches: " + d + " against " + d0);
        Vector3f mid = LookFrames.place(Copper.RUNNING, LookFrames.BODY, 0, 8, 0);
        h.assertTrue(mid.distance(0, 8, 0) < 2, "the running body's middle is far from the standing one's: " + mid);
        h.succeed();
    }

    /** Week Dressing: the Celebration's bunting is tied to the star statue's raised right hand, up by the head. */
    @GameTest(template = "platform")
    public static void theBuntingIsTiedToTheRaisedHand(GameTestHelper h) {
        Vector3f hand = LookFrames.starHand();
        h.assertTrue(near(hand, 7.698f, 11.71f, 0), "the star statue's hand is not where its raised arm ends: " + hand);
        h.succeed();
    }

    /**
     * A look turns with its block as the statue does (north as authored, a quarter turn for east and west, a half for
     * south), and a shelf's three slots are 5 px apart, slot 0 on the shelf's own left.
     */
    @GameTest(template = "platform")
    public static void looksTurnWithTheBlockAndKeepToTheSlots(GameTestHelper h) {
        h.assertTrue(LookFrames.yaw(Direction.NORTH) == 0 && LookFrames.yaw(Direction.EAST) == -90 && LookFrames.yaw(Direction.SOUTH) == 180
                && LookFrames.yaw(Direction.WEST) == 90, "the statue's turn by facing is not the block's");
        h.assertTrue(LookFrames.slotX(0) == 5 && LookFrames.slotX(1) == 0 && LookFrames.slotX(2) == -5,
                "the shelf's slots: " + LookFrames.slotX(0) + ", " + LookFrames.slotX(1) + ", " + LookFrames.slotX(2));
        h.succeed();
    }

    /**
     * The Records Clerk drawn greener by stage: its stage is read from the golem's own {@code weather_state} (its name),
     * else an int {@code CopperStage}, kept to 0-3; a record that says nothing (or something unknown) is unaffected.
     * Its texture is found beside the unaffected one under either naming.
     */
    @GameTest(template = "platform")
    public static void theClerksStageIsReadFromItsRecord(GameTestHelper h) {
        for (int s = 0; s < 4; s++) {
            CompoundTag t = new CompoundTag();
            t.putString("weather_state", LookFrames.STAGES.get(s));
            h.assertTrue(LookFrames.stage(t) == s, "weather_state " + LookFrames.STAGES.get(s) + " read as " + LookFrames.stage(t));
        }
        CompoundTag i = new CompoundTag();
        i.putInt("CopperStage", 7);
        h.assertTrue(LookFrames.stage(i) == 3, "CopperStage 7 not kept to 3: " + LookFrames.stage(i));
        CompoundTag odd = new CompoundTag();
        odd.putString("weather_state", "verdigris");
        h.assertTrue(LookFrames.stage(odd) == 0 && LookFrames.stage(new CompoundTag()) == 0 && LookFrames.stage(null) == 0,
                "an unknown or empty record is not unaffected");
        ResourceLocation unaffected = ResourceLocation.withDefaultNamespace("textures/entity/copper_golem/copper_golem.png");
        List<ResourceLocation> two = LookFrames.stageTextures(unaffected, 2);
        h.assertTrue(two.contains(ResourceLocation.withDefaultNamespace("textures/entity/copper_golem/copper_golem_weathered.png"))
                && two.contains(ResourceLocation.withDefaultNamespace("textures/entity/copper_golem/weathered_copper_golem.png")),
                "the weathered sheet's places: " + two);
        h.assertTrue(LookFrames.stageTextures(unaffected, 0).equals(List.of(unaffected)), "stage 0 is not the unaffected sheet");
        h.succeed();
    }
}
