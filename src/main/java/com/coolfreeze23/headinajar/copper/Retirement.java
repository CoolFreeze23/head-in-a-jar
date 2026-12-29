package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.LongServiceCertificateItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffRegister;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.work.Sites;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerIndex;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Retirement (4.6). An unwaxed staff copper golem that reaches Oxidized petrifies where it stands, as vanilla says it
 * must; on staff that is retirement, not a death: its file closes ("retired"), its carry and tools drop, its personal
 * card goes back to the rack, its badge stays on (the lanyard is not returned), and the file goes onto the statue
 * ({@link Retiree}, a data component on the statue's block entity, which travels with the statue when it is mined and
 * placed: {@link RetireeLoot}). HR leaves a Long Service Certificate instead of a Condolence Card, and the employer has
 * the retirement's own line in the Exit Interview's format. The pension is {@link Pensions}'.
 * <p>
 * Recall: scrape the statue back to Unaffected and wake it with an axe, as vanilla does; the golem that steps out takes
 * back its file, grade and tasks, at 30 morale, and is staff again (it walks back to its old clock if that has room).
 * <p>
 * The statue as a colleague: the Lanyard on a retiree is refused ("An axe will bring it back; HR will not."); the
 * Clipboard, sneaking, cannot let a retiree go, only forget it (twice: the pension ends, the badge comes back to HR).
 * A seconded golem (a host with a collar) retires in place as 0.8.0 had it; the Secondment's side is its own.
 */
public final class Retirement {
    public static final String REASON = "staff.headinajar.reason.retired";
    public static final int RECALL_MORALE = 30;
    /** A second sneaking Clipboard on the same retiree within this many ticks forgets it. */
    public static final int FORGET_TICKS = 200;
    /** Tests: each retirement and recall, "number:retired|recalled|forgotten", newest last. */
    public static final List<String> HISTORY = new ArrayList<>();

    /** Who last swung an axe at a retiree's statue this tick (by the statue's place), for the recall's lines. */
    private static final Map<GlobalPos, ServerPlayer> AXED = new HashMap<>();
    private record Recall(Mob golem, Retiree retiree, ServerPlayer player) {
    }

    private record ForgetRequest(GlobalPos statue, long tick) {
    }

    /** Recalled golems to set to work at the end of the tick (the statue is gone by then): the golem and its file. */
    private static final List<Recall> RECALLED = new ArrayList<>();
    /** Statues whose marks are told again at the end of the tick (placed, broken). */
    private static final List<GlobalPos> REMARK = new ArrayList<>();
    /** The last sneaking Clipboard on a retiree, by player: where and when. */
    private static final Map<UUID, ForgetRequest> FORGETTING = new HashMap<>();

    private Retirement() {
    }

