package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffShake;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Rust-Proofing (4.6): the company's benefits package is honeycomb. The golem's own use does the copper, as vanilla
 * does it (honeycomb waxes; an axe takes the wax off, or else scrapes a stage); the mod watches what it did and writes
 * the paperwork: a staff golem waxed is enrolled (+10, "Benefits: rust-proofing" on Jade, a history line, the memo and
 * Benefits Package), its wax taken off withdraws it (-10), a stage scraped off an unwaxed one is a spa day nobody wanted
 * (-5). Honeycomb on one already waxed, and an axe on one with nothing to scrape, are refused with their lines (the golem
 * would do nothing). The +10 and -10 are each a one-off, so waxing and unwaxing all day moves nothing.
 */
public final class RustProofing {
    public static final int ENROLLED = 10, WITHDRAWN = -10, EXFOLIATED = -5;
    /** Jade reads whether a golem is waxed at most this often (it writes the whole golem to find out). */
    static final int JADE_TICKS = 20;

    /** The player and the golem's condition before its own interaction runs. */
    private record Pending(ServerPlayer player, boolean waxed, int stage) {
    }

    private record WaxReading(long tick, boolean waxed) {
    }

    private static final Map<Mob, Pending> PENDING = new WeakHashMap<>();
    private static final Map<Mob, WaxReading> WAXED = new WeakHashMap<>();
    /** Tests: each outcome, "number:what", newest last. */
    public static final List<String> HISTORY = new ArrayList<>();

    private RustProofing() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, RustProofing::use);
        NeoForge.EVENT_BUS.addListener(RustProofing::tick);
    }

    /** A staff copper golem: a worker on file, on the payroll. */
    public static boolean staffGolem(Mob mob) {
        if (!Copper.isGolem(mob) || !Workforce.isWorker(mob)) return false;
        StaffFile f = Staff.of(mob);
        return f != null && f.staff() && f.left == null;
    }

    /** Honeycomb or an axe on a staff golem: refused where the golem would do nothing, else noted for after its own use. */
    static void use(PlayerInteractEvent.EntityInteract event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof Mob golem) || !staffGolem(golem)) return;
        ItemStack held = event.getItemStack();
        boolean honeycomb = held.is(Items.HONEYCOMB), axe = held.is(ItemTags.AXES);
        if (!honeycomb && !axe) return;
        // the main hand speaks first: an empty main hand is the golem's own business (it hands its item over)
        if (event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND && !player.getMainHandItem().isEmpty()) return;
        boolean waxed = Copper.isWaxed(golem);
        int stage = Copper.stage(golem);
        if (honeycomb && waxed) {
            refuse(event, player, golem, "rust_proofing.already");
            return;
        }
        if (axe && !waxed && stage <= 0) {
            refuse(event, player, golem, "rust_proofing.nothing_to_scrape");
            return;
        }
        PENDING.put(golem, new Pending(player, waxed, stage));
    }

    private static void refuse(PlayerInteractEvent.EntityInteract event, ServerPlayer player, Mob golem, String reason) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        Refusals.deny(player, StaffShake.at(golem), reason, Workforce.name(golem));
    }

    /** After the golem's own use: what it did, on file. */
    static void tick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        List<Map.Entry<Mob, Pending>> due = new ArrayList<>(PENDING.entrySet());
        PENDING.clear();
        for (Map.Entry<Mob, Pending> e : due) settle(e.getKey(), e.getValue());
    }

    private static void settle(Mob golem, Pending was) {
        if (golem.isRemoved() || !(golem.level() instanceof ServerLevel level)) return;
        StaffFile f = Staff.of(golem);
        if (f == null) return;
        boolean waxed = Copper.isWaxed(golem);
        int stage = Copper.stage(golem);
        WAXED.remove(golem);
        long day = Staff.day(level);
        String what;
        if (!was.waxed && waxed) {
            what = "enrolled";
            StaffBlocks.adjust(f, ENROLLED);
            f.note("rust_proofed", day, "");
            Memos.send(was.player, Memos.Memo.RUST_PROOFING);
            Advance.grant(was.player, "benefits_package");
            level.sendParticles(ParticleTypes.WAX_ON, golem.getX(), golem.getY() + golem.getBbHeight() * 0.6, golem.getZ(), 8, 0.25, 0.3, 0.25, 0);
        } else if (was.waxed && !waxed) {
            what = "withdrawn";
            StaffBlocks.adjust(f, WITHDRAWN);
            f.note("rust_proofing_withdrawn", day, "");
        } else if (!waxed && stage < was.stage) {
            what = "exfoliated";
            StaffBlocks.adjust(f, EXFOLIATED);
        } else {
            return;
        }
        golem.setData(ModRegistry.STAFF, f);
        HISTORY.add(f.number + ":" + what);
        if (HISTORY.size() > 256) HISTORY.remove(0);
        was.player.displayClientMessage(Lines.of("message.headinajar.rust_proofing." + what, Workforce.name(golem)), true);
    }

    /** Whether a golem is waxed, as Jade asks it (read again at most once a second). */
    public static boolean waxedNow(Mob golem) {
        long now = golem.level().getGameTime();
        WaxReading seen = WAXED.get(golem);
        if (seen != null && now - seen.tick() >= 0 && now - seen.tick() < JADE_TICKS) return seen.waxed();
        boolean waxed = Copper.isWaxed(golem);
        WAXED.put(golem, new WaxReading(now, waxed));
        return waxed;
    }

    /** Jade's server half: "Benefits: rust-proofing" on a staff golem that is waxed (an older client ignores the key). */
    public static void jade(CompoundTag data, Mob mob) {
        if (staffGolem(mob) && waxedNow(mob)) data.putBoolean("RustProofed", true);
    }
}
