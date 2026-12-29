package com.coolfreeze23.headinajar.genetics;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Applies passive traits each tick and fires active genes on Ability or Secondary input. */
public final class GeneEffects {
    private static final Map<Entity, int[]> COOLDOWNS = new WeakHashMap<>();
    private static final Map<Entity, BlockPos> LIGHTS = new WeakHashMap<>();
    /** Bodies whose genes were working at their last tick, per side: they get one more tick to switch everything off. */
    private static final Set<Entity> APPLIED_SERVER = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Entity> APPLIED_CLIENT = Collections.newSetFromMap(new WeakHashMap<>());
    /** Where a body's Glow Cells light was last put (saved with the body, so a light left by an unload is found again). */
    public static final String GLOW_AT = "headinajar_glow_at";

    private GeneEffects() {
    }

    /** Stored serum or mutations only. Temporary Chimera grafts also count in GeneSet.effective(). */
    static boolean carries(Entity e) {
        return e instanceof LivingEntity && e.hasData(ModRegistry.GENES) && !e.getData(ModRegistry.GENES).isEmpty();
    }

    /** Whether genes in this body are working now: a player only in BODY or LINKED form, never an idle Headless Body. */
    public static boolean active(LivingEntity e) {
        if (e instanceof HeadlessBody) return false;
        if (e instanceof Player p) {
            Form f = p.getData(ModRegistry.JAR_STATE).form();
            return f == Form.BODY || f == Form.LINKED;
        }
        return true;
    }

    /** Hosts and bodies get numeric effects at 70%; mecha at full strength. */
    public static float scale(LivingEntity e) {
        return e instanceof MechaEntity ? 1f : 0.7f;
    }

    public static float s(LivingEntity e, Gene g) {
        return active(e) ? Genetics.genes(e).strength(g) : 0;
    }

    public static boolean has(LivingEntity e, Gene g) {
        return s(e, g) >= 0.5f;
    }

    // Only the fixed attribute names in the gene handlers populate this shared client/server table.
    private static final Map<String, ResourceLocation> MODIFIERS = new java.util.concurrent.ConcurrentHashMap<>();

    /** Puts (or with 0 takes off) the gene modifier {@code gene_<id>} on an attribute; only touches it when it changes. */
    static void set(LivingEntity e, Holder<Attribute> attr, String id, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = e.getAttribute(attr);
        if (inst == null) return;
        ResourceLocation key = MODIFIERS.computeIfAbsent(id, name -> HeadInAJar.id("gene_" + name));
        if (amount == 0) {
            if (inst.hasModifier(key)) inst.removeModifier(key);
        } else {
            AttributeModifier existing = inst.getModifier(key);
            if (existing == null || existing.amount() != amount) inst.addOrUpdateTransientModifier(new AttributeModifier(key, amount, op));
        }
    }

