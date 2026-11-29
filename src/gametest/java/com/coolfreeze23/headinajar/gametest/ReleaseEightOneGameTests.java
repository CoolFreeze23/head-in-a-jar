package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Nudge;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/** 0.8.1: the leftovers from 0.8.0, each a rule. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ReleaseEightOneGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        return player;
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** A bare jar sitting on several dropped items is told it has no hands once for each, not over and over. */
    @GameTest(template = "platform", timeoutTicks = 140)
    public static void aJarOnDroppedItemsIsToldOncePerItem(GameTestHelper h) {
        ServerPlayer p = player(h);
        h.assertTrue(FormActions.detach(p, 3), "setup: the head did not come off");
        Vec3 at = p.position();
        ItemEntity a = new ItemEntity(h.getLevel(), at.x, at.y, at.z, new ItemStack(Items.COBBLESTONE));
        ItemEntity b = new ItemEntity(h.getLevel(), at.x, at.y, at.z, new ItemStack(Items.DIRT));
        a.setNeverPickUp();
        b.setNeverPickUp();
        h.getLevel().addFreshEntity(a);
        h.getLevel().addFreshEntity(b);
        // the game asks about every item it touches, every tick: the two in turn, for 120 ticks
        h.onEachTick(() -> {
            NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Pre(p, a));
            NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Pre(p, b));
        });
        h.runAfterDelay(120, () -> {
            long told = Refusals.delivered(p).stream().filter(Nudge.PICKUP::equals).count();
            h.assertTrue(told >= 1 && told <= 2, "a jar on two items was told it has no hands " + told + " times in 6 s");
            done(h, p);
        });
    }

    /** A discontinued head's tooltip does not file it under General Staff: its department went with its creature. */
    @GameTest(template = "platform")
    public static void aDiscontinuedHeadNamesNoDepartment(GameTestHelper h) {
        ItemStack item = PlumbingGameTests.discontinuedHead();
        StaffFile file = Staff.fileFor(h.getLevel(), EntityType.COW, null);
        file.number = 3;
        Staff.write(item, file);
        List<Component> tooltip = new ArrayList<>();
        item.getItem().appendHoverText(item, Item.TooltipContext.of(h.getLevel()), tooltip, TooltipFlag.NORMAL);
        var staffLine = tooltip.stream().map(Component::getContents)
                .filter(c -> c instanceof TranslatableContents t && t.getKey().equals("item.headinajar.jarred_head.staff"))
                .map(c -> (TranslatableContents) c).findFirst().orElse(null);
        h.assertTrue(staffLine != null, "no staff line: " + tooltip);
        Object dept = staffLine.getArgs()[1];
        h.assertTrue(dept instanceof Component c && c.getContents() instanceof TranslatableContents t
                && t.getKey().equals("item.headinajar.jarred_head.discontinued_department"), "the department shown: " + dept);
        // a head of a creature the game has keeps its department
        ItemStack cow = com.coolfreeze23.headinajar.item.JarredHeadItem.of(h.spawn(EntityType.COW, FLOOR.east(3)));
        Staff.write(cow, file);
        List<Component> cowTip = new ArrayList<>();
        cow.getItem().appendHoverText(cow, Item.TooltipContext.of(h.getLevel()), cowTip, TooltipFlag.NORMAL);
        h.assertFalse(cowTip.stream().anyMatch(c -> c.getString().contains("Discontinued")), "a cow's head says discontinued: " + cowTip);
        h.succeed();
    }
}
