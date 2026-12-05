package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.block.DeskIndex;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.HeadDonor;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.staff.Band;
import com.coolfreeze23.headinajar.staff.Grievances;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 0.8.3, 3.3 The Chief Happiness Officer: the happy ghast's head on a plinth (sawn with an Executive jar, or promoted
 * from a Team Lead). Its desk job ({@code desk: happy_ghast} on its staff row), all of it only for a fed head:
 * <ul>
 * <li>at dawn, staff within {@link #REACH} (heads on plinths and stations, and living staff) gain {@link #BONUS};</li>
 * <li>rung with a snowball in hand, once a day, it cheers the gloomiest Disengaged (or aggrieved) head on a plinth within
 * {@link #REACH} up to Content (a Grievance ends with it), and the snowball goes: {@link Fx#CHO_CHEER};</li>
 * <li>its own morale never goes under {@link #FLOOR} ("It refuses to be disengaged. HR has tried.");</li>
 * <li>beside it, a Grief Counsellor (the ghast's head) never cries its Disengaged second tear.</li>
 * </ul>
 * In a Cerebral Array it makes 20 FE/t, and 40 while rain or snow falls on the Array (its staff row says 20).
 */
public final class ChiefHappiness {
    /** Its desk job's name (the staff row's {@code desk}). */
    public static final String DESK = "happy_ghast";
    /** How far it reaches: the dawn's lift, the cheer, the Counsellor. */
    public static final double REACH = 8;
    /** Morale at dawn for staff within reach. */
    public static final int BONUS = 2;
    /** Its own morale never goes under this. */
    public static final int FLOOR = Band.CONTENT_AT;
    /** FE/t in a Cerebral Array while weather falls on it. */
    public static final int ARRAY_RAIN = 40;

    private ChiefHappiness() {
    }

    /** Whether a head of this species is a Chief Happiness Officer. */
    public static boolean is(EntityType<?> type) {
        return type != null && Airship.HAPPY_GHAST.equals(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    /** Whether a fed Chief Happiness Officer (not the one at {@code self}) is within {@link #REACH} of {@code at}. */
    public static boolean near(Level level, Vec3 at, BlockPos self) {
        for (BlockPos p : DeskIndex.all(level, DESK)) {
            if (p.equals(self)) continue;
            if (p.getCenter().distanceToSqr(at) <= REACH * REACH) return true;
        }
        return false;
    }

    /** A dawn of a member of staff at {@code at} ({@code self}: its plinth, or null for living staff): +2 near one. */
    public static void dawn(Level level, Vec3 at, BlockPos self, StaffFile f) {
        if (f != null && f.staff() && near(level, at, self)) StaffBlocks.adjust(f, BONUS);
    }

    /** A Grief Counsellor at {@code pos} cries one tear, never two, beside a fed Chief Happiness Officer. */
    public static boolean spares(Level level, BlockPos pos) {
        return near(level, pos.getCenter(), pos);
    }

    /**
     * Its morale never goes under {@link #FLOOR}: put back, with its line over the jar. Returns whether it was put back.
     * Called at its dawn and with its badge's refresh.
     */
    public static boolean floor(JarredHeadBlockEntity head, StaffFile f) {
        if (!is(head.entityType()) || f == null || !f.staff() || f.morale < 0 || f.morale >= FLOOR) return false;
        if (!com.coolfreeze23.headinajar.Config.get(com.coolfreeze23.headinajar.Config.MORALE, true)) return false;
        f.morale = FLOOR;
        f.lowDawns = 0;
        DeskJobs.deskLine(head, null, "happy_ghast.refuses");
        return true;
    }

    // --- the cheer -----------------------------------------------------------------------------------------------------

    /** Whether a snowball on this head is for the cheer (else it pays its wage as any snowball would). */
    public static boolean wantsSnowball(JarredHeadBlockEntity head, ItemStack stack) {
        if (!stack.is(Items.SNOWBALL) || !head.fed() || !(head.getLevel() instanceof ServerLevel level)) return false;
        return head.cheerDay != Staff.day(level) && target(level, head) != null;
    }

    /** The gloomiest staff head on a plinth within reach whose morale is Disengaged or worse, or null. */
    public static JarredHeadBlockEntity target(ServerLevel level, JarredHeadBlockEntity cho) {
        BlockPos pos = cho.getBlockPos();
        JarredHeadBlockEntity best = null;
        int lowest = Integer.MAX_VALUE;
        for (BlockEntity be : HeadDonor.blockEntitiesNear(level, pos, (int) REACH)) {
            if (!(be instanceof JarredHeadBlockEntity h) || h == cho || h.entityType() == null) continue;
            if (be.getBlockPos().getCenter().distanceToSqr(pos.getCenter()) > REACH * REACH) continue;
            StaffFile f = h.staff();
            if (f == null || !f.staff() || !Band.of(f).low()) continue;
            if (f.morale < lowest) {
                lowest = f.morale;
                best = h;
            }
        }
        return best;
    }

    /**
     * Rung with a snowball: the snowball goes from its jar to the other's glass, and that head is Content (a Grievance
     * ends); once a day. The first time: "The Chief Happiness Officer has spoken to Bessie. Bessie is fine now. Please do
     * not ask how."
     */
    public static void cheer(ServerLevel level, JarredHeadBlockEntity cho, ServerPlayer player, ItemStack stack) {
        JarredHeadBlockEntity t = target(level, cho);
        if (t == null) return;
        StaffFile f = t.staff();
        long day = Staff.day(level);
        cho.cheerDay = day;
        cho.setChanged();
        f.morale = Math.max(f.morale, Band.CONTENT_AT);
        f.lowDawns = 0;
        Grievances.check(t, f, null);
        t.setStaff(f);
        StaffBlocks.show(t, f);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        BlockPos a = cho.getBlockPos(), b = t.getBlockPos();
        Vec3 valve = Vec3.atCenterOf(a).add(0, 0.55, 0);
        Vec3 glass = Vec3.atCenterOf(b).add(Vec3.atCenterOf(a).subtract(Vec3.atCenterOf(b)).normalize().scale(0.45));
        Fx.send(level, Fx.of(Fx.CHO_CHEER, valve, glass, -1, -1, 0));
        // the throw, the flight, the splat and their sounds are the client's (drawn from the effect, timed to the arc)
        Component name = Staff.name(f);
        if (!cho.firstCheer) {
            // the long one goes over the jar and into the ringer's chat (it is too long for the action bar)
            cho.firstCheer = true;
            DeskJobs.deskLine(cho, null, "happy_ghast.first_cheer", name);
            player.sendSystemMessage(Component.translatable("desk.headinajar.happy_ghast.first_cheer", name));
        } else {
            DeskJobs.deskLine(cho, player, "happy_ghast.cheer", name);
        }
        HeadSpeak.say(t, null, HeadSpeak.noise(t.entityType()), null);
    }

    // --- the Cerebral Array ------------------------------------------------------------------------------------------------

    /** Its rate in a Cerebral Array: {@link #ARRAY_RAIN} while weather falls on the Array, else its row's. */
    public static int arrayRate(EntityType<?> type, int rate, boolean wet) {
        return is(type) && wet ? Math.max(rate, ARRAY_RAIN) : rate;
    }
}
