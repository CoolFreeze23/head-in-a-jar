package com.coolfreeze23.headinajar.mecha;

import com.coolfreeze23.headinajar.entity.HeldBlockEntity;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.fx.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Mecha arms: left and right mouse buttons. Each module acts on press, while held, or on release. */
public final class MechaArms {
    private MechaArms() {
    }

    public static void tick(MechaEntity m, ServerPlayer pilot, int side, boolean held, boolean pressed, boolean released) {
        MechaModule arm = m.arm(side);
        MechaLogic.ArmState s = m.armState[side];
        if (s.cooldown > 0) s.cooldown--;
        // anchored in Siege, the shoulder weapons cycle twice as fast
        if (side >= 2 && s.cooldown > 0 && Siege.locked(m)) s.cooldown--;
        if (arm == null) return;
        float eff = MechaLogic.effectiveness(m);
        if (pressed) s.refused = false;
        if (pressed) s.skipSaid = false;
        if (pressed) MechaSystems.revealed(m);
        if (released) release(m, side);
        if (eff <= 0) return;
        // a blow or a shot pressed a few ticks ago lands now, with its arm clip's contact
        due(m, pilot, side, s);
        switch (arm) {
            case DRILL -> {
                if (held) drill(m, pilot, side, eff);
                else s.target = null;
            }
            case CHAINSAW -> {
                if (pressed) {
                    Entity target = MechaLogic.lookEntity(pilot, m, 4);
                    if (target instanceof LivingEntity victim && m.spend(40)) {
                        victim.hurt(by(m, pilot, DamageTypes.MOB_ATTACK), 8 * eff);
                        m.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6f);
                        return;
                    }
                    BlockHitResult hit = MechaLogic.lookBlock(pilot, 5);
                    if (MechaLogic.miss(hit) || !m.serverLevel().getBlockState(hit.getBlockPos()).is(net.minecraft.tags.BlockTags.LOGS)) {
                        refuse(m, pilot, s, "mecha.arm.chainsaw_log");
                    }
                }
                if (held) chainsaw(m, pilot, side, eff);
            }
            case HYDRAULIC_FIST -> {
                if (pressed && s.cooldown > 0) refuse(m, pilot, s, "mecha.arm.cooling");
                if (!pressed || s.cooldown > 0) return;
                Entity target = MechaLogic.lookEntity(pilot, m, 4.5);
                int force = m.armSlider(side);
                if (!(target instanceof LivingEntity)) {
                    refuse(m, pilot, s, "mecha.arm.no_target");
                    return;
                }
                if (m.spend(300 + 12 * force)) {
                    // the piston hisses as the arm cocks; the blow lands with the strike's contact
                    s.cooldown = 12;
                    s.contactAt = m.level().getGameTime() + ArmAim.STRIKE_CONTACT;
                    s.contactPower = eff;
                    sound(m, side, ArmSounds.FIST_HISS.get());
                }
            }
            case GRAPPLE_HOOK -> {
                if (pressed && s.cooldown > 0) refuse(m, pilot, s, "mecha.arm.cooling");
                if (!pressed || s.cooldown > 0) return;
                Entity target = MechaLogic.lookEntity(pilot, m, 32);
                // a player is yanked only if they trust the pilot (the lifts' rule)
                if (target instanceof net.minecraft.world.entity.player.Player other && !Hopper.trusts(other, pilot)) {
                    refuse(m, pilot, s, "mecha.lift.untrusted", other.getDisplayName());
                    return;
                }
                if (!m.spend(800)) return;
                s.cooldown = 20;
                if (target != null) {
                    Vec3 pull = m.position().subtract(target.position()).normalize().scale(1.4);
                    target.setDeltaMovement(pull.add(0, 0.3, 0));
                    target.hurtMarked = true;
                } else {
                    BlockHitResult hit = MechaLogic.lookBlock(pilot, 32);
                    if (MechaLogic.miss(hit)) {
                        refuse(m, pilot, s, "mecha.arm.no_target");
                        return;
                    }
                    Vec3 pull = hit.getLocation().subtract(m.position()).normalize().scale(1.6);
                    MechaLogic.impulse(m, pull.add(0, 0.35, 0));
                }
                m.playSound(com.coolfreeze23.headinajar.fx.HouseSounds.GRAPPLE_FIRE.get(), 1, 0.5f);
            }
            case TRACTOR_BEAM -> beam(m, pilot, side, held, pressed);
            case RIVET_GUN -> {
                if (!held || s.cooldown > 0) return;
                if (!takeAmmo(m, pilot)) {
                    refuse(m, pilot, s, "mecha.arm.no_rivets");
                    return;
                }
                if (!m.spend(30)) return;
                s.cooldown = 4;
                // out of the gun's barrel, toward what the crosshair is on
                Vec3 from = ArmAim.origin(m, side, 1);
                Vec3 look = ArmAim.end(pilot, m, 48, 1).subtract(from).normalize();
                Arrow rivet = new Arrow(m.serverLevel(), m, new ItemStack(Items.ARROW), null);
                rivet.setPos(from.add(look.scale(0.3)));
                rivet.setBaseDamage(1.0 * eff);
                rivet.pickup = AbstractArrow.Pickup.DISALLOWED;
                rivet.shoot(look.x, look.y, look.z, 3.5f, 1.5f);
                Chimera.tag(rivet, side);
                m.serverLevel().addFreshEntity(rivet);
                m.setHeat(m.heat() + 0.5f);
                sound(m, side, ArmSounds.RIVET_PAK.get());
            }
            case MANIPULATOR_HAND -> {
                if (pressed && s.cooldown > 0) refuse(m, pilot, s, "mecha.arm.cooling");
                if (pressed && s.cooldown <= 0 && m.spend(50)) {
                    s.cooldown = 5;
                    sound(m, side, ArmSounds.HAND_GRIP.get());
                    hand(m, pilot, s);
                }
            }
            case EXCAVATOR_SCOOP -> {
                if (held && s.cooldown <= 0) {
                    s.cooldown = 4;
                    scoop(m, pilot, s);
                }
            }
            case FLAMETHROWER -> {
                if (held && m.spend(60)) flame(m, pilot, side, eff);
            }
            case ARC_CANNON -> {
                if (pressed && s.cooldown > 0) refuse(m, pilot, s, "mecha.arm.cooling");
                else if (pressed && m.battery() < 6000) refuse(m, pilot, s, "mecha.arm.low_power", 6, Component.translatable("block.headinajar.assembly_gantry"));
                if (pressed && s.cooldown <= 0 && m.battery() >= 6000) {
                    // paid at the press, the capacitor whines while the arm winds up; the shot goes with the recoil
                    m.spend(6000);
                    s.cooldown = 10 + 30 * m.armSlider(side) / 100;
                    s.contactAt = m.level().getGameTime() + ArmAim.RECOIL_CONTACT;
                    s.contactPower = (8 + 8 * m.armSlider(side) / 100f) * eff;
                    sound(m, side, ArmSounds.ARC_CHARGE.get());
                }
            }
            case HEMO_SYRINGE -> {
                if (pressed && s.cooldown > 0) refuse(m, pilot, s, "mecha.arm.cooling");
                if (pressed && s.cooldown <= 0) {
                    Entity target = MechaLogic.lookEntity(pilot, m, 4);
                    if (target instanceof net.minecraft.world.entity.player.Player) refuse(m, pilot, s, "mecha.arm.hemo_player");
                    else if (!(target instanceof LivingEntity living)) refuse(m, pilot, s, "mecha.arm.no_target");
                    else if (hemoRefused(m, pilot, s, living)) {
                        // refused with the hand syringes' line: no jab
                    } else if (m.spend(20)) {
                        // the jab lands with the strike's contact
                        s.cooldown = 10;
                        s.contactAt = m.level().getGameTime() + ArmAim.STRIKE_CONTACT;
                        s.contactPower = eff;
                    }
                }
            }
            case HARVESTER -> {
                if (pressed && s.cooldown > 0) refuse(m, pilot, s, "mecha.arm.cooling");
                if (pressed && s.cooldown <= 0) {
                    s.cooldown = 10;
                    harvest(m, pilot, side);
                }
            }
            case WELDING_TORCH -> {
                if (held && m.spend(80)) weld(m, pilot, side, eff);
            }
            case PLASMA_LANCE -> {
                if (held && m.spend(600)) lance(m, pilot, eff);
            }
            default -> {
            }
        }
    }

    /** The pilot whose Manipulator Hand is acting right now (its clicks are the hand's, so the jar's lockout lets them through). */
    private static ServerPlayer acting;

    /** Whether this player's clicks come from their mecha's Manipulator Hand. */
    public static boolean acting(net.minecraft.world.entity.player.Player player) {
        return acting != null && acting == player;
    }

    /** Manipulator Hand: uses the pilot's selected hotbar item like a hand would (on a block, a creature, or the air). */
    private static void hand(MechaEntity m, ServerPlayer pilot, MechaLogic.ArmState s) {
        ItemStack stack = pilot.getMainHandItem();
        Entity target = MechaLogic.lookEntity(pilot, m, 6);
        BlockHitResult hit = target == null ? MechaLogic.lookBlock(pilot, 6) : null;
        if (target == null && hit.getType() != HitResult.Type.BLOCK && stack.isEmpty()) {
            refuse(m, pilot, s, "mecha.arm.no_target");
            return;
        }
        acting = pilot;
        try {
            if (target != null) pilot.attack(target);
            else if (hit.getType() == HitResult.Type.BLOCK) pilot.gameMode.useItemOn(pilot, m.serverLevel(), stack, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            else pilot.gameMode.useItem(pilot, m.serverLevel(), stack, net.minecraft.world.InteractionHand.MAIN_HAND);
        } finally {
            acting = null;
        }
    }

    /** Excavator Scoop: 3x3 of shovel blocks at a time, straight into the Cargo Hold. */
    private static void scoop(MechaEntity m, ServerPlayer pilot, MechaLogic.ArmState s) {
        BlockHitResult hit = MechaLogic.lookBlock(pilot, 6);
        if (MechaLogic.miss(hit)) return;
        int dug = 0, skipped = 0, held = 0;
        for (BlockPos p : square(hit.getBlockPos(), hit.getDirection())) {
            BlockState state = m.serverLevel().getBlockState(p);
            // 0.8.2, Heritage Protection: a suspicious block is left where it lies (scooped, its find is lost)
            if (com.coolfreeze23.headinajar.heritage.Heritage.find(state)) {
                skipped++;
                continue;
            }
            if (!state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL) || m.battery() < 20) continue;
            // ... and so is the ground it rests on (undermined, it falls and its find is lost)
            if (com.coolfreeze23.headinajar.heritage.Heritage.holdsUp(m.serverLevel(), p)) {
                held++;
                continue;
            }
            if (MechaLogic.breakAs(m, pilot, p)) {
                m.spend(20);
                dug++;
            }
        }
        if (dug > 0) m.playSound(SoundEvents.GRAVEL_BREAK, 1, 0.7f);
        if (skipped > 0 || held > 0) skipped(m, pilot, s, skipped);
        else if (dug == 0 && m.battery() >= 20 && m.serverLevel().getBlockState(hit.getBlockPos()).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL)) refuse(m, pilot, s, "mecha.arm.protected");
    }

    /**
     * 0.8.2: suspicious blocks left in a sweep (or, with none, the ground under one), said once a press (the sweep's
     * dust and sound go on as ever).
     */
    private static void skipped(MechaEntity m, ServerPlayer pilot, MechaLogic.ArmState s, int count) {
        if (s.skipSaid) return;
        s.skipSaid = true;
        if (count > 0) com.coolfreeze23.headinajar.heritage.Heritage.skipped(pilot, count);
        else com.coolfreeze23.headinajar.heritage.Heritage.heldUp(pilot);
    }

    /** Flamethrower: a 6-block cone that sets creatures alight. */
    private static void flame(MechaEntity m, ServerPlayer pilot, int side, float eff) {
        ServerLevel level = m.serverLevel();
        Vec3 eye = pilot.getEyePosition(), look = pilot.getLookAngle();
        double cone = 0.95 - 0.25 * m.armSlider(side) / 100.0;
        // the flame itself is drawn by every client from the arm button and the battery, from the nozzle
        if (m.tickCount % 5 == 0) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(7), e -> e != m && e != pilot && e.getVehicle() != m)) {
                Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
                if (to.length() > 7 || to.normalize().dot(look) < cone) continue;
                e.igniteForSeconds(4);
                e.hurt(by(m, pilot, DamageTypes.IN_FIRE), 1 * eff);
            }
        }
        m.setHeat(m.heat() + 8);
    }

    /**
     * Arc Cannon: a hitscan bolt to the first creature in 16 blocks that jumps to up to three hostile ones nearby, one
     * jump every 2 ticks so the chain is seen to travel. Each jump is one memo; every client draws the arc from the
     * cannon's muzzle (the first) or the last creature, to the next. A miss arcs to what the crosshair is on.
     */
    private static void arc(MechaEntity m, ServerPlayer pilot, int side, MechaLogic.ArmState s, float damage) {
        ServerLevel level = m.serverLevel();
        Entity first = MechaLogic.lookEntity(pilot, m, 16);
        m.setHeat(m.heat() + 25);
        sound(m, side, ArmSounds.ARC_CRACK.get());
        int slot = ArmAim.slot(m, side);
        Vec3 from = ArmAim.origin(m, side, 1);
        if (!(first instanceof LivingEntity victim)) {
            Fx.send(level, Fx.of(Fx.ARM_ARC, from, ArmAim.end(pilot, m, 16, 1), m.getId(), -1, slot));
            return;
        }
        s.chain = new java.util.ArrayList<>();
        s.hopDamage = damage;
        hop(m, pilot, s, slot, from, m, victim);
    }

    /** One jump of the arc: the creature is hurt and every client near is told to draw it. */
    private static void hop(MechaEntity m, ServerPlayer pilot, MechaLogic.ArmState s, int slot, Vec3 from, Entity fromEntity, LivingEntity at) {
        int n = s.chain.size();
        s.chain.add(at);
        at.hurt(by(m, pilot, DamageTypes.LIGHTNING_BOLT), s.hopDamage);
        Fx.send(m.serverLevel(), Fx.of(Fx.ARM_ARC, from, at.getBoundingBox().getCenter(), fromEntity.getId(), at.getId(), slot + 64 * n));
        s.hopAt = s.chain.size() < 4 ? m.level().getGameTime() + 2 : -1;
        if (s.hopAt < 0) s.chain = null;
    }

    /** A blow, jab or shot whose arm clip has reached its contact, and the arc's next jump. */
    private static void due(MechaEntity m, ServerPlayer pilot, int side, MechaLogic.ArmState s) {
        long now = m.level().getGameTime();
        if (s.contactAt >= 0 && now >= s.contactAt) {
            boolean fresh = now - s.contactAt <= 4;
            s.contactAt = -1;
            MechaModule arm = m.arm(side);
            if (fresh && arm == MechaModule.HYDRAULIC_FIST) strike(m, pilot, side, s.contactPower);
            else if (fresh && arm == MechaModule.HEMO_SYRINGE) hemo(m, pilot, side, s.contactPower);
            else if (fresh && arm == MechaModule.ARC_CANNON) arc(m, pilot, side, s, s.contactPower);
        }
        if (s.hopAt >= 0 && now >= s.hopAt && s.chain != null && !s.chain.isEmpty()) {
            LivingEntity last = s.chain.getLast();
            java.util.List<LivingEntity> chain = s.chain;
            LivingEntity next = now - s.hopAt > 4 ? null : m.serverLevel().getEntitiesOfClass(LivingEntity.class, last.getBoundingBox().inflate(4),
                            e -> !chain.contains(e) && e != m && e != pilot && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy)
                    .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(last))).orElse(null);
            if (next == null) {
                s.hopAt = -1;
                s.chain = null;
            } else {
                hop(m, pilot, s, ArmAim.slot(m, side), last.getBoundingBox().getCenter(), last, next);
            }
        }
    }

    /** The Hydraulic Fist's blow, on the strike's contact: what is in reach now takes it. */
    private static void strike(MechaEntity m, ServerPlayer pilot, int side, float eff) {
        Entity target = MechaLogic.lookEntity(pilot, m, 4.5);
        if (!(target instanceof LivingEntity victim)) return;
        int force = m.armSlider(side);
        victim.hurt(by(m, pilot, DamageTypes.MOB_ATTACK), (10 + 0.12f * force) * eff);
        Vec3 push = pilot.getLookAngle().multiply(1, 0, 1).normalize();
        victim.knockback(1 + force / 50.0, -push.x, -push.z);
        m.setHeat(m.heat() + 4 * force / 100f);
        sound(m, side, ArmSounds.FIST_STRIKE.get());
    }

    /** Plays an arm's sound for everyone near, from the arm. */
    static void sound(MechaEntity m, int side, net.minecraft.sounds.SoundEvent event) {
        Vec3 at = ArmAim.origin(m, side, 1);
        m.level().playSound(null, at.x, at.y, at.z, event, net.minecraft.sounds.SoundSource.NEUTRAL, 1, ArmSounds.pitch(m.getRandom()));
    }

    /**
     * The hand syringes' rules, refused before the jab (true: refused, nothing is hurt). A bloodless creature has nothing
     * to draw: the line names the tool it takes. A creature with blood under a thick hide (bosses, the Elder Guardian,
     * the Warden) is not jabbed at all; only a Leviathan Needle gets through.
     */
    private static boolean hemoRefused(MechaEntity m, ServerPlayer pilot, MechaLogic.ArmState s, LivingEntity target) {
        var blood = com.coolfreeze23.headinajar.genetics.BloodType.of(target);
        if (blood.bloodless) {
            refuse(m, pilot, s, "mecha.arm.hemo_bloodless",
                    com.coolfreeze23.headinajar.item.GeneticsItems.SyringeItem.toolFor(blood).getDescription());
            return true;
        }
        if (target.getType().is(com.coolfreeze23.headinajar.genetics.BloodType.THICK_HIDE)) {
            refuse(m, pilot, s, "mecha.arm.hemo_hide");
            return true;
        }
        return false;
    }

    /** Hemo-Syringe: a jab that draws a Blood Sample (quality 50-80) and patches the frame with 10% of the damage. */
    private static void hemo(MechaEntity m, ServerPlayer pilot, int side, float eff) {
        Entity target = MechaLogic.lookEntity(pilot, m, 4);
        if (target instanceof net.minecraft.world.entity.player.Player) {
            refuse(m, pilot, m.armState[side], "mecha.arm.hemo_player");
            return;
        }
        if (!(target instanceof LivingEntity victim)) {
            refuse(m, pilot, m.armState[side], "mecha.arm.no_target");
            return;
        }
        if (hemoRefused(m, pilot, m.armState[side], victim)) return;
        float damage = 4 * eff;
        if (!victim.hurt(by(m, pilot, DamageTypes.MOB_ATTACK), damage)) return;
        m.heal(damage * 0.1f);
        int quality = com.coolfreeze23.headinajar.item.GeneticsItems.SyringeItem.quality(victim, 50 + m.getRandom().nextInt(31));
        ItemStack sample = com.coolfreeze23.headinajar.genetics.Samples.mark(com.coolfreeze23.headinajar.item.GeneticsItems.sample(
                com.coolfreeze23.headinajar.registry.ModRegistry.BLOOD_SAMPLE.get(), victim.getType(), quality), com.coolfreeze23.headinajar.genetics.Samples.nitwit(victim));
        ItemStack left = m.has(MechaModule.CARGO_HOLD) ? m.cargo().addItem(sample) : sample;
        com.coolfreeze23.headinajar.staff.Staff.sampled(victim, pilot);
        com.coolfreeze23.headinajar.genetics.Samples.drawn(pilot, victim.getType());
        if (!left.isEmpty()) com.coolfreeze23.headinajar.form.FormActions.give(pilot, left);
        m.playSound(com.coolfreeze23.headinajar.fx.HouseSounds.SYRINGE_JAB.get(), 1, 0.8f);
    }

    /** Harvester: ripe crops in a 5x5 around the block you look at are picked and replanted. */
    private static void harvest(MechaEntity m, ServerPlayer pilot, int side) {
        BlockHitResult hit = MechaLogic.lookBlock(pilot, 8);
        if (MechaLogic.miss(hit)) {
            refuse(m, pilot, m.armState[side], "mecha.arm.nothing_ripe");
            return;
        }
        ServerLevel level = m.serverLevel();
        int picked = 0;
        for (BlockPos p : BlockPos.betweenClosed(hit.getBlockPos().offset(-2, -1, -2), hit.getBlockPos().offset(2, 1, 2))) {
            BlockState state = level.getBlockState(p);
            if (!(state.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop) || !crop.isMaxAge(state) || m.battery() < 10) continue;
            if (!level.mayInteract(pilot, p)) continue;
            BlockPos at = p.immutable();
            var drops = net.minecraft.world.level.block.Block.getDrops(state, level, at, null, pilot, ItemStack.EMPTY);
            ItemStack seed = crop.getCloneItemStack(level, at, state);
            level.setBlock(at, crop.getStateForAge(0), 3);
            m.spend(10);
            picked++;
            boolean seedTaken = false;
            for (ItemStack drop : drops) {
                // replanting costs one seed
                if (!seedTaken && drop.is(seed.getItem())) {
                    drop.shrink(1);
                    seedTaken = true;
                }
                if (drop.isEmpty()) continue;
                ItemStack left = m.has(MechaModule.CARGO_HOLD) ? m.cargo().addItem(drop) : drop;
                if (!left.isEmpty()) net.minecraft.world.level.block.Block.popResource(level, at, left);
            }
        }
        if (picked == 0) refuse(m, pilot, m.armState[side], "mecha.arm.nothing_ripe");
    }

    /** Welding Torch: repairs the mecha you look at, or your own, 2 HP/s for Mecha Plating from the hold (1 per 20 HP). */
    private static void weld(MechaEntity m, ServerPlayer pilot, int side, float eff) {
        Entity looked = MechaLogic.lookEntity(pilot, m, 5);
        MechaEntity target = looked instanceof MechaEntity other ? other : m;
        m.setHeat(m.heat() + 6);
        if (m.tickCount % 10 != 0 || target.getHealth() >= target.getMaxHealth()) return;
        var data = m.getPersistentData();
        int credit = data.getInt("headinajar_weld");
        if (credit <= 0) {
            boolean plate = false;
            for (int i = 0; i < m.cargo().getContainerSize() && !plate; i++) {
                if (m.cargo().getItem(i).is(com.coolfreeze23.headinajar.registry.ModRegistry.MECHA_PLATING.get())) {
                    m.cargo().removeItem(i, 1);
                    plate = true;
                }
            }
            if (!plate) {
                refuse(m, pilot, m.armState[side], "mecha.arm.no_plating",
                        Component.translatable(com.coolfreeze23.headinajar.registry.ModRegistry.MECHA_PLATING.get().getDescriptionId()),
                        Component.translatable(com.coolfreeze23.headinajar.registry.ModRegistry.mechaModule(MechaModule.CARGO_HOLD).getDescriptionId()));
                return;
            }
            credit = 20;
        }
        target.heal(1 * eff);
        data.putInt("headinajar_weld", credit - 1);
    }

    /** Plasma Lance: a 32-block beam, 20 damage a second, that sets things alight. */
    private static void lance(MechaEntity m, ServerPlayer pilot, float eff) {
        ServerLevel level = m.serverLevel();
        Vec3 eye = pilot.getEyePosition(), look = pilot.getLookAngle();
        Entity target = MechaLogic.lookEntity(pilot, m, 32);
        BlockHitResult block = MechaLogic.lookBlock(pilot, 32);
        Vec3 end = target != null ? target.position().add(0, target.getBbHeight() / 2, 0) : block.getLocation();
        // the beam is drawn by every client from the arm button, from the lance's muzzle to what the crosshair is on
        if (target instanceof LivingEntity victim) {
            victim.hurt(level.damageSources().indirectMagic(m, pilot), 1 * eff);
            victim.igniteForSeconds(3);
        }
        m.setHeat(m.heat() + 15);
    }

    private static boolean takeAmmo(MechaEntity m, ServerPlayer pilot) {
        for (var container : new net.minecraft.world.Container[]{m.cargo(), pilot.getInventory()}) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                if (container.getItem(i).is(Items.IRON_NUGGET)) {
                    container.removeItem(i, 1);
                    return true;
                }
            }
        }
        return false;
    }

    private static void drill(MechaEntity m, ServerPlayer pilot, int side, float eff) {
        MechaLogic.ArmState s = m.armState[side];
        BlockHitResult hit = MechaLogic.lookBlock(pilot, 6);
        if (MechaLogic.miss(hit)) {
            s.target = null;
            return;
        }
        BlockPos pos = hit.getBlockPos();
        if (!pos.equals(s.target)) {
            s.target = pos;
            s.progress = 0;
        }
        ServerLevel level = m.serverLevel();
        BlockState state = level.getBlockState(pos);
        // 0.8.2, Heritage Protection: aimed straight at a find, the Drill will not start on it
        if (com.coolfreeze23.headinajar.heritage.Heritage.find(state)) {
            s.target = null;
            s.progress = 0;
            refuse(m, pilot, s, com.coolfreeze23.headinajar.heritage.Heritage.FIND);
            return;
        }
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0) return;
        int torque = m.armSlider(side);
        boolean area = torque >= 50;
        // ... nor, with the single bit, on the ground one rests on (undermined, a find falls and is lost)
        if (!area && com.coolfreeze23.headinajar.heritage.Heritage.holdsUp(level, pos)) {
            s.target = null;
            s.progress = 0;
            refuse(m, pilot, s, com.coolfreeze23.headinajar.heritage.Heritage.HOLDING);
            return;
        }
        // torque buys speed; the 3x3 head is half as fast per block
        float speed = (4 + 12 * (torque / 100f)) * eff * (area ? 0.5f : 1f);
        s.progress += speed / Math.max(0.5f, hardness * 30f);
        if (m.tickCount % 4 == 0) level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
        if (s.progress < 1) return;
        s.progress = 0;
        s.target = null;
        int broken = 0, skipped = 0, held = 0;
        for (BlockPos p : area ? square(pos, hit.getDirection()) : java.util.List.of(pos)) {
            if (m.battery() < 50) break;
            // the 3x3 head goes round a find in its square, and round the ground one rests on
            if (com.coolfreeze23.headinajar.heritage.Heritage.find(level.getBlockState(p))) {
                skipped++;
                continue;
            }
            if (com.coolfreeze23.headinajar.heritage.Heritage.holdsUp(level, p)) {
                held++;
                continue;
            }
            if (MechaLogic.breakAs(m, pilot, p)) {
                m.spend(50);
                broken++;
            }
        }
        if (skipped > 0 || held > 0) skipped(m, pilot, s, skipped);
        else if (broken == 0 && m.battery() >= 50 && !m.serverLevel().getBlockState(pos).isAir()) refuse(m, pilot, s, "mecha.arm.protected");
        m.setHeat(m.heat() + broken);
    }

    private static Iterable<BlockPos> square(BlockPos center, Direction face) {
        java.util.List<BlockPos> out = new java.util.ArrayList<>();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                out.add(switch (face.getAxis()) {
                    case X -> center.offset(0, a, b);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b, 0);
                });
            }
        }
        return out;
    }

    private static void chainsaw(MechaEntity m, ServerPlayer pilot, int side, float eff) {
        MechaLogic.ArmState s = m.armState[side];
        BlockHitResult hit = MechaLogic.lookBlock(pilot, 5);
        if (MechaLogic.miss(hit) || !m.serverLevel().getBlockState(hit.getBlockPos()).is(net.minecraft.tags.BlockTags.LOGS)) {
            s.target = null;
            return;
        }
        if (!hit.getBlockPos().equals(s.target)) {
            s.target = hit.getBlockPos();
            s.progress = 0;
        }
        s.progress += 0.08f * eff;
        if (s.progress < 1) return;
        s.target = null;
        int felled = 0;
        for (BlockPos log : MechaLogic.tree(m.serverLevel(), hit.getBlockPos())) {
            if (m.battery() < 40) break;
            if (MechaLogic.breakAs(m, pilot, log)) {
                m.spend(40);
                felled++;
            }
        }
        m.setHeat(m.heat() + felled * 0.5f);
        m.playSound(com.coolfreeze23.headinajar.fx.HouseSounds.CHAINSAW.get(), 1.2f, 0.6f);
    }

    /** Tractor Beam: v1 telekinesis at mecha scale (24 blocks). Grab on press, carry while held, drop on release. */
    private static void beam(MechaEntity m, ServerPlayer pilot, int side, boolean holding, boolean pressed) {
        MechaLogic.ArmState s = m.armState[side];
        ServerLevel level = m.serverLevel();
        if (pressed && s.held < 0) {
            Entity target = MechaLogic.lookEntity(pilot, m, 24);
            if (target == null) {
                BlockHitResult hit = MechaLogic.lookBlock(pilot, 24);
                if (hit.getType() == HitResult.Type.BLOCK && com.coolfreeze23.headinajar.heritage.Heritage.find(level.getBlockState(hit.getBlockPos()))) {
                    // 0.8.2, Heritage Protection: a find is brushed where it lies, never carried off
                    refuse(m, pilot, s, com.coolfreeze23.headinajar.heritage.Heritage.EVIDENCE);
                    return;
                }
                if (hit.getType() == HitResult.Type.BLOCK && com.coolfreeze23.headinajar.heritage.Heritage.holdsUp(level, hit.getBlockPos())) {
                    // ... nor the ground one rests on (lifted, the find falls and is lost)
                    refuse(m, pilot, s, com.coolfreeze23.headinajar.heritage.Heritage.HOLDING);
                    return;
                }
                if (hit.getType() == HitResult.Type.BLOCK) {
                    BlockState state = level.getBlockState(hit.getBlockPos());
                    if (!state.hasBlockEntity() && state.getDestroySpeed(level, hit.getBlockPos()) >= 0 && state.getDestroySpeed(level, hit.getBlockPos()) <= 50
                            && !net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, hit.getBlockPos(), state, pilot)).isCanceled()) {
                        level.removeBlock(hit.getBlockPos(), false);
                        target = HeldBlockEntity.lift(level, hit.getBlockPos(), state);
                        level.addFreshEntity(target);
                    }
                }
            }
            if (target instanceof net.minecraft.world.entity.player.Player other && !Hopper.trusts(other, pilot)) {
                refuse(m, pilot, s, "mecha.lift.untrusted", other.getDisplayName());
                target = null;
            } else if (target != null && !mayGrab(pilot, target)) {
                refuse(m, pilot, s, "mecha.arm.beam_refused");
                target = null;
            } else if (target == null) {
                refuse(m, pilot, s, "mecha.arm.no_target");
            }
            if (target != null) {
                s.held = target.getId();
                m.setBeamHeld(side, s.held);
            }
        }
        if (s.held < 0) return;
        Entity held = level.getEntity(s.held);
        if (held == null || !held.isAlive() || !m.spend(80)) {
            release(m, side);
            return;
        }
        Vec3 target = pilot.getEyePosition().add(pilot.getLookAngle().scale(4 + held.getBbWidth())).subtract(0, held.getBbHeight() / 2, 0);
        // gravity is cancelled by lifting it each tick, not by the saved NoGravity flag, so nothing is left floating
        // when the pilot logs out or the held thing leaves (a lifted block keeps its own flag)
        held.setDeltaMovement(target.subtract(held.position()).scale(0.35).add(0, held instanceof HeldBlockEntity ? 0 : held.getGravity(), 0));
        held.hurtMarked = true;
        held.fallDistance = 0;
        if (held instanceof HeldBlockEntity block) block.keepHeld();
        m.setHeat(m.heat() + 3 * 0.05f);
    }

    /** What the beam may pick up: a player who trusts the pilot (said apart), not someone's ride, not another person's mecha. */
    private static boolean mayGrab(ServerPlayer pilot, Entity target) {
        if (target instanceof net.minecraft.world.entity.player.Player other) return Hopper.trusts(other, pilot);
        if (target.hasPassenger(e -> e instanceof net.minecraft.world.entity.player.Player)) return false;
        return !(target instanceof MechaEntity other) || other.isOwnedBy(pilot);
    }

    /** Damage an arm deals: from the mecha, on its pilot's behalf, so PvP rules, claims, kill credit and XP apply. */
    static net.minecraft.world.damagesource.DamageSource by(MechaEntity m, net.minecraft.world.entity.player.Player pilot, net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> type) {
        return com.coolfreeze23.headinajar.host.HostEvents.byPilot(m, pilot, type);
    }

    /** Refuses this press of an arm, once however long the button stays held. */
    private static void refuse(MechaEntity m, ServerPlayer pilot, MechaLogic.ArmState s, String reason, Object... args) {
        if (s.refused) return;
        s.refused = true;
        m.dryFire(java.util.Arrays.asList(m.armState).indexOf(s) % 2);
        Refusals.deny(pilot, Refuser.at(m), reason, args);
    }

    /** Lets go of anything the arm carries. */
    public static void release(MechaEntity m, int side) {
        MechaLogic.ArmState s = m.armState[side];
        s.target = null;
        if (s.held >= 0) {
            Entity held = m.level().getEntity(s.held);
            if (held instanceof HeldBlockEntity block) block.drop(block.getDeltaMovement().scale(0.5), false);
            s.held = -1;
            m.setBeamHeld(side, -1);
        }
    }
}
