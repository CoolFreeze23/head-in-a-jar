package com.coolfreeze23.headinajar.block;

import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * The main chair controller seeks to the synced operation time so late arrivals see the same pose.
 * {@link Tray} controls the drawer independently. Both run on the client.
 */
public class ChairController extends com.coolfreeze23.headinajar.anim.SeekingController<SeparationChairBlockEntity> {
    public enum Clip {
        IDLE("idle", true), READY("ready", true), OPERATION("operation", false), BOTCH("botch", false),
        ABORT("abort", false), AFTERCARE("aftercare", false);

        public final RawAnimation raw;

        Clip(String name, boolean loop) {
            raw = loop ? RawAnimation.begin().thenLoop(name) : RawAnimation.begin().thenPlayAndHold(name);
        }
    }

    /** A clip and how far into it the clock is. */
    public record Choice(Clip clip, double tick) {
    }

    private Clip clip;
    /** Beyond this distance an idle chair stops animating; its idle pose is within a degree of rest. */
    private static final double IDLE_QUIET_DISTANCE = 24;

    public ChairController(SeparationChairBlockEntity chair) {
        super(chair, "main", ChairController::predicate);
        setSoundKeyframeHandler(event -> com.coolfreeze23.headinajar.client.ChairKeyframes.sound(event));
        setParticleKeyframeHandler(event -> com.coolfreeze23.headinajar.client.ChairKeyframes.particle(event));
        setCustomInstructionKeyframeHandler(event -> com.coolfreeze23.headinajar.client.ChairKeyframes.instruction(event));
    }

    /**
     * Choose the clip and its tick at client game time {@code now}, including the partial tick.
     * The ready loop requires both a seated patient and a loaded jar.
     */
    public static Choice choose(SeparationChairBlockEntity chair, double now, boolean seated) {
        if (chair.opStart() >= 0) {
            double t = Math.max(0, Math.min(ChairTimeline.LENGTH, now - chair.opStart()));
            // decided at the point of no return; the botch clip is the operation's twin until well after it
            return new Choice(chair.botched() && t >= ChairTimeline.CUT_COMMIT ? Clip.BOTCH : Clip.OPERATION, t);
        }
        if (chair.abortAt() >= 0 && now - chair.abortAt() < ChairTimeline.ABORT_BLEND + ChairTimeline.ABORT_LENGTH) {
            return new Choice(Clip.ABORT, Math.max(0, now - chair.abortAt() - ChairTimeline.ABORT_BLEND));
        }
        if (chair.finishAt() >= 0 && now - chair.finishAt() < ChairTimeline.AFTERCARE_LENGTH) {
            return new Choice(Clip.AFTERCARE, Math.max(0, now - chair.finishAt()));
        }
        if (seated && chair.jarKind() != SeparationChairBlockEntity.JAR_NONE) {
            return new Choice(Clip.READY, now % ChairTimeline.READY_LENGTH);
        }
        return new Choice(Clip.IDLE, now % ChairTimeline.IDLE_LENGTH);
    }

    private static PlayState predicate(AnimationState<SeparationChairBlockEntity> state) {
        ChairController controller = (ChairController) state.getController();
        SeparationChairBlockEntity chair = state.getAnimatable();
        Level level = chair.getLevel();
        if (level == null) return PlayState.STOP;
        double now = com.coolfreeze23.headinajar.client.ChairClock.now(level);
        Choice choice = choose(chair, now, com.coolfreeze23.headinajar.client.ChairClock.seated(chair));
        if (choice.clip() == Clip.IDLE && controller.clip == Clip.IDLE
                && com.coolfreeze23.headinajar.client.ChairClock.cameraDistance(chair) > IDLE_QUIET_DISTANCE) {
            return PlayState.STOP;
        }
        Clip from = controller.clip;
        controller.clip = choice.clip();
        // a fresh abort blends from wherever the machine is; the idle and ready loops ease into each other; every
        // other start (and any start seen late) snaps to where the clock is
        int blend = 0;
        if (choice.clip() == Clip.ABORT && now - chair.abortAt() < 2) blend = ChairTimeline.ABORT_BLEND;
        else if ((choice.clip() == Clip.IDLE || choice.clip() == Clip.READY) && (from == Clip.IDLE || from == Clip.READY)) blend = 5;
        return controller.show(choice.clip().name(), choice.clip().raw, choice.tick(), blend);
    }

    public Clip clip() {
        return clip;
    }

    /**
     * The jar tray's own controller: out while a jar is loaded, an operation runs, or the finished head jar still stands
     * on it; in otherwise. A chair first seen with its tray out shows it out at once, not sliding out on arrival.
     */
    public static class Tray extends com.coolfreeze23.headinajar.anim.SeekingController<SeparationChairBlockEntity> {
        static final RawAnimation OUT = RawAnimation.begin().thenPlayAndHold("tray_out");
        static final RawAnimation IN = RawAnimation.begin().thenPlayAndHold("tray_in");
        private Boolean out;
        private double changedAt;

        public Tray(SeparationChairBlockEntity chair) {
            super(chair, "tray", Tray::predicate);
            setSoundKeyframeHandler(event -> com.coolfreeze23.headinajar.client.ChairKeyframes.sound(event));
        }

        private static PlayState predicate(AnimationState<SeparationChairBlockEntity> state) {
            Tray tray = (Tray) state.getController();
            SeparationChairBlockEntity chair = state.getAnimatable();
            Level level = chair.getLevel();
            if (level == null) return PlayState.STOP;
            double now = com.coolfreeze23.headinajar.client.ChairClock.now(level);
            boolean out = com.coolfreeze23.headinajar.client.ChairClock.trayOut(chair);
            if (tray.out == null || out != tray.out) {
                // first sight: already there; a change seen happening: play it from its start
                tray.changedAt = tray.out == null ? now - ChairTimeline.TRAY_LENGTH : now;
                tray.out = out;
            }
            return tray.show(out ? "tray_out" : "tray_in", out ? OUT : IN, Math.min(ChairTimeline.TRAY_LENGTH, now - tray.changedAt), 0);
        }
    }
}