    /** One line in {@code HeadInAJar}: retirement, rust-proofing, pensions and the Mascot. */
    public static void register(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(Retirement::joined);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Retirement::useOnStatue);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Retirement::broken);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Retirement::placed);
        NeoForge.EVENT_BUS.addListener(Retirement::tick);
        NeoForge.EVENT_BUS.addListener(StatueMarks::sent);
        RustProofing.register();
        Pensions.register();
    }

    // --- retiring -----------------------------------------------------------------------------------------------------

    /**
     * A staff golem has just become a statue at its feet (0.8.0's leaving, {@code supplier.SuppliedMachines#left}):
     * retirement. Returns false when this is not a plain staff golem standing in a statue (a host or a secondee retires
     * in place, the old way).
     */
    public static boolean retire(ServerLevel level, Mob golem, StaffFile f) {
        if (!Copper.isGolem(golem) || !Workforce.isWorker(golem) || Hosts.isHost(golem) || f == null || f.employer == null) return false;
        BlockPos pos = golem.blockPosition();
        BlockEntity be = StatueFiles.statue(level, pos);
        if (be == null) return false;
        WorkerData d = Workforce.data(golem);
        long day = Staff.day(level);
        // what it carried and its tools drop where it stood; a personal card goes back to its rack; the badge stays on
        for (ItemStack s : d.carried) if (!s.isEmpty()) Block.popResource(level, pos, s.copy());
        d.carried.clear();
        for (ItemStack s : new ItemStack[]{d.tool, d.pocket}) if (!s.isEmpty()) Block.popResource(level, pos, s.copy());
        d.tool = ItemStack.EMPTY;
        d.pocket = ItemStack.EMPTY;
        if (!d.card.isEmpty() && !Sites.returnCard(level, d.clock, d.card)) Block.popResource(level, pos, d.card.copy());
        d.card = ItemStack.EMPTY;
        d.dropTask();
        com.coolfreeze23.headinajar.staff.work.Detail.depart(golem, d);
        Sites.leave(level, d.clock, golem.getUUID());
        WorkerIndex.get(level.getServer()).remove(d.employer, golem.getUUID());
        f.left = new StaffFile.Left(day, REASON);
        f.note("retired", day, "");
        golem.setData(ModRegistry.STAFF, f);
        StatueFiles.setRetiree(be, Retiree.of(f, d.clock, day));
        // HR's certificate, where it happened (no Condolence Card: nobody died)
        Block.popResource(level, pos, LongServiceCertificateItem.of(f, day));
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0);
        tellEmployer(level, f, Component.translatable("staff.headinajar.retirement", Staff.name(f), Staff.species(f),
                Staff.departmentName(Staff.department(golem.getType())), Math.max(0, day - f.joined),
                Component.translatable(StaffTable.noise(golem.getType()))));
        ServerPlayer employer = level.getServer().getPlayerList().getPlayer(f.employer);
        if (employer != null) {
            Memos.send(employer, Memos.Memo.RETIRED, Staff.name(f), Math.max(0, day - f.joined));
            Advance.grant(employer, "long_service");
        }
        StatueMarks.changed(level, pos);
        HISTORY.add(f.number + ":retired");
        if (HISTORY.size() > 256) HISTORY.remove(0);
        return true;
    }

    /** A line to the employer now, or held for their next login (as the Exit Interview is). */
    static void tellEmployer(ServerLevel level, StaffFile f, Component line) {
        if (f.employer == null) return;
        Staff.refresh(f, level.getServer());
        ServerPlayer employer = level.getServer().getPlayerList().getPlayer(f.employer);
        if (employer != null) employer.sendSystemMessage(line);
        else StaffRegister.get(level.getServer()).hold(f.employer, Component.Serializer.toJson(line, level.registryAccess()));
    }

    // --- recall -------------------------------------------------------------------------------------------------------

    /**
     * A copper golem stepping out of a retiree's statue (the axe on an Unaffected statue: the game adds the golem while
     * the statue still stands, then takes the statue away): the file comes off the statue, to be put back to work at the
     * end of the tick.
     */
    static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk() || !(event.getEntity() instanceof Mob golem) || !Copper.isGolem(golem)
                || !(event.getLevel() instanceof ServerLevel level) || Staff.of(golem) != null) return;
        BlockEntity be = StatueFiles.statue(level, golem.blockPosition());
        Retiree r = StatueFiles.retiree(be);
        if (r == null || r.staff() == null) return;
        StatueFiles.setRetiree(be, null);
        ServerPlayer player = AXED.get(GlobalPos.of(level.dimension(), be.getBlockPos()));
        RECALLED.add(new Recall(golem, r, player));
    }

    /** The recalled golem back on staff: its file, grade and tasks, at 30 morale; back to its old clock if it has room. */
    private static void recall(Mob golem, Retiree r, ServerPlayer by) {
        if (golem.isRemoved() || !(golem.level() instanceof ServerLevel level)) return;
        StaffFile f = r.staff();
        long day = Staff.day(level);
        f.left = null;
        f.morale = RECALL_MORALE;
        f.lowDawns = 0;
        f.career.unpaidRun = 0;
        f.career.grievance = false;
        f.paidThrough = day;
        f.lastDawn = day;
        f.note("recalled", day, "");
        golem.setData(ModRegistry.STAFF, f);
        if (f.employer != null) {
            Workforce.enlist(level, golem, f.employer, golem.getType());
            TimeClockBlockEntity clock = r.site().map(s -> Sites.clock(level, s)).orElse(null);
            if (clock != null && f.employer.equals(clock.owner())) clock.join(golem);
        }
        golem.setPersistenceRequired();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, golem.getX(), golem.getY() + golem.getBbHeight(), golem.getZ(), 8, 0.3, 0.3, 0.3, 0);
        tellEmployer(level, f, Component.translatable("staff.headinajar.rehire", Staff.name(f), Staff.species(f)));
        if (by != null) {
            by.displayClientMessage(Lines.of("message.headinajar.retirement.recalled", Workforce.name(golem)), true);
            if (Grades.of(f) == Grades.TEAM_LEAD) Advance.grant(by, "emeritus");
        }
        HISTORY.add(f.number + ":recalled");
        if (HISTORY.size() > 256) HISTORY.remove(0);
    }

    // --- the statue as a colleague ------------------------------------------------------------------------------------

    /** The Lanyard on a retiree is refused; an axe on one is remembered for the recall's lines. Before the statue's own use. */
    static void useOnStatue(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player) || !Copper.present()) return;
        ItemStack held = event.getItemStack();
        boolean lanyard = held.is(WorkRegistry.STAFF_LANYARD.get()), axe = held.is(ItemTags.AXES);
        if (!lanyard && !axe) return;
        BlockEntity be = StatueFiles.statue(level, event.getPos());
        Retiree r = StatueFiles.retiree(be);
        if (r == null) return;
        if (axe) {
            AXED.put(GlobalPos.of(level.dimension(), event.getPos().immutable()), player);
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        StaffFile f = r.staff();
        Refusals.deny(player, Refuser.at(be), "lanyard.retired", f == null ? Component.literal("?") : Staff.name(f));
    }

    /**
     * The Clipboard, sneaking, on a statue that is not its site's Mascot: a retiree cannot be let go, only forgotten (a
     * second time within ten seconds: its pension ends, its file comes off the statue and the badge back to HR); any
     * other statue is not the Mascot. Called from the Clipboard's own use.
     */
    public static boolean forget(ServerPlayer player, ServerLevel level, BlockPos pos, Refuser here) {
        BlockEntity be = StatueFiles.statue(level, pos);
        Retiree r = StatueFiles.retiree(be);
        if (r == null) return Refusals.deny(player, here, "mascot.not_mascot");
        StaffFile f = r.staff();
        if (f == null || !Staff.maySeeName(f, player)) return Refusals.deny(player, here, "clipboard.not_yours");
        long now = level.getGameTime();
        ForgetRequest last = FORGETTING.get(player.getUUID());
        GlobalPos at = GlobalPos.of(level.dimension(), pos.immutable());
        if (last == null || !at.equals(last.statue()) || now - last.tick() > FORGET_TICKS || now < last.tick()) {
            FORGETTING.put(player.getUUID(), new ForgetRequest(at, now));
            return Refusals.deny(player, here, "retired.let_go", Staff.name(f));
        }
        FORGETTING.remove(player.getUUID());
        StatueFiles.setRetiree(be, null);
        Block.popResource(level, pos.above(), new ItemStack(WorkRegistry.STAFF_LANYARD.get()));
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, 0.8f);
        player.displayClientMessage(Lines.of("message.headinajar.retirement.forgotten", Staff.name(f)), true);
        StatueMarks.changed(level, pos);
        HISTORY.add(f.number + ":forgotten");
        if (HISTORY.size() > 256) HISTORY.remove(0);
        return true;
    }

    /** A statue broken: its mark comes off at the end of the tick (the files drop with the item: {@link RetireeLoot}). */
    static void broken(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level) || !Copper.isStatue(event.getState())) return;
        REMARK.add(GlobalPos.of(level.dimension(), event.getPos().immutable()));
    }

    /** A statue placed: its files (if its item carried any) are told at the end of the tick. */
    static void placed(BlockEvent.EntityPlaceEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level) || !Copper.isStatue(event.getPlacedBlock())) return;
        REMARK.add(GlobalPos.of(level.dimension(), event.getPos().immutable()));
    }

    static void tick(ServerTickEvent.Post event) {
        AXED.clear();
        if (!RECALLED.isEmpty()) {
            List<Recall> due = new ArrayList<>(RECALLED);
            RECALLED.clear();
            for (Recall request : due) recall(request.golem(), request.retiree(), request.player());
        }
        if (!REMARK.isEmpty()) {
            List<GlobalPos> due = new ArrayList<>(REMARK);
            REMARK.clear();
            for (GlobalPos g : due) {
                ServerLevel level = event.getServer().getLevel(g.dimension());
                if (level != null && level.isLoaded(g.pos())) StatueMarks.changed(level, g.pos());
            }
        }
    }
}
