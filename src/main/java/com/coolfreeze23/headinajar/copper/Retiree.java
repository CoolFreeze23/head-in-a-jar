package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.staff.StaffFile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

/**
 * A retired member of staff on its statue (4.6): its Personnel File as it was the day it retired (grade, tasks, morale,
 * employer, history), the site it retired from, and its pension's record: the last dawn it had (-1 none), the last day
 * its pension was paid for, and the dawns running it went unpaid (the strike test reads it as it reads a worker's).
 * Kept as a data component on the statue's block entity, so it travels with the statue's item when the statue is mined
 * and comes back onto the block when it is placed.
 */
public record Retiree(CompoundTag file, Optional<GlobalPos> site, long retired, long lastDawn, long paidThrough, int unpaidRun) {
    public static final Codec<Retiree> CODEC = RecordCodecBuilder.create(i -> i.group(
            CompoundTag.CODEC.fieldOf("file").forGetter(Retiree::file),
            GlobalPos.CODEC.optionalFieldOf("site").forGetter(Retiree::site),
            Codec.LONG.optionalFieldOf("retired", 0L).forGetter(Retiree::retired),
            Codec.LONG.optionalFieldOf("last_dawn", -1L).forGetter(Retiree::lastDawn),
            Codec.LONG.optionalFieldOf("paid_through", -1L).forGetter(Retiree::paidThrough),
            Codec.INT.optionalFieldOf("unpaid_run", 0).forGetter(Retiree::unpaidRun)
    ).apply(i, Retiree::new));
    public static final StreamCodec<ByteBuf, Retiree> STREAM = ByteBufCodecs.fromCodec(CODEC);

    /** A file retired today: its pension starts at the next dawn. */
    public static Retiree of(StaffFile f, GlobalPos site, long day) {
        return new Retiree(f.save(), Optional.ofNullable(site), day, day, day, 0);
    }

    /** The file, or null when it does not read. */
    public StaffFile staff() {
        return StaffFile.load(file);
    }

    /** Its pension went unpaid at its last dawn and has not been paid since. */
    public boolean owed() {
        return paidThrough < lastDawn;
    }

    public Retiree dawned(long day, boolean paid) {
        return new Retiree(file, site, retired, day, paid ? day : paidThrough, paid ? 0 : unpaidRun + 1);
    }

    /** Paid late, after a dawn that found the drawer short (the run of unpaid dawns stands, as a worker's does). */
    public Retiree paidLate(long day) {
        return new Retiree(file, site, retired, lastDawn, day, unpaidRun);
    }

    public Retiree withSite(GlobalPos where) {
        return new Retiree(file, Optional.ofNullable(where), retired, lastDawn, paidThrough, unpaidRun);
    }
}
