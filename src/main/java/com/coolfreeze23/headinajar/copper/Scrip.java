package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.registry.MailRegistry;
import com.coolfreeze23.headinajar.staff.SiteState;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffShake;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.items.IItemHandler;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 0.8.4, Company Scrip (4.3). At dawn a worker whose own wage is missing from its clock's Pay Drawer, or a plinth head
 * whose wage is missing from the containers beside it, takes one Scrip there instead: it counts as paid (the strike test,
 * the payroll memo) but costs {@link #MORALE} instead of a wage's +10 ("Paid in Scrip."), with a grey-green sparkle.
 * Three dawns running it asks where the company store is. The copper golem, paid in copper either way, takes it as a
 * wage and has not noticed. Eight staff of one employer paid in Scrip on one dawn: Truck System. The union does not
 * accept Scrip as back pay (Funny Money), and nobody takes it by hand. Without the supplier there is no copper nugget,
 * so no Scrip is made, and none is ever taken.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Scrip {
    /** A dawn paid in Scrip: morale down this much (a wage is +10). */
    public static final int MORALE = -3;
    /** Dawns running before it asks after the company store. */
    public static final int STORE_RUN = 3;
    /** Staff paid in Scrip by one employer on one dawn for Truck System. */
    public static final int TRUCK = 8;
    /** The payday sparkle, in grey-green. */
    static final DustParticleOptions SPARKLE = new DustParticleOptions(new Vector3f(0.55f, 0.66f, 0.5f), 1f);
    /** Who was paid in Scrip, and what was said (tests). */
    public static final List<String> EVENTS = new ArrayList<>();

    private Scrip() {
    }

    /** One Scrip as a wage. */
    static StaffTable.Wage wage() {
        return new StaffTable.Wage(MailRegistry.SCRIP.get(), null, 1);
    }

    /** Whether Scrip is in use in this game (it needs the copper nugget). */
    public static boolean enabled() {
        return Copper.nugget().isPresent();
    }

    /** Whether the species is the copper golem, which is paid in copper either way. */
    static boolean golem(EntityType<?> type) {
        return Copper.COPPER_GOLEM.equals(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    /**
     * A worker's dawn with its wage missing ({@code Shifts.dawn}): one Scrip from the Pay Drawer, if there is one. Says
     * so, sparkles, counts the run, sends the memo and counts Truck System. Returns whether it was paid in Scrip.
     */
    public static boolean pay(TimeClockBlockEntity c, Mob mob, StaffFile f, long day) {
        if (!enabled() || !(mob.level() instanceof ServerLevel level) || !c.takeWage(wage())) return false;
        EntityType<?> type = Secondees.payType(mob);
        level.sendParticles(SPARKLE, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(), 6, 0.25, 0.2, 0.25, 0);
        int run = run(level, f, day);
        if (golem(type)) {
            Workforce.sayNow(mob, Component.translatable("staff.headinajar.say.copper.scrip_golem"));
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("golem " + f.number);
        } else if (run >= STORE_RUN) {
            Workforce.sayNow(mob, HeadSpeak.framed(HeadSpeak.noise(type), Component.translatable("staff.headinajar.say.copper.scrip_store")));
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("store " + f.number);
        } else {
            Workforce.sayNow(mob, Component.translatable("staff.headinajar.say.copper.scrip"));
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("paid " + f.number);
        }
        paid(level, Workforce.employer(mob), day);
        return true;
    }

    /** The morale a dawn paid in Scrip moves: {@link #MORALE}, or a wage's for the copper golem. */
    public static int morale(Mob mob) {
        return golem(Secondees.payType(mob)) ? StaffBlocks.PAID : MORALE;
    }

    /**
     * A plinth head's dawn with its wage missing ({@code StaffBlocks.dawn}): one Scrip from a container beside it, if
     * there is one. Returns whether it was paid in Scrip.
     */
    public static boolean payHead(Level level, BlockPos pos, JarredHeadBlockEntity head, StaffFile f, long day) {
        if (!enabled() || !(level instanceof ServerLevel server) || !takeBeside(level, pos)) return false;
        EntityType<?> type = head.entityType();
        server.sendParticles(SPARKLE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0);
        int run = run(server, f, day);
        if (golem(type)) HeadSpeak.say(head, null, Component.translatable("staff.headinajar.say.copper.scrip_golem"), null);
        else if (run >= STORE_RUN) HeadSpeak.say(head, null, HeadSpeak.noise(type), Component.translatable("staff.headinajar.say.copper.scrip_store"));
        else HeadSpeak.say(head, null, Component.translatable("staff.headinajar.say.copper.scrip"), null);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add((golem(type) ? "golem head " : run >= STORE_RUN ? "store head " : "paid head ") + f.number);
        paid(server, f.employer, day);
        return true;
    }

    /** The morale a head's dawn paid in Scrip moves. */
    public static int headMorale(JarredHeadBlockEntity head) {
        return golem(head.entityType()) ? StaffBlocks.PAID : MORALE;
    }

    /** Takes one Scrip from any item handler on the six sides. */
    private static boolean takeBeside(Level level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(d), d.getOpposite());
            if (h == null) continue;
            for (int i = 0; i < h.getSlots(); i++) {
                if (!h.getStackInSlot(i).is(MailRegistry.SCRIP.get())) continue;
                if (!h.extractItem(i, 1, false).isEmpty()) return true;
            }
        }
        return false;
    }

    /** This dawn on the member of staff's run of Scrip dawns; returns the run. */
    private static int run(ServerLevel level, StaffFile f, long day) {
        MailroomData m = MailroomData.of(level.getServer());
        MailroomData.Run was = m.scrip.get(f.number);
        int run = was != null && was.day() == day - 1 ? was.run() + 1 : was != null && was.day() == day ? was.run() : 1;
        m.scrip.put(f.number, new MailroomData.Run(day, run));
        m.setDirty();
        return run;
    }

    /** The employer's memo (once), and their count towards Truck System. */
    private static void paid(ServerLevel level, UUID employer, long day) {
        if (employer == null) return;
        MailroomData m = MailroomData.of(level.getServer());
        MailroomData.Run was = m.truck.get(employer);
        int n = was != null && was.day() == day ? was.run() + 1 : 1;
        m.truck.put(employer, new MailroomData.Run(day, n));
        m.setDirty();
        ServerPlayer boss = level.getServer().getPlayerList().getPlayer(employer);
        if (boss == null) return;
        Memos.send(boss, Memos.Memo.SCRIP);
        if (n >= TRUCK) Advance.grant(boss, "truck_system");
    }

    // --- by hand ----------------------------------------------------------------------------------------------------

    /**
     * Scrip on a striking site's Rep: the union does not accept it (Funny Money). Scrip on any other member of staff: it
     * goes in the drawer. Before the union's own answer, which would call it a gift.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void byHand(PlayerInteractEvent.EntityInteract event) {
        if (!event.getItemStack().is(MailRegistry.SCRIP.get()) || !(event.getTarget() instanceof Mob mob)) return;
        if (!Workforce.isWorkerOn(event.getLevel(), mob)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (SiteState.rep.test(mob)) {
            Refusals.deny(player, StaffShake.at(mob), "copper.scrip_union");
            Advance.grant(player, "funny_money");
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("union");
        } else {
            Refusals.deny(player, StaffShake.at(mob), "copper.scrip_by_hand");
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("by hand");
        }
    }

    /** Scrip on a plinth head on the payroll: it goes in the chest beside it. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHead(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(MailRegistry.SCRIP.get())) return;
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof JarredHeadBlockEntity head)) return;
        StaffFile f = head.staff();
        if (f == null || !f.staff()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)) return;
        Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(head), "copper.scrip_by_hand");
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("by hand head");
    }
}
