package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.staff.StaffFile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;
import java.util.UUID;

/**
 * A site's Mascot (4.7), on the statue: the week its clock last read from it ({@link Copper#POSES} index, -1 none), the
 * day it was read and the clock that read it; and its Employee of the Month, if it is dedicated to one: the worker's
 * id and a card of its file (number, species, name, employer: enough to say who it is to whoever may see the name).
 * Kept as a data component on the statue's block entity, as a retiree's file is.
 */
public record MascotFile(int week, long day, Optional<BlockPos> clock, Optional<UUID> employee, CompoundTag card) {
    public static final Codec<MascotFile> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("week", -1).forGetter(MascotFile::week),
            Codec.LONG.optionalFieldOf("day", -1L).forGetter(MascotFile::day),
            BlockPos.CODEC.optionalFieldOf("clock").forGetter(MascotFile::clock),
            UUIDUtil.CODEC.optionalFieldOf("employee").forGetter(MascotFile::employee),
            CompoundTag.CODEC.optionalFieldOf("card", new CompoundTag()).forGetter(MascotFile::card)
    ).apply(i, MascotFile::new));
    public static final StreamCodec<ByteBuf, MascotFile> STREAM = ByteBufCodecs.fromCodec(CODEC);
    public static final MascotFile NONE = new MascotFile(-1, -1, Optional.empty(), Optional.empty(), new CompoundTag());

    public MascotFile read(int pose, long when, BlockPos by) {
        return new MascotFile(pose, when, Optional.of(by.immutable()), employee, card);
    }

    public MascotFile dedicated(UUID worker, StaffFile f) {
        StaffFile c = new StaffFile();
        c.number = f.number;
        c.species = f.species;
        c.nameIndex = f.nameIndex;
        c.customName = f.customName;
        c.employer = f.employer;
        c.employerName = f.employerName;
        return new MascotFile(week, day, clock, Optional.of(worker), c.save());
    }

    public MascotFile undedicated() {
        return new MascotFile(week, day, clock, Optional.empty(), new CompoundTag());
    }

    /** The Employee of the Month's card as a file (number, species, name, employer), or null. */
    public StaffFile employeeFile() {
        return employee.isEmpty() ? null : StaffFile.load(card);
    }

    /** The week this statue set for {@code at} on {@code today}, or -1. */
    public int weekFor(BlockPos at, long today) {
        return day == today && clock.isPresent() && clock.get().equals(at) ? week : -1;
    }
}