    /** Every tick, both sides (movement effects must match on the client that moves the body). */
    public static void tick(LivingEntity e) {
        GeneSet set = Genetics.genes(e);
        boolean on = active(e) && set.effective();
        float k = scale(e);
        set(e, Attributes.JUMP_STRENGTH, "rabbit_spring", on ? 0.15 * s(e, Gene.RABBIT_SPRING) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, NeoForgeMod.SWIM_SPEED, "dolphin_grace", on ? s(e, Gene.DOLPHIN_GRACE) * k : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.MOVEMENT_SPEED, "equine_gait", on ? 0.15 * s(e, Gene.EQUINE_GAIT) * k : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.ARMOR, "golem_frame", on ? 4 * s(e, Gene.GOLEM_FRAME) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.KNOCKBACK_RESISTANCE, "golem_frame", on ? 0.5 * s(e, Gene.GOLEM_FRAME) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.SCALE, "size", on ? (has(e, Gene.GIGANTISM) ? 0.1 : 0) - (has(e, Gene.SHRINKAGE) ? 0.1 : 0) : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.MAX_HEALTH, "hybrid_vigour", on && has(e, Gene.HYBRID_VIGOUR) ? 0.1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.ATTACK_DAMAGE, "mutant_might", on ? 3 * s(e, Gene.MUTANT_MIGHT) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.ATTACK_KNOCKBACK, "mutant_might", on ? 0.5 * s(e, Gene.MUTANT_MIGHT) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.ARMOR, "pachyderm_hide", on ? 3 * s(e, Gene.PACHYDERM_HIDE) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.KNOCKBACK_RESISTANCE, "pachyderm_hide", on ? 0.3 * s(e, Gene.PACHYDERM_HIDE) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        // 0.8.2, Big Boned (the giant, from a fossil): more of you and harder to shift; the cost, a slower walk (a mecha's
        // walk is MechaLogic.riddenSpeed's). "You duck" is the cost line's.
        set(e, Attributes.MAX_HEALTH, "big_boned", on ? GeneNumbers.BIG_BONED_HEALTH * s(e, Gene.BIG_BONED) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.KNOCKBACK_RESISTANCE, "big_boned", on ? GeneNumbers.BIG_BONED_KNOCKBACK * s(e, Gene.BIG_BONED) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.MOVEMENT_SPEED, "big_boned", on && has(e, Gene.BIG_BONED) ? GeneNumbers.BIG_BONED_SLOW : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        boolean daylight = e.level().isDay() && e.level().canSeeSky(e.blockPosition());
        set(e, Attributes.MOVEMENT_SPEED, "photophobia", on && has(e, Gene.PHOTOPHOBIA) && daylight ? -0.15 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (e instanceof Player) set(e, NeoForgeMod.CREATIVE_FLIGHT, "draconic_wings", on && has(e, Gene.DRACONIC_WINGS) ? 1 : 0, AttributeModifier.Operation.ADD_VALUE);
        // the 0.6.2 genes' own attributes and per-tick state (each switches its modifiers off when on is false)
        GentleGenes.tick(e, on, k);
        HostileGenes.tick(e, on, k);
        GeneActives.tick(e, on, k);
        // 0.8.4: Patina's armour and its unhurt days, Heritage Metal's armour
        CopperGenes.tick(e, on, k);
        Set<Entity> applied = appliedSet(e);
        if (!on) {
            // the modifiers above are now off; the light goes too (washed, detached, in a jar, or no genes left)
            applied.remove(e);
            if (e.level() instanceof ServerLevel level) light(e, level, false);
            return;
        }
        applied.add(e);
        movement(e);
        if (!e.level().isClientSide) serverTick(e, (ServerLevel) e.level());
    }

    private static Set<Entity> appliedSet(Entity e) {
        return e.level().isClientSide ? APPLIED_CLIENT : APPLIED_SERVER;
    }

    /** Whether this body's genes were working at its last tick (so it needs a tick to switch them off). */
    public static boolean applied(Entity e) {
        return appliedSet(e).contains(e);
    }

    /** Asks for one more tick of this body, which settles every gene effect to what its genes say now. */
    public static void settle(Entity e) {
        appliedSet(e).add(e);
    }

    /** The body is leaving its level (death, unload, logout, another dimension): its light goes with it. */
    public static void left(Entity e, ServerLevel level) {
        BlockPos old = LIGHTS.remove(e);
        if (old != null && level.isLoaded(old) && level.getBlockState(old).is(Blocks.LIGHT)) {
            level.removeBlock(old, false);
            e.getPersistentData().remove(GLOW_AT);
        }
    }

    /** Climbing, gliding, slow fall, lava floating. Also called from host and mecha steering. */
    public static void movement(LivingEntity e) {
        Vec3 v = e.getDeltaMovement();
        if (has(e, Gene.SPIDER_CLIMB) && e.horizontalCollision) {
            e.setDeltaMovement(v.x, 0.2, v.z);
            e.fallDistance = 0;
            v = e.getDeltaMovement();
        }
        if (has(e, Gene.FEATHER_BONES) && v.y < -0.08) {
            e.setDeltaMovement(v.x, -0.08, v.z);
            e.fallDistance = 0;
        } else if (has(e, Gene.PHANTOM_MEMBRANE) && v.y < -0.3 && e.isShiftKeyDown()) {
            Vec3 look = e.getLookAngle().multiply(1, 0, 1).normalize().scale(0.3);
            e.setDeltaMovement(look.x, -0.1, look.z);
            e.fallDistance = 0;
        }
        if (has(e, Gene.STRIDER_SOLES) && e.isInLava()) e.setDeltaMovement(v.x, Math.max(v.y, 0.12), v.z);
        // Moa Wings: a slow, steerable fall unless you sneak
        if (has(e, Gene.MOA_WINGS) && !e.onGround() && e.getDeltaMovement().y < -0.12 && !e.isShiftKeyDown()) {
            Vec3 now = e.getDeltaMovement();
            e.setDeltaMovement(now.x * 1.02, -0.12, now.z * 1.02);
            e.fallDistance = 0;
        }
        GentleGenes.movement(e);
        HostileGenes.movement(e);
        GeneActives.movement(e);
    }

    private static void serverTick(LivingEntity e, ServerLevel level) {
        int t = e.tickCount;
        if (has(e, Gene.GILLS) && e.isUnderWater()) e.setAirSupply(e.getMaxAirSupply());
        if (has(e, Gene.BLAZE_CORE)) e.clearFire();
        if (e instanceof Player p && has(e, Gene.CAT_EYES) && t % 100 == 0) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, false));
        if (e instanceof Player p && has(e, Gene.HEROS_BLOOD) && t % 200 == 0) p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 400, 0, true, false, false));
        if (has(e, Gene.ECHOLOCATION) && t % 80 == 0) {
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(16), o -> o != e)) {
                other.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
            }
        }
        if (has(e, Gene.AXOLOTL_REGROWTH) && t % 40 == 0 && e.isInWaterOrRain()) e.heal(1);
        if (has(e, Gene.HICCUPS) && e.onGround() && t % (400 + (e.getId() % 400)) == 0) {
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.35, 0));
            e.hurtMarked = true;
            level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.6f, 1.6f);
        }
        if (has(e, Gene.CLUCKING) && t % 300 == 0) level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.CHICKEN_AMBIENT, SoundSource.PLAYERS, 1, 1);
        if (has(e, Gene.MAGNETIC_PERSONALITY) && t % 4 == 0) {
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, e.getBoundingBox().inflate(4),
                    i -> i.getItem().is(net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON) || i.getItem().is(net.minecraft.world.item.Items.IRON_NUGGET))) {
                item.setDeltaMovement(e.position().subtract(item.position()).normalize().scale(0.2));
            }
        }
        light(e, level, has(e, Gene.GLOW_CELLS) || has(e, Gene.BIOLUMINESCENCE));
        if (has(e, Gene.MULE_FIRE) && t % 5 == 0 && e.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            // a trail of fire: sparks behind, and anything right on your heels catches light
            level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + 0.1, e.getZ(), 3, 0.2, 0.05, 0.2, 0.01);
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(1.5), o -> o != e && o != e.getVehicle()
                    && !e.getPassengers().contains(o))) {
                other.igniteForSeconds(3);
            }
        }
        if (has(e, Gene.PHOTOSYNTHESIS) && t % 100 == 0 && level.isDay() && level.canSeeSky(e.blockPosition().above())) {
            if (e instanceof Player p) p.getFoodData().eat(1, 0.5f);
            else e.heal(1);
        }
        if (has(e, Gene.DECAY_AURA) && t % 20 == 0) {
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(6),
                    o -> o != e && o instanceof net.minecraft.world.entity.monster.Enemy)) {
                other.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0), e);
            }
        }
        // 0.8.3: Cloud Nine heals, steams and hums in the happy ghast's weather
        com.coolfreeze23.headinajar.airship.CloudNine.tick(e, level);
        GentleGenes.serverTick(e, level);
        HostileGenes.serverTick(e, level);
        GeneActives.serverTick(e, level);
        int[] cd = COOLDOWNS.get(e);
        if (cd != null) {
            if (cd[0] > 0) cd[0]--;
            if (cd[1] > 0) cd[1]--;
        }
    }

    /**
     * Glow Cells: an invisible light block follows the body. Where it was last put is also saved on the body, so a light
     * left behind when the body unloaded with its chunk is taken away when the body is next ticked.
     */
    private static void light(LivingEntity e, ServerLevel level, boolean glow) {
        BlockPos old = LIGHTS.get(e);
        var data = e.getPersistentData();
        if (old == null && data.contains(GLOW_AT)) old = saved(data.getString(GLOW_AT), level);
        BlockPos now = glow && e.isAlive() ? e.blockPosition().above() : null;
        if (old != null && !old.equals(now)) {
            if (level.isLoaded(old) && level.getBlockState(old).is(Blocks.LIGHT)) level.removeBlock(old, false);
            LIGHTS.remove(e);
            data.remove(GLOW_AT);
            old = null;
        }
        if (now == null) {
            if (data.contains(GLOW_AT)) data.remove(GLOW_AT);
            return;
        }
        boolean lit = level.getBlockState(now).is(Blocks.LIGHT);
        // a light already there that isn't this body's (another glowing body's, or one placed by hand) is left alone
        if (lit && old == null) return;
        if (!lit) {
            if (!level.getBlockState(now).isAir()) return;
            level.setBlock(now, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 10), 3);
        }
        LIGHTS.put(e, now);
        if (old == null) data.putString(GLOW_AT, level.dimension().location() + "|" + now.asLong());
    }

    /** A saved light position, if it is in this level. */
    private static BlockPos saved(String at, ServerLevel level) {
        int bar = at.lastIndexOf('|');
        if (bar < 0 || !at.substring(0, bar).equals(level.dimension().location().toString())) return null;
        try {
            return BlockPos.of(Long.parseLong(at.substring(bar + 1)));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Ticks left before active gene {@code which} (R = 0, G = 1) may fire again; 0 when ready. */
    public static int cooldown(Entity e, int which) {
        int[] cd = COOLDOWNS.get(e);
        return cd == null || which < 0 || which >= cd.length ? 0 : cd[which];
    }

    /** The active genes of a body, in gene order: the first answers R, the second G. */
    public static List<Gene> actives(LivingEntity e) {
        if (!e.hasData(ModRegistry.GENES) || !active(e)) return List.of();
        GeneSet set = Genetics.genes(e);
        return set.effective() ? set.activeGenes() : List.of();
    }

    /** Fires an active gene (R = 0, G = 1). {@code aim} is whoever looks: the pilot of a host or mecha, or the body itself. */
    public static boolean activate(LivingEntity body, LivingEntity aim, int which) {
        return fire(body, aim, which) == null;
    }

    /** The gene a key would fire in this body (R = 0, G = 1), or null when there is none for it. */
    public static Gene keyed(LivingEntity body, int which) {
        List<Gene> actives = actives(body);
        return which < actives.size() ? actives.get(which) : null;
    }

    /**
     * Fires an active gene as {@link #activate} does. Returns null when it fired, else why not, as a refusal reason:
     * {@code gene.none} (no active gene), {@code gene.one_only} (the second key, one gene), {@code gene.cooling},
     * {@code gene.no_target} (nothing in reach to aim at).
     */
    public static String fire(LivingEntity body, LivingEntity aim, int which) {
        List<Gene> actives = actives(body);
        if (actives.isEmpty()) return "gene.none";
        if (which >= actives.size()) return "gene.one_only";
        int[] cd = COOLDOWNS.computeIfAbsent(body, k -> new int[2]);
        if (cd[which] > 0) return "gene.cooling";
        Gene gene = actives.get(which);
        ServerLevel level = (ServerLevel) body.level();
        // a mecha still booting after its pilot climbed in stands up from parked: nothing fires and nothing cools down
        if (body instanceof com.coolfreeze23.headinajar.entity.MechaEntity m && m.boardedAt() >= 0
                && level.getGameTime() - m.boardedAt() < com.coolfreeze23.headinajar.mecha.HopperAnimation.BOOT_END) return "gene.booting";
        // the 0.6.2 actives answer for themselves: null when fired, else their own refusal reason
        String own = GeneActives.fire(gene, body, aim, level, cd, which);
        if (!GeneActives.NOT_MINE.equals(own)) return own;
        Vec3 look = aim.getLookAngle();
        boolean done = switch (gene) {
            case ENDER_BLINK -> {
                Vec3 eye = aim.getEyePosition();
                BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(24)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, aim));
                if (hit.getType() != HitResult.Type.BLOCK) yield false;
                BlockPos to = hit.getBlockPos().relative(hit.getDirection());
                Entity mover = GeneActives.mover(body);
                mover.teleportTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5);
                level.playSound(null, to, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
                cd[which] = 60;
                yield true;
            }
            case GUARDIAN_EYE -> {
                LivingEntity target = target(aim, body, 16);
                if (target == null) yield false;
                target.hurt(level.damageSources().indirectMagic(body, body), 8 * scale(body));
                Vec3 from = aim.getEyePosition(), delta = target.getEyePosition().subtract(from);
                Vec3 direction = delta.normalize();
                int distance = (int) delta.length();
                for (int i = 1; i < distance; i++) {
                    Vec3 p = from.add(direction.scale(i));
                    level.sendParticles(ParticleTypes.BUBBLE, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
                }
                level.playSound(null, body.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1, 1);
                cd[which] = 60;
                yield true;
            }
            case BREEZE_UPDRAFT -> {
                Vec3 eye = aim.getEyePosition().add(look);
                WindCharge charge = new WindCharge(level, eye.x, eye.y, eye.z, look);
                charge.setOwner(body);
                charge.shoot(look.x, look.y, look.z, 1.5f, 1f);
                level.addFreshEntity(charge);
                cd[which] = 30;
                yield true;
            }
            case SONIC_BOOM -> {
                LivingEntity target = target(aim, body, 15);
                if (target == null) yield false;
                target.hurt(level.damageSources().sonicBoom(body), 10);
                level.playSound(null, body.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2, 1);
                cd[which] = 300;
                yield true;
            }
            case SACI_WHIRL -> {
                // a whirlwind hop 8 blocks along your look, leaving a dust devil behind
                Vec3 from = body.position();
                Vec3 flat = new Vec3(look.x, 0, look.z).normalize().scale(8);
                BlockHitResult hit = level.clip(new ClipContext(from.add(0, 0.5, 0), from.add(flat).add(0, 0.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, body));
                Vec3 to = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation().subtract(flat.normalize()) : from.add(flat);
                Entity mover = GeneActives.mover(body);
                level.sendParticles(ParticleTypes.CLOUD, from.x, from.y + 0.5, from.z, 30, 0.3, 0.8, 0.3, 0.05);
                mover.teleportTo(to.x, to.y, to.z);
                level.playSound(null, body.blockPosition(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
                cd[which] = 80;
                yield true;
            }
            case FROST_BREATH -> {
                Vec3 eye = aim.getEyePosition();
                for (int i = 1; i <= 8; i++) {
                    Vec3 p = eye.add(look.scale(i));
                    level.sendParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 4, 0.2 * i / 4, 0.2 * i / 4, 0.2 * i / 4, 0.01);
                }
                for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, body.getBoundingBox().inflate(9), o -> o != body && o != aim && o.isAlive())) {
                    Vec3 to = other.getEyePosition().subtract(eye);
                    if (to.length() > 9 || to.normalize().dot(look) < 0.8) continue;
                    other.setTicksFrozen(Math.max(other.getTicksFrozen(), 200));
                    other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), body);
                    other.hurt(level.damageSources().freeze(), 4 * scale(body));
                }
                level.playSound(null, body.blockPosition(), com.coolfreeze23.headinajar.fx.HouseSounds.GENE_FROST.get(), SoundSource.PLAYERS, 1.5f, 0.6f);
                cd[which] = 100;
                yield true;
            }
            case ATOMIC_BREATH -> {
                // a long fire beam with a huge heat cost on a mecha
                Vec3 eye = aim.getEyePosition();
                LivingEntity target = target(aim, body, 24);
                Vec3 end = target != null ? target.getEyePosition() : eye.add(look.scale(24));
                Vec3 direction = end.subtract(eye).normalize();
                int distance = (int) eye.distanceTo(end);
                for (int i = 1; i < distance; i++) {
                    Vec3 p = eye.add(direction.scale(i));
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0.01);
                }
                if (target != null) {
                    target.hurt(level.damageSources().indirectMagic(body, aim), 12 * scale(body));
                    target.igniteForSeconds(6);
                }
                if (body instanceof MechaEntity mecha) mecha.setHeat(mecha.heat() + mecha.frame().heatCap * 0.4f);
                level.playSound(null, body.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.5f, 0.6f);
                cd[which] = 300;
                yield true;
            }
            case DECAY_AURA -> {
                Vec3 eye = aim.getEyePosition().add(look);
                var skull = new net.minecraft.world.entity.projectile.WitherSkull(level, body, look.scale(1.2));
                skull.setPos(eye.x, eye.y, eye.z);
                level.addFreshEntity(skull);
                level.playSound(null, body.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1, 1);
                cd[which] = 40;
                yield true;
            }
            default -> false;
        };
        return done ? null : "gene.no_target";
    }

    /** The living creature {@code aim} looks at within {@code range}, never {@code aim} or {@code body}. */
    static LivingEntity target(LivingEntity aim, LivingEntity body, double range) {
        Vec3 eye = aim.getEyePosition(), end = eye.add(aim.getLookAngle().scale(range));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(aim, eye, end, new AABB(eye, end).inflate(1),
                o -> o != aim && o != body && o instanceof LivingEntity && o.isAlive(), range * range);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }
}
