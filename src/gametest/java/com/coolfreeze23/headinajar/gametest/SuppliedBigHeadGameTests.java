package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.BigHeads;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.staff.SawTable;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4, big heads: the supplier's new arrivals, as {@link BigHeadGameTests} has the vanilla ones. The happy ghast is a
 * giant (reduced on intake to 12%); the copper golem and the nautilus are oversize, kept whole in their bells. Registered
 * only when every new arrival is (as {@link SuppliedSpeciesGameTests} is). {@code platform}: 15 x 6 x 15.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedBigHeadGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedBigHeadGameTests.class);
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theHappyGhastIsReducedOnIntakeAndTheSmallArrivalsAreNot(GameTestHelper h) {
        EntityType<?> happy = SuppliedSpeciesGameTests.type("happy_ghast");
        h.assertTrue(happy.is(SawTable.INTAKE) && BigHeads.giant(happy), "the happy ghast is not reduced on intake");
        h.assertValueEqual(BigHeads.percent(happy), 12, "the happy ghast's size after intake");
        Mob ghast = SuppliedSpeciesGameTests.spawn(h, "happy_ghast", FLOOR.above(2));
        ItemStack head = JarredHeadItem.of(ghast);
        ghast.discard();
        BigHeads.admit(head, h.getLevel(), null);
        h.assertValueEqual(BigHeads.recorded(head), 12, "the intake on the happy ghast's record");
        // the camel husk is as big as the camel: past the biggest bell (the M), so reduced on intake too
        EntityType<?> husk = SuppliedSpeciesGameTests.type("camel_husk");
        h.assertTrue(BigHeads.giant(husk) && !BigHeads.oversize(husk, null), "the camel husk is not reduced on intake");
        h.assertValueEqual(BigHeads.percent(husk), 49, "the camel husk's size after intake");
        for (String path : new String[]{"copper_golem", "nautilus", "zombie_nautilus", "creaking"}) {
            EntityType<?> t = SuppliedSpeciesGameTests.type(path);
            h.assertTrue(!BigHeads.giant(t), "a " + path + " is reduced on intake");
            h.assertTrue(BigHeads.oversize(t, null), "a " + path + " is not oversize");
        }
        Mob golem = SuppliedSpeciesGameTests.spawn(h, "copper_golem", FLOOR);
        ItemStack golemHead = JarredHeadItem.of(golem);
        golem.discard();
        BigHeads.admit(golemHead, h.getLevel(), null);
        h.assertValueEqual(BigHeads.recorded(golemHead), -1, "an intake on a copper golem");
        h.succeed();
    }
}
