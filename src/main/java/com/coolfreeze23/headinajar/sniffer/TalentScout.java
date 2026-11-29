package com.coolfreeze23.headinajar.sniffer;

import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.genetics.Directory;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.GeneArchive;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.staff.Band;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The Talent Scout (0.8.1): a fed sniffer head on a plinth sniffs the creatures within 16 every 30 seconds (24 Engaged,
 * a minute Disengaged) and turns to the nearest whose species its employer's Staff Directory has no stamp for. Rung, it
 * reports it by the eight points of the compass; at dawn it files a shortlist of one blank species and the Directory's
 * hint. A creature it pointed at in the last five minutes, hired with a Lanyard, joins at 60 morale instead of 50.
 * <p>
 * Cost: one entity search of a 16-block box per sniff, on the head's staggered pass; a ring does one more.
 */
public final class TalentScout {
    /** How far it smells (blocks), and how many two-second passes between sniffs, by band. */
    public static final double REACH = 16;
    public static final int SNIFF = 15, SNIFF_ENGAGED = 12, SNIFF_DISENGAGED = 30;
    /** A pointed-out creature stays scouted this long (ticks: five minutes), and joins with this much more morale. */
    public static final int SCOUTED_FOR = 6000, SCOUTED_MORALE = 10;
    /** What a pointed-out creature carries (its persistent data): when, and the scout's name as a history line keeps it. */
    public static final String TAG = "headinajar_scouted";
    /** The advancement's event: a creature the Talent Scout pointed out was hired. */
    public static final String SCOUTED = "scouted";
    /** The eight points of the compass, clockwise from north ({@code desk.headinajar.sniffer.dir.<point>}). */
    public static final List<String> POINTS = List.of("n", "ne", "e", "se", "s", "sw", "w", "nw");
    private static final String DESK = "desk.headinajar.sniffer.";

    /** What tests can read: what each scout pointed at, newest last ("x, y, z|species", "x, y, z|-" for nobody). */
    private static final List<String> POINTED = new ArrayList<>();

    private TalentScout() {
    }

    public static List<String> pointed() {
        return POINTED;
    }

    /** How many passes between sniffs for this head (by its band). */
    public static int every(JarredHeadBlockEntity head) {
        return switch (Band.of(head.staff())) {
            case ENGAGED -> SNIFF_ENGAGED;
            case DISENGAGED, GRIEVANCE -> SNIFF_DISENGAGED;
            default -> SNIFF;
        };
    }

    // --- the Directory it reads ---------------------------------------------------------------------------------------

    /** The Directory key of a head's employer: their team's, else their own (null for nobody's head). */
    public static String key(MinecraftServer server, StaffFile f) {
        if (server == null || f == null || f.employer == null) return null;
        ServerPlayer p = server.getPlayerList().getPlayer(f.employer);
        if (p != null) return GeneArchive.key(p);
        var team = f.employerName == null || f.employerName.isEmpty() ? null : server.getScoreboard().getPlayersTeam(f.employerName);
        return team != null ? "team:" + team.getName() : f.employer.toString();
    }

    /**
     * Whether the Directory keeps a cell for this species: the vanilla creatures, the new arrivals this game has, and
     * other mods' creatures a department or a gene names (as the Directory's own rows are made).
     */
    public static boolean onFile(EntityType<?> type) {
        String id = Directory.id(type);
        if (Directory.VANILLA.contains(id) || com.coolfreeze23.headinajar.supplier.Supplier.delivered().contains(id)) return true;
        if (id.startsWith("minecraft:")) return false;
        if (!Staff.department(type).equals(Staff.GENERAL)) return true;
        for (Gene g : Gene.values()) if (g.sources.contains(id)) return true;
        return false;
    }

    /** Whether a book has any stamp on a species. */
    public static boolean filed(Directory.Book book, String id) {
        for (Directory.Stamp s : Directory.Stamp.values()) if (book.has(s, id)) return true;
        return false;
    }

