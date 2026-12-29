package com.coolfreeze23.headinajar.form;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Where every decapitated player's head and idle body are, and who they trust. A player's head is never an item:
 * it is the player, an entity, a Cradle's content or carried. Saved with the overworld.
 */
public final class HeadRegistry extends SavedData {
    public enum Where {
        /** The player is the jar (JAR, HOSTED, PILOT, SOCKET). */
        PLAYER,
        /** A Head Jar entity in the world. */
        ENTITY,
        /** Docked in a Life Support Cradle. */
        CRADLE,
        /** In the player's own Head Satchel. */
        CARRIED
    }

    /** A place in a dimension. */
    public record Spot(ResourceKey<Level> dimension, Vec3 pos) {
        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("dim", dimension.location().toString());
            tag.putDouble("x", pos.x);
            tag.putDouble("y", pos.y);
            tag.putDouble("z", pos.z);
            return tag;
        }

        static Spot load(CompoundTag tag) {
            if (tag.getString("dim").isBlank()) throw new IllegalArgumentException("Empty dimension");
            if (!Double.isFinite(tag.getDouble("x")) || !Double.isFinite(tag.getDouble("y")) || !Double.isFinite(tag.getDouble("z")))
                throw new IllegalArgumentException("Non-finite position");
            return new Spot(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("dim"))),
                    new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z")));
        }

        public static Spot of(net.minecraft.world.entity.Entity entity) {
            return new Spot(entity.level().dimension(), entity.position());
        }
    }

    /** Where a head is. {@code entity} is the Head Jar entity's id when {@code where} is ENTITY. */
    public record Head(Where where, Spot spot, UUID entity) {
    }

    /** An idle body: a Headless Body or, once it has died, a Corpse. */
    public record Body(UUID entity, Spot spot, boolean corpse) {
    }

    private static final String NAME = "headinajar_heads";
    private final ListTag unreadableHeads = new ListTag(), unreadableBodies = new ListTag(), unreadableTrust = new ListTag();
    private final Map<UUID, Head> heads = new HashMap<>();
    // A destroyed, registered jar whose owner was offline. The flag distinguishes burning from other causes.
    private final Map<UUID, Boolean> lostHeads = new HashMap<>();
    private final ListTag unreadableLosses = new ListTag();
    private final Map<UUID, Body> bodies = new HashMap<>();
    private final Map<UUID, Set<UUID>> trust = new HashMap<>();

    public static HeadRegistry get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(HeadRegistry::new, HeadRegistry::load, null), NAME);
    }

    public static HeadRegistry get(Player player) {
        return get(player.getServer());
    }

    public Head head(UUID player) {
        return heads.get(player);
    }

    public void setHead(UUID player, Head head) {
        if (head == null) heads.remove(player);
        else heads.put(player, head);
        lostHeads.remove(player);
        setDirty();
    }

    /** Only destruction of the exact registered entity counts. A stale jar or a missing chunk proves nothing. */
    public boolean headDestroyed(UUID player, UUID entity, boolean heat) {
        Head head = heads.get(player);
        if (head == null || head.where() != Where.ENTITY || !entity.equals(head.entity())) return false;
        heads.remove(player);
        lostHeads.put(player, heat);
        setDirty();
        return true;
    }

    Boolean takeHeadLoss(UUID player) {
        Boolean heat = lostHeads.remove(player);
        if (heat != null) setDirty();
        return heat;
    }

    public Body body(UUID player) {
        return bodies.get(player);
    }

    public void setBody(UUID player, Body body) {
        if (body == null) bodies.remove(player);
        else bodies.put(player, body);
        setDirty();
    }

    /** Save movement only for the registered body and only when its position changes. */
    public void moveBody(UUID player, UUID entity, Spot spot) {
        Body body = bodies.get(player);
        if (body != null && body.entity().equals(entity) && !body.spot().equals(spot)) {
            bodies.put(player, new Body(entity, spot, body.corpse()));
            setDirty();
        }
    }

    public void moveHead(UUID player, UUID entity, Spot spot) {
        Head head = heads.get(player);
        if (head != null && head.where() == Where.ENTITY && entity.equals(head.entity()) && !head.spot().equals(spot)) {
            heads.put(player, new Head(Where.ENTITY, spot, entity));
            setDirty();
        }
    }

    /** Clear head, body and pending loss when a player reattaches or dies. Trust survives both. */
    public void clear(UUID player) {
        heads.remove(player);
        lostHeads.remove(player);
        bodies.remove(player);
        setDirty();
    }

    public boolean trusts(UUID owner, UUID other) {
        return owner.equals(other) || trust.getOrDefault(owner, Set.of()).contains(other);
    }

    /** Owner, a trusted player, or a teammate. */
    public boolean trusts(UUID owner, Player other) {
        if (trusts(owner, other.getUUID())) return true;
        Player ownerPlayer = other.getServer() == null ? null : other.getServer().getPlayerList().getPlayer(owner);
        return ownerPlayer != null && ownerPlayer.isAlliedTo(other);
    }

    public Set<UUID> trusted(UUID owner) {
        return trust.getOrDefault(owner, Set.of());
    }

    public boolean setTrust(UUID owner, UUID other, boolean trusted) {
        Set<UUID> set = trust.computeIfAbsent(owner, k -> new HashSet<>());
        boolean changed = trusted ? set.add(other) : set.remove(other);
        if (changed) setDirty();
        return changed;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag headList = unreadableHeads.copy();
        heads.forEach((id, head) -> {
            CompoundTag t = head.spot().save();
            t.putUUID("player", id);
            t.putString("where", head.where().name());
            if (head.entity() != null) t.putUUID("entity", head.entity());
            headList.add(t);
        });
        tag.put("heads", headList);
        ListTag losses = unreadableLosses.copy();
        lostHeads.forEach((id, heat) -> {
            CompoundTag t = new CompoundTag();
            t.putUUID("player", id);
            t.putBoolean("heat", heat);
            losses.add(t);
        });
        tag.put("lostHeads", losses);
        ListTag bodyList = unreadableBodies.copy();
        bodies.forEach((id, body) -> {
            CompoundTag t = body.spot().save();
            t.putUUID("player", id);
            t.putUUID("entity", body.entity());
            t.putBoolean("corpse", body.corpse());
            bodyList.add(t);
        });
        tag.put("bodies", bodyList);
        ListTag trustList = unreadableTrust.copy();
        trust.forEach((id, set) -> {
            CompoundTag t = new CompoundTag();
            t.putUUID("player", id);
            ListTag others = new ListTag();
            for (UUID other : set) others.add(NbtUtils.createUUID(other));
            t.put("trusted", others);
            trustList.add(t);
        });
        tag.put("trust", trustList);
        return tag;
    }

    private static HeadRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        HeadRegistry r = new HeadRegistry();
        RegistryRows.read(tag, NAME, "heads", r.unreadableHeads, c -> {
            Where where = Where.valueOf(c.getString("where").toUpperCase(Locale.ROOT));
            UUID entity = where == Where.ENTITY || c.contains("entity") ? c.getUUID("entity") : null;
            r.heads.put(c.getUUID("player"), new Head(where, Spot.load(c), entity));
        });
        RegistryRows.read(tag, NAME, "lostHeads", r.unreadableLosses, c -> {
            UUID id = c.getUUID("player");
            if (!c.contains("heat", Tag.TAG_BYTE)) throw new IllegalArgumentException("Missing heat flag");
            if (!r.heads.containsKey(id)) r.lostHeads.put(id, c.getBoolean("heat"));
        });
        RegistryRows.read(tag, NAME, "bodies", r.unreadableBodies, c ->
                r.bodies.put(c.getUUID("player"), new Body(c.getUUID("entity"), Spot.load(c), c.getBoolean("corpse"))));
        RegistryRows.read(tag, NAME, "trust", r.unreadableTrust, c -> {
            Set<UUID> set = new HashSet<>();
            if (!(c.get("trusted") instanceof ListTag trusted)) throw new IllegalArgumentException("Invalid trust list");
            for (Tag u : trusted) set.add(NbtUtils.loadUUID(u));
            r.trust.put(c.getUUID("player"), set);
        });
        return r;
    }
}
