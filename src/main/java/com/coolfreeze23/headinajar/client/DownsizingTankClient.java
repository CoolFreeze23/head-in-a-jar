package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.DownsizingTank;
import com.coolfreeze23.headinajar.block.HeadInfo;
import com.coolfreeze23.headinajar.machine.KitController;
import com.coolfreeze23.headinajar.machine.KitController.Choice;
import com.coolfreeze23.headinajar.machine.MachineKit;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.cache.object.GeoBone;

/**
 * 0.8.4, the Downsizing Tank on the client: its clips (the gauge falling and the sponge swelling over the run, the brine
 * bubbling in the sight glass, a quiet idle while someone has the screen open, the refusal's kick), the head in the vat
 * shrinking from 1.0 to 0.6 with the run, a player's own jar shrinking the same way while it stands in the vat, and the
 * fizz off the brine drum.
 */
public final class DownsizingTankClient {
    private DownsizingTankClient() {
    }

    /** The clips' lengths (ticks): the brine's bubbles, the idle, the refusal, the needle's ease home after a run. */
    static final int BUBBLES = 40, IDLE = 100, REFUSE = 8, HOME = 12;
    /** What the tank controller last played: something else, or the run. */
    private static final int PLAYED_OTHER = 0, PLAYED_RUN = 1;
    /** The sponge bone's two cubes (dry top, wet core): both hidden while the tray is empty. */
    private static final int SPONGE_CUBES = 0b11;
    /** Where the brine drum's top and the sponge are (model px). */
    private static final Vec3 DRUM_TOP = new Vec3(-1, 32, 3.5), SPONGE = new Vec3(4, 28, -3.5);

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.DOWNSIZING_TANK_BE.get(), c -> new Renderer());
    }

    // --- clips ----------------------------------------------------------------------------------------------------

    public static void controllers(DownsizingTank tank, AnimatableManager.ControllerRegistrar controllers) {
        // the needle and the sponge: the run seeked by the kit's clock (a late joiner sees the same gauge), held swollen
        // while the wet sponge waits in the tray; a quiet idle while the screen is open; a refusal kicks the needle
        MachineAnimations.add(controllers, new KitController<>(tank, "tank", (t, now, k) -> {
            MachineKit kit = t.kit();
            double r = kit.since(MachineKit.EV_REFUSE, now);
            Choice choice;
            if (r >= 0 && r < REFUSE) choice = new Choice("refuse", r);
            else if (kit.running()) choice = new Choice("run", Math.min(DownsizingTank.TICKS, Math.max(0, kit.elapsed(now))));
            else if (t.sponge() == DownsizingTank.SPONGE_WET) choice = new Choice("wet", 0);
            else if (kit.open()) choice = new Choice("idle", now % IDLE);
            else choice = null;
            boolean run = choice != null && choice.clip().equals("run");
            // a run that ends or is cut short: the needle eases home rather than jumping
            if (!run && k.lastState == PLAYED_RUN) k.blendNext = HOME;
            k.lastState = run ? PLAYED_RUN : PLAYED_OTHER;
            return choice;
        }, "idle"));
        // the brine bubbling up the sight glass while the run advances
        MachineAnimations.add(controllers, new KitController<>(tank, "brine", (t, now, k) ->
                t.kit().advancing() ? new Choice("bubbles", now % BUBBLES) : null, "bubbles"));
    }

    static boolean awake(DownsizingTank t, double now) {
        MachineKit kit = t.kit();
        return kit.running() || kit.open() || kit.since(MachineKit.EV_REFUSE, now) < REFUSE + HOME;
    }

    /** The client's tick: the brine fizzing off the drum's top while the run advances, the wet sponge dripping now and then. */
    public static void tick(DownsizingTank t) {
        Level level = t.getLevel();
        Player me = Minecraft.getInstance().player;
        if (level == null || me == null || me.distanceToSqr(t.getBlockPos().getCenter()) > 24 * 24) return;
        if (t.kit().advancing() && level.random.nextInt(10) == 0) {
            Vec3 p = MachineKeyframes.world(t, DRUM_TOP.add((level.random.nextDouble() - 0.5) * 3, 0, (level.random.nextDouble() - 0.5) * 3));
            level.addParticle(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFF5FC8C0), p.x, p.y, p.z, 0, 0.04, 0);
        }
        if (t.sponge() == DownsizingTank.SPONGE_WET && !t.kit().running() && level.random.nextInt(60) == 0) {
            Vec3 p = MachineKeyframes.world(t, SPONGE.add((level.random.nextDouble() - 0.5) * 3, 0, -1.6));
            level.addParticle(ParticleTypes.DRIPPING_WATER, p.x, p.y, p.z, 0, 0, 0);
        }
    }

    // --- the head's size -----------------------------------------------------------------------------------------

    /** The head's size in the vat at a share of the run: 1.0 to 0.6, eased in and out. */
    static float growth(float share) {
        float s = Math.max(0, Math.min(1, share));
        return 1 - (1 - com.coolfreeze23.headinajar.form.Downsizing.RATIO) * s * s * (3 - 2 * s);
    }

    /**
     * For {@link JarRenderer#render}: a player whose jar stands in a Downsizing Tank being run on them draws their head
     * at the run's size; anyone else, 1.
     */
    public static float growth(Player player) {
        Level level = player.level();
        if (!(level.getBlockEntity(player.blockPosition()) instanceof DownsizingTank t) || !player.getUUID().equals(t.shownOccupant())) return 1;
        return growth(t.runShare(MachineAnimations.now(t)));
    }

    // --- the renderer --------------------------------------------------------------------------------------------

    static class Renderer extends MachineRenderers.Base<DownsizingTank> {
        Renderer() {
            // the vat and the head unit fill the cell's two blocks; the swollen sponge reaches 32 px
            super("downsizing_tank", -8, 0, -8, 8, 33, 8);
        }

        @Override
        protected boolean awake(DownsizingTank t, double now) {
            return DownsizingTankClient.awake(t, now);
        }

        @Override
        protected boolean still(DownsizingTank t) {
            return !DownsizingTankClient.awake(t, MachineAnimations.now(t));
        }

        /** The wet sponge waiting in the tray: swollen, 2 px up (the wet clip's pose). */
        @Override
        protected void heldPose(DownsizingTank t, MachineRenderers.Model<DownsizingTank> model) {
            if (t.sponge() == DownsizingTank.SPONGE_WET) hold(model.bone("sponge"), 0, 2, 0);
        }

        @Override
        protected int hiddenCubes(DownsizingTank t, GeoBone bone) {
            return t.sponge() == DownsizingTank.SPONGE_NONE && bone.getName().equals("sponge") ? SPONGE_CUBES : 0;
        }

        /** The head in its jar on the vat's grate, shrinking with the run; a player in the vat is drawn by their own jar. */
        @Override
        protected void contents(DownsizingTank t, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
            if (t.shownHead().isEmpty() || t.getLevel() == null) return;
            HeadInfo info = t.shownInfo();
            if (info.type() == null) return;
            double now = MachineAnimations.now(t);
            float age = t.getLevel().getGameTime() + partial;
            pose.pushPose();
            pose.translate(0, DownsizingTank.FLOOR / 16, 0);
            float was = JarredHeadRenderer.headGrowth;
            JarredHeadRenderer.headGrowth = t.shownDone() ? 1 : growth(t.runShare(now));
            try {
                JarredHeadRenderer.drawJar(info.type(), info.villagerData(), info.size(), info.jar(), pose, buffers, light, age, 0, 0, 1,
                        JarredHeadRenderer.Extra.ripple(t.kit().advancing() ? 0.35f : 0));
            } finally {
                JarredHeadRenderer.headGrowth = was;
                pose.popPose();
            }
        }
    }
}
