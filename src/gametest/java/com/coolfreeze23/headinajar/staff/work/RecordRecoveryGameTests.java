package com.coolfreeze23.headinajar.staff.work;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import java.util.function.Consumer;
import java.util.UUID;

/**
 * Arrival tests use a clock in the test world. The save readers use isolated synthetic records so damaged
 * shuttle and head rows stay out of the running server's registries.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class RecordRecoveryGameTests {
    @GameTest(template = "platform")
    public static void missingSpecies(GameTestHelper h) {
        BlockPos pos = new BlockPos(7, 2, 7);
        h.setBlock(pos, WorkRegistry.TIME_CLOCK.get());
        var clock = (TimeClockBlockEntity)h.getBlockEntity(pos);
        CompoundTag entity = new CompoundTag();
        UUID id = UUID.randomUUID();
        entity.putUUID("UUID", id);
        entity.putString("id", "review:missing_species");
        clock.arrive(entity);
        h.assertTrue(clock.arrivals().size()==1, "expected one queued arrival before resolving the missing species");
        clock.serverTick();
        h.assertTrue(clock.arrivals().size() == 1 && id.equals(clock.arrivals().getFirst().getUUID("UUID")) && h.getLevel().getEntity(id)==null
            && !Shuttle.aboard(h.getLevel().getServer(), id), "missing species arrival lost or duplicated");
        h.succeed();
    }
    @GameTest(template = "platform")
    public static void rejectedArrivalDuringClockRemoval(GameTestHelper h) {
        BlockPos pos = new BlockPos(7, 2, 7);
        h.setBlock(pos, WorkRegistry.TIME_CLOCK.get());
        var clock = (TimeClockBlockEntity) h.getBlockEntity(pos);
        var level = h.getLevel();
        var shuttle = Shuttle.data(level.getServer());
        var entity = new CompoundTag();
        UUID id = UUID.randomUUID();
        entity.putUUID("UUID", id);
        entity.putString("id", "minecraft:bat");
        clock.arrive(entity, 321);
        Consumer<EntityJoinLevelEvent> deny = ev -> {
            if (!id.equals(ev.getEntity().getUUID())) return;
            level.removeBlock(clock.getBlockPos(), false);
            ev.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(deny);
        try {
            clock.serverTick();
            h.assertTrue(clock.isRemoved() && level.getEntity(id) == null, "arrival callback did not reject spawn");
            h.assertTrue(clock.arrivals().isEmpty() && shuttle.waiting.stream()
                    .filter(w -> id.equals(w.tag().getUUID("UUID")) && w.stamp() == 321).count() == 1,
                    "removed clock lost or duplicated the rejected passenger");
        } finally {
            NeoForge.EVENT_BUS.unregister(deny);
            shuttle.waiting.removeIf(w -> id.equals(w.tag().getUUID("UUID")));
            shuttle.setDirty();
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void missingClock(GameTestHelper h) {
        CompoundTag tag = new CompoundTag();
        var waiting = new ListTag();
        waiting.add(new CompoundTag());
        tag.put("Waiting", waiting);
        var decoded = Shuttle.Data.load(tag, h.getLevel().registryAccess());
        h.assertTrue(decoded.waitingCount() == 0, "a shuttle row with no clock became an active passenger");
        var saved = decoded.save(new CompoundTag(), h.getLevel().registryAccess());
        h.assertTrue(saved.getList("Waiting", Tag.TAG_COMPOUND).equals(waiting), "saving discarded the invalid shuttle row");
        h.succeed();
    }
    @GameTest(template = "platform")
    public static void invalidHead(GameTestHelper h) throws Exception {
        var load = HeadRegistry.class.getDeclaredMethod("load", CompoundTag.class, HolderLookup.Provider.class);
        load.setAccessible(true);
        var tag = new CompoundTag();
        var rows = new ListTag();
        var valid = new CompoundTag();
        var player = UUID.randomUUID();
        valid.putUUID("player", player);
        valid.putString("dim", "minecraft:overworld");
        valid.putString("where", "player");
        rows.add(valid);
        tag.put("heads", rows);
        var lookup = h.getLevel().registryAccess();
        h.assertTrue(((HeadRegistry)load.invoke(null, tag, lookup)).head(player)!=null, "the valid head failed to load even without the damaged row");
        var invalid = valid.copy();
        invalid.putUUID("player", UUID.randomUUID());
        invalid.putString("where", "unknown_value");
        rows.add(invalid);
        var loaded = (HeadRegistry) load.invoke(null, tag, lookup);
        h.assertTrue(loaded.head(player) != null && loaded.head(invalid.getUUID("player")) == null,
                "loading should keep the valid head and exclude the unknown location");
        var saved = loaded.save(new CompoundTag(), lookup).getList("heads", Tag.TAG_COMPOUND);
        h.assertTrue(saved.size() == 2 && saved.contains(invalid), "saving should retain both rows including the invalid head");
        h.succeed();
    }
}