    /** The nearest creature within reach whose species is on file but unstamped in this key's book, or null. */
    public static Mob nearestUnfiled(ServerLevel level, Vec3 at, String key) {
        if (key == null) return null;
        Directory.Book book = Directory.get(level.getServer()).book(key);
        return level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(REACH),
                        m -> m.isAlive() && m.distanceToSqr(at) <= REACH * REACH && !Hosts.isHost(m) && onFile(m.getType())
                                && !filed(book, Directory.id(m.getType())))
                .stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(at))).orElse(null);
    }

    private static Vec3 nose(JarredHeadBlockEntity head) {
        return Vec3.atCenterOf(head.getBlockPos());
    }

    // --- the sniff ----------------------------------------------------------------------------------------------------

    /** A fed sniffer head's pass: every {@link #every} passes it sniffs, and turns to what it found (or back). */
    public static void pass(ServerLevel level, JarredHeadBlockEntity head) {
        if (head.passes % every(head) != 0) return;
        sniff(level, head);
    }

    /** One sniff now (tests call it directly): the head turns to the nearest unfiled creature, which is marked. */
    public static Mob sniff(ServerLevel level, JarredHeadBlockEntity head) {
        StaffFile f = head.staff();
        Mob found = nearestUnfiled(level, nose(head), key(level.getServer(), f));
        point(level, head, f, found);
        return found;
    }

    private static void point(ServerLevel level, JarredHeadBlockEntity head, StaffFile f, Mob found) {
        BlockPos was = head.heard();
        BlockPos now = found == null ? null : found.blockPosition();
        POINTED.add(head.getBlockPos().toShortString() + "|" + (found == null ? "-" : Directory.id(found.getType())));
        if (POINTED.size() > 64) POINTED.remove(0);
        // the head turns to it (the warden's "heard" spot, which a client already turns a head to; synced only when it
        // changes), with a nod when it has found someone new
        if (now == null ? was != null : !now.equals(was)) head.setHeard(now);
        if (found == null) return;
        CompoundTag tag = new CompoundTag();
        tag.putLong("At", level.getGameTime());
        tag.putString("By", scoutArg(f));
        boolean fresh = !found.getPersistentData().contains(TAG);
        found.getPersistentData().put(TAG, tag);
        if (now.equals(was)) return;
        level.blockEvent(head.getBlockPos(), head.getBlockState().getBlock(), JarredHeadBlockEntity.EV_NOD, 0);
        if (fresh && f != null && f.employer != null) {
            ServerPlayer employer = level.getServer().getPlayerList().getPlayer(f.employer);
            if (employer != null) Memos.send(employer, Memos.Memo.TALENT_SCOUT);
        }
    }

    // --- the bell -----------------------------------------------------------------------------------------------------

    /** Rung while fed: the report (what it smells now), over the jar and on the ringer's action bar. */
    public static void ring(ServerLevel level, JarredHeadBlockEntity head, ServerPlayer ringer) {
        EntityType<?> type = head.entityType();
        Component noise = HeadSpeak.noise(type);
        if (Band.of(head.staff()).low()) {
            say(head, ringer, noise, Lines.of("message.headinajar.scout.stopped"), "scout.stopped");
            return;
        }
        Mob found = sniff(level, head);
        if (found == null) {
            say(head, ringer, noise, Lines.of("message.headinajar.scout.nobody"), "scout.nobody");
            return;
        }
        if (Directory.REDACTED.contains(Directory.id(found.getType()))) {
            say(head, ringer, noise, Lines.of("message.headinajar.scout.unknown"), "scout.unknown");
            return;
        }
        Vec3 c = nose(head);
        double dx = found.getX() - c.x, dz = found.getZ() - c.z;
        int blocks = (int) Math.round(Math.sqrt(found.distanceToSqr(c)));
        Component name = found.getType().getDescription(), dir = Lines.of(DESK + "dir." + point(dx, dz));
        // over the jar with HR's compliment; on the action bar without it (it would not fit)
        head.say(noise, Lines.of(DESK + "unfiled", name, blocks, dir));
        if (ringer != null) ringer.displayClientMessage(HeadSpeak.framed(noise, Lines.of("message.headinajar.scout.unfiled", name, blocks, dir)), true);
        DeskJobs.said().add(head.getBlockPos().toShortString() + "|scout.unfiled");
    }

    /** 0.8.2: whether a ring now would report someone (an unfiled creature in range, the head not too low to care). */
    public static boolean hasReport(ServerLevel level, JarredHeadBlockEntity head) {
        if (Band.of(head.staff()).low()) return false;
        Mob found = sniff(level, head);
        return found != null && !Directory.REDACTED.contains(Directory.id(found.getType()));
    }

    /** The point of the compass of a flat offset (north is -z), one of {@link #POINTS}. */
    public static String point(double dx, double dz) {
        double deg = Math.toDegrees(Math.atan2(dx, -dz));
        return POINTS.get((int) Math.floorMod(Math.round(deg / 45), 8L));
    }

    private static void say(JarredHeadBlockEntity head, ServerPlayer to, Component noise, Component hr, String key) {
        HeadSpeak.say(head, to, noise, hr);
        DeskJobs.said().add(head.getBlockPos().toShortString() + "|" + key);
    }

    // --- the dawn -----------------------------------------------------------------------------------------------------

    /**
     * At dawn, a shortlist when the Directory has blanks: one blank species, with the Directory's own hint where it has
     * one. Said over the jar (unless the dawn already said something there) and sent to the employer within 64 blocks.
     */
    public static void dawn(ServerLevel level, JarredHeadBlockEntity head, StaffFile f, boolean saidSomething) {
        String key = key(level.getServer(), f);
        if (key == null) return;
        Directory.Book book = Directory.get(level.getServer()).book(key);
        List<String> blanks = new ArrayList<>();
        for (String id : Directory.ON_THE_BOOKS) if (!filed(book, id)) blanks.add(id);
        for (String id : com.coolfreeze23.headinajar.supplier.Supplier.delivered()) if (!filed(book, id)) blanks.add(id);
        if (blanks.isEmpty()) return;
        String id = blanks.get(level.random.nextInt(blanks.size()));
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(net.minecraft.resources.ResourceLocation.parse(id)).orElse(null);
        if (type == null) return;
        String hint = "hint.headinajar." + id.replace(':', '.') + ".where";
        Component line = net.minecraft.locale.Language.getInstance().has(hint)
                ? Lines.of(DESK + "shortlist", type.getDescription(), Lines.of(hint))
                : Lines.of(DESK + "shortlist_bare", type.getDescription());
        if (!saidSomething) HeadSpeak.say(head, null, line, null);
        DeskJobs.said().add(head.getBlockPos().toShortString() + "|sniffer.shortlist|" + id);
        ServerPlayer employer = f.employer == null ? null : level.getServer().getPlayerList().getPlayer(f.employer);
        if (employer != null && employer.level() == level && employer.distanceToSqr(nose(head)) <= 64 * 64) {
            employer.sendSystemMessage(Lines.of(DESK + "shortlist_from", Staff.name(f), line));
        }
    }

    // --- scouted hires ------------------------------------------------------------------------------------------------

    /** The scout's name as a history line keeps it: "=" and a custom name, else "#" and its given name's number. */
    public static String scoutArg(StaffFile f) {
        if (f == null) return "";
        return f.customName != null && !f.customName.isEmpty() ? "=" + f.customName : "#" + f.nameIndex;
    }

    /** The scout's name from a history line's argument. */
    public static Component scoutName(String arg) {
        if (arg == null || arg.isEmpty()) return HeadSpeak.noise(EntityType.SNIFFER);
        if (arg.startsWith("=")) return Component.literal(arg.substring(1));
        try {
            int i = Integer.parseInt(arg.substring(1));
            return Component.translatable("staff.headinajar.name." + Math.floorMod(i, Staff.NAMES));
        } catch (NumberFormatException e) {
            return Component.literal(arg);
        }
    }

    /** The scout's argument if a Talent Scout pointed at this creature in the last five minutes, else null. */
    public static String scoutedBy(Mob mob, long now) {
        CompoundTag tag = mob.getPersistentData().getCompound(TAG);
        if (!tag.contains("At") || now < tag.getLong("At") || now - tag.getLong("At") > SCOUTED_FOR) return null;
        return tag.getString("By");
    }

    /**
     * A Lanyard hire: a creature the Talent Scout pointed out joins at 60 instead of 50 (a fresh hire only), with a line on
     * its file and on the hirer's action bar, and the advancement Scouted.
     */
    public static void hired(ServerPlayer player, Mob mob, StaffFile f, boolean fresh) {
        if (f == null) return;
        String by = scoutedBy(mob, player.serverLevel().getGameTime());
        if (by == null) return;
        mob.getPersistentData().remove(TAG);
        if (fresh) f.morale = Math.min(100, f.morale + SCOUTED_MORALE);
        f.note("scouted", Staff.day(player.serverLevel()), by);
        mob.setData(com.coolfreeze23.headinajar.registry.ModRegistry.STAFF, f);
        player.displayClientMessage(Lines.of("message.headinajar.scout.hired", Staff.name(f)), true);
        com.coolfreeze23.headinajar.Advance.grant(player, SCOUTED);
    }
}
