package com.coolfreeze23.headinajar.compat;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Mascot;
import com.coolfreeze23.headinajar.copper.MascotFile;
import com.coolfreeze23.headinajar.copper.Retiree;
import com.coolfreeze23.headinajar.copper.RustProofing;
import com.coolfreeze23.headinajar.copper.StatueFiles;
import com.coolfreeze23.headinajar.staff.Band;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

import java.util.List;

/**
 * Jade for the copper workforce (0.8.4), its server half and the lines it adds to the staff line: a retiree's statue
 * reads as its plaque (its number, department and employer, its name for those allowed, the day it retired and whether
 * its pension is owed); a site's Mascot says its week and its Employee of the Month; a waxed staff golem says
 * "Benefits: rust-proofing". Any block entity is asked, and only a statue answers (the supplier's class is not named).
 */
final class JadeStatues {
    static final ResourceLocation STATUE = HeadInAJar.id("statue");

    private JadeStatues() {
    }

    /** A statue's files, for the viewer. */
    static final class Server implements IServerDataProvider<BlockAccessor> {
        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            BlockEntity be = accessor.getBlockEntity();
            if (be == null || !Copper.present() || !Copper.isStatue(be.getBlockState()) || !(be.getLevel() instanceof ServerLevel level)) return;
            Retiree r = StatueFiles.retiree(be);
            StaffFile f = r == null ? null : r.staff();
            if (f != null) {
                EntityType<?> type = Copper.golemType().orElse(null);
                if (type != null) JadeStaffData.write(data, f, type, Staff.department(type), Band.NONE, accessor.getPlayer());
                data.putLong("Retired", Staff.shown(r.retired()));
                if (r.owed()) data.putBoolean("PensionOwed", true);
            }
            MascotFile m = StatueFiles.mascot(be);
            if (m != null && m.clock().isPresent() && m.day() == Staff.day(level) && m.week() >= 0 && Mascot.find(level, m.clock().get()) == be) {
                data.putString("MascotWeek", Copper.POSES.get(Math.min(3, m.week())));
            }
            StaffFile named = m == null ? null : m.employeeFile();
            if (named != null) {
                if (Staff.maySeeName(named, accessor.getPlayer())) {
                    if (named.customName != null && !named.customName.isEmpty()) data.putString("Eotm", named.customName);
                    else data.putInt("EotmIndex", Math.floorMod(named.nameIndex, Staff.NAMES));
                } else {
                    data.putString("EotmNo", Staff.number(named.number));
                }
            }
        }

        @Override
        public ResourceLocation getUid() {
            return STATUE;
        }
    }

    /** A living worker's: whether it is rust-proofed (one call in the staff line's entity data). */
    static void entity(CompoundTag data, Mob mob) {
        RustProofing.jade(data, mob);
    }

    /** The lines this adds to the staff line (one call in its lines). */
    static void lines(CompoundTag data, List<Component> out) {
        if (data.getBoolean("RustProofed")) out.add(Component.translatable("jade.headinajar.rust_proofed"));
        if (data.contains("Retired")) out.add(Component.translatable(data.getBoolean("PensionOwed") ? "jade.headinajar.retired.owed" : "jade.headinajar.retired",
                data.getLong("Retired")));
        if (data.contains("MascotWeek")) out.add(Component.translatable("jade.headinajar.mascot", Component.translatable("jade.headinajar.mascot.week." + data.getString("MascotWeek"))));
        Component eotm = data.contains("Eotm") ? Component.literal(data.getString("Eotm"))
                : data.contains("EotmIndex") ? Component.translatable("staff.headinajar.name." + data.getInt("EotmIndex"))
                : data.contains("EotmNo") ? Component.literal(data.getString("EotmNo")) : null;
        if (eotm != null) out.add(Component.translatable("jade.headinajar.mascot.employee", eotm));
    }
}
