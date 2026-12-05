package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.client.jars.TearLabel;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.3, the jars and the Cradle: the rules under the looks (the looks themselves are proven on boards and films).
 * They run without the supplier: the Cradle reads the therapy's key whoever writes it, and a tear's tag is a question
 * about the item alone. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class JarsLookGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 7);

    private static CompoundTag stage(int n) {
        CompoundTag tag = new CompoundTag();
        if (n > 0) tag.putInt("GhastStage", n);
        return tag;
    }

    /**
     * Stage by Stage: the Cradle's sync tag says what is in the chair. A tag without {@code GhastStage} (a 0.8.2
     * server's, or no therapy) is an empty chair; a stage puts a dried ghast in it, floating 0-3 px by stage, eased over a
     * second between stages; the hatch empties the chair before the key is gone. Without the supplier there is no dried
     * ghast to draw and the chair is never in therapy.
     */
    @GameTest(template = "platform")
    public static void theCradleReadsTheTherapysStage(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.CRADLE.get());
        if (!(h.getBlockEntity(AT) instanceof LifeSupportCradleBlockEntity c)) {
            h.fail("no Cradle");
            return;
        }
        long now = h.getLevel().getGameTime();
        c.readSync(stage(0));
        h.assertTrue(c.ghastStage() == 0 && !c.drawTherapy(), "an old tag put a dried ghast in the chair");
        c.readSync(stage(2));
        // in therapy only where there is a dried ghast to draw (the supplier's); without it the chair stays as it was
        boolean supplied = Airship.driedGhast().isPresent();
        h.assertTrue(c.ghastStage() == 2 && c.drawTherapy() == supplied, "stage 2: in therapy " + c.drawTherapy() + ", supplied " + supplied);
        h.assertTrue(c.lift(now) == LifeSupportCradleBlockEntity.STAGE_LIFT[1], "first sight is not at its stage's lift: " + c.lift(now));
        c.readSync(stage(4));
        h.assertTrue(c.lift(now) == LifeSupportCradleBlockEntity.STAGE_LIFT[1], "the lift jumped at the change: " + c.lift(now));
        float mid = c.lift(now + 10);
        h.assertTrue(mid > LifeSupportCradleBlockEntity.STAGE_LIFT[1] && mid < LifeSupportCradleBlockEntity.STAGE_LIFT[3], "no easing halfway: " + mid);
        h.assertTrue(c.lift(now + 20) == LifeSupportCradleBlockEntity.STAGE_LIFT[3], "not at stage 4's lift after a second: " + c.lift(now + 20));
        c.hatchSeen();
        h.assertTrue(!c.drawTherapy() && c.ghastStage() == 4, "the hatch left the dried ghast in the chair");
        c.readSync(stage(0));
        h.assertTrue(c.ghastStage() == 0 && !c.drawTherapy(), "the chair is not empty after the key went");
        h.succeed();
    }

    /** Labelled Tears: a tear from the Nether (no donor) and anything that is not a tear wear no tag. */
    @GameTest(template = "platform")
    public static void onlyATearWithADonorWearsATag(GameTestHelper h) {
        h.assertTrue(!TearLabel.labelled(new ItemStack(Items.GHAST_TEAR)), "a plain Ghast Tear wears a tag");
        h.assertTrue(!TearLabel.labelled(new ItemStack(Items.DIAMOND)), "a diamond wears a tear's tag");
        h.assertTrue(!TearLabel.labelled(ItemStack.EMPTY), "nothing wears a tag");
        h.succeed();
    }
}
