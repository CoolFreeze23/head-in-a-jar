package com.coolfreeze23.headinajar.staff;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The staff register: one counter per world (the next staff number, from 1), and the Exit Interview lines waiting for
 * employers who were offline when their staff left (at most {@value #WAITING} each, sent at their next login). 0.8.2:
 * whether Staff No. 0000 has been entered (once per world, ever; saved only once it has, so an older world reads as
 * never).
 */
public final class StaffRegister extends SavedData {
    private static final String NAME = "headinajar_staff";
    public static final int WAITING = 8;
    private int next = 1;
    /** 0.8.2: Staff No. 0000 has been entered in the register (it is never freed, not even by a death). */
    private boolean zero;
    /** The unique hatch's placer. The pager can drop an undelivered memo at logout, even for an online hatch. */
    private UUID zeroPlacer;
    /** One advancement per placer, independent of the capped Exit Interview queue. */
    private final Set<UUID> excavations = new LinkedHashSet<>();
    /** Waiting lines per employer, as component JSON, oldest first. */
    private final Map<UUID, List<String>> waiting = new HashMap<>();

    public static StaffRegister get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(StaffRegister::new, StaffRegister::load, null), NAME);
    }

    /** Takes the next staff number. */
    public int take() {
        setDirty();
        return next++;
    }

    /**
     * 0.8.2: takes Staff No. 0000 if it has never been taken in this world (true), else false. The counter is not
     * touched: HR did not issue this number.
     */
    public boolean takeZero() {
        if (zero) return false;
        zero = true;
        setDirty();
        return true;
    }

    /** 0.8.2: whether Staff No. 0000 has been entered. */
    public boolean zeroTaken() {
        return zero;
    }

    /** Reserve the discovery before looking for an online player. Only the first hatch is No. 0000. */
    public boolean excavatedHatch(UUID placer) {
        if (excavations.add(placer)) setDirty();
        if (!takeZero()) return false;
        zeroPlacer = placer;
        return true;
    }

    /** On hatching or login. A disabled advancement can wait. The memo's own saved bit prevents repeats. */
    public void deliverHatch(ServerPlayer player) {
        UUID id = player.getUUID();
        if (excavations.contains(id)) {
            Advance.grant(player, "before_records_began");
            var award = player.server.getAdvancements().get(HeadInAJar.id("before_records_began"));
            if (award != null && player.getAdvancements().getOrStartProgress(award).isDone()) {
                excavations.remove(id);
                setDirty();
            }
        }
        if (id.equals(zeroPlacer)) Memos.send(player, Memos.Memo.STAFF_ZERO);
    }

    /** The number the next creature will get (tests). */
    public int peek() {
        return next;
    }

    public void hold(UUID employer, String json) {
        List<String> lines = waiting.computeIfAbsent(employer, k -> new ArrayList<>());
        lines.add(json);
        while (lines.size() > WAITING) lines.remove(0);
        setDirty();
    }

    /** The lines waiting for an employer, removed from the register. */
    public List<String> release(UUID employer) {
        List<String> lines = waiting.remove(employer);
        if (lines != null) setDirty();
        return lines == null ? List.of() : lines;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("next", next);
        if (zero) tag.putBoolean("zero", true);
        if (zeroPlacer != null) tag.putUUID("zeroPlacer", zeroPlacer);
        if (!excavations.isEmpty()) {
            ListTag list = new ListTag();
            for (UUID id : excavations) list.add(StringTag.valueOf(id.toString()));
            tag.put("excavations", list);
        }
        if (!waiting.isEmpty()) {
            CompoundTag w = new CompoundTag();
            waiting.forEach((id, lines) -> {
                ListTag list = new ListTag();
                for (String s : lines) list.add(StringTag.valueOf(s));
                w.put(id.toString(), list);
            });
            tag.put("waiting", w);
        }
        return tag;
    }

    public static StaffRegister load(CompoundTag tag, HolderLookup.Provider registries) {
        StaffRegister r = new StaffRegister();
        r.next = Math.max(1, tag.getInt("next"));
        r.zero = tag.getBoolean("zero");
        if (r.zero && tag.hasUUID("zeroPlacer")) r.zeroPlacer = tag.getUUID("zeroPlacer");
        for (Tag t : tag.getList("excavations", Tag.TAG_STRING)) {
            try {
                r.excavations.add(UUID.fromString(t.getAsString()));
            } catch (IllegalArgumentException ignored) {
                // An unreadable name must not suppress the other owners' discoveries.
            }
        }
        CompoundTag w = tag.getCompound("waiting");
        for (String key : w.getAllKeys()) {
            try {
                UUID id = UUID.fromString(key);
                List<String> lines = new ArrayList<>();
                for (Tag t : w.getList(key, Tag.TAG_STRING)) lines.add(t.getAsString());
                r.waiting.put(id, lines);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return r;
    }
}
