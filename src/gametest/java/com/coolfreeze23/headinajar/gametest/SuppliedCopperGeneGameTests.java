package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.LabMachines;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.GeneArchive;
import com.coolfreeze23.headinajar.genetics.Samples;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.supplier.Supplier;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 0.8.4, the copper golem's genes (4.9) on a real {@code minecraft:copper_golem}, registered only when the supplier has
 * delivered every New Arrival: a syringe and the other bloodless tools are refused with their lines and draw nothing; the
 * Oil Tap draws a sample whose genes are Filing Instinct and Patina, which the Centrifuge and the Sequencer carry through.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedCopperGeneGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedCopperGeneGameTests.class);
    }

    /** A survival player who keeps every line shown to them. */
    private static final class Listener {
        final ServerPlayer player;
        final List<Component> lines = new ArrayList<>();

        Listener(GameTestHelper h, BlockPos at) {
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "copperlistener"), false);
            player = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {
                @Override
                public void displayClientMessage(Component line, boolean actionBar) {
                    lines.add(line);
                    super.displayClientMessage(line, actionBar);
                }
            };
            Connection connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            h.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
            player.setGameMode(GameType.SURVIVAL);
            player.spawnInvulnerableTime = 0;
            Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
            player.moveTo(v.x, v.y, v.z, 0, 0);
        }

        /** The key of the last line shown, and the keys of its translatable arguments. */
        String last() {
            if (lines.isEmpty()) return "nothing";
            Component line = lines.getLast();
            if (!(line.getContents() instanceof TranslatableContents t)) return line.getString();
            StringBuilder out = new StringBuilder(t.getKey());
            for (Object arg : t.getArgs()) {
                if (arg instanceof Component c && c.getContents() instanceof TranslatableContents a) out.append(' ').append(a.getKey());
            }
            return out.toString();
        }
    }

    /** The tool in the main hand used on the creature by a click; returns the line shown. */
    private static String use(Listener l, Item tool, Mob target) {
        l.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
        l.lines.clear();
        l.player.interactOn(target, InteractionHand.MAIN_HAND);
        return l.last();
    }

    private static ItemStack sample(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.is(ModRegistry.BLOOD_SAMPLE.get())) return s;
        return ItemStack.EMPTY;
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void theOilTapSamplesTheGolemsGenes(GameTestHelper h) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("minecraft:copper_golem"))
                .orElseThrow(() -> new GameTestAssertException("no copper golem"));
        List<Gene> genes = List.of(Gene.FILING_INSTINCT, Gene.PATINA);
        h.assertValueEqual(Gene.of("minecraft:copper_golem"), genes, "the golem's genes");
        Listener l = new Listener(h, FLOOR);
        Mob golem = (Mob) h.spawn(type, FLOOR.east(2));
        golem.setNoAi(true);

        h.assertValueEqual(use(l, ModRegistry.SYRINGE.get(), golem), "message.headinajar.bloodless", "a Syringe on the copper golem");
        h.assertValueEqual(use(l, ModRegistry.MARROW_DRILL.get(), golem), "message.headinajar.other_bloodless_tool item.headinajar.oil_tap",
                "a Marrow Drill on the copper golem");
        h.assertTrue(sample(l.player).isEmpty(), "a wrong tool drew a sample");

        use(l, ModRegistry.OIL_TAP.get(), golem);
        ItemStack drawn = sample(l.player);
        h.assertTrue(!drawn.isEmpty() && GeneticsItems.species(drawn) == type, "the Oil Tap drew no golem sample: " + drawn);
        h.assertValueEqual(Samples.genes(drawn), genes, "the sample's genes");

        h.setBlock(FLOOR.west(2), ModRegistry.CENTRIFUGE.get());
        var c = (LabMachines.Centrifuge) h.getBlockEntity(FLOOR.west(2));
        c.energy().set(20_000);
        c.items().setStackInSlot(0, drawn.copyWithCount(1));
        for (int i = 0; i < LabMachines.Centrifuge.TICKS; i++) LabMachines.Centrifuge.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        ItemStack fraction = c.items().getStackInSlot(1);
        h.assertTrue(fraction.is(ModRegistry.DNA_FRACTION.get()) && GeneticsItems.species(fraction) == type, "no golem fraction: " + fraction);
        h.assertValueEqual(Samples.genes(fraction), genes, "the fraction's genes");

        h.setBlock(FLOOR.north(2), ModRegistry.DNA_SEQUENCER.get());
        var s = (LabMachines.Sequencer) h.getBlockEntity(FLOOR.north(2));
        s.energy().set(40_000);
        s.items().setStackInSlot(0, fraction);
        h.assertTrue(s.button(l.player, LabMachines.Sequencer.AUTO), "the Sequencer did not start");
        for (int t = 0; t < LabMachines.Sequencer.TICKS; t++) LabMachines.Sequencer.serverTick(h.getLevel(), s.getBlockPos(), s.getBlockState(), s);
        var archive = GeneArchive.get(h.getLevel().getServer());
        for (Gene g : genes) {
            h.assertTrue(archive.readout(GeneArchive.key(l.player), g) > 0, "the Sequencer read nothing of " + g);
        }
        golem.discard();
        h.getLevel().getServer().getPlayerList().remove(l.player);
        h.succeed();
    }
}
