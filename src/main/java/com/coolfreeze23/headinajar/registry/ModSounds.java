package com.coolfreeze23.headinajar.registry;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Head Office's own sounds (files from tools/make_sounds.py and tools/snd/; sounds.json from tools/gen_data.py). */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, HeadInAJar.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BOOTH_CUT = sound("booth_cut");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOOTH_OOPSIE = sound("booth_oopsie");
    public static final DeferredHolder<SoundEvent, SoundEvent> LINK_LOST = sound("link_lost");
    public static final DeferredHolder<SoundEvent, SoundEvent> LINK_RESTORED = sound("link_restored");
    /** A mecha powering up ends on the company jingle: heard 48 blocks off, like the jingle. */
    public static final DeferredHolder<SoundEvent, SoundEvent> MECHA_BOOT = fixedSound("mecha_boot", 48);
    public static final DeferredHolder<SoundEvent, SoundEvent> GENE_SPLICE = sound("gene_splice");
    public static final DeferredHolder<SoundEvent, SoundEvent> GENE_MUTATION = sound("gene_mutation");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARRAY_MURMUR = sound("array_murmur");
    public static final DeferredHolder<SoundEvent, SoundEvent> STAFF_COMPLAIN = sound("staff_complain");
    /** 0.7.2: staff files a grievance (Form 66-G): a stamp and a sigh. */
    public static final DeferredHolder<SoundEvent, SoundEvent> STAFF_GRIEVANCE = sound("staff.grievance");
    /** The feedback family: one voice for "no", "done", "careful" and "get out". */
    public static final DeferredHolder<SoundEvent, SoundEvent> FEEDBACK_REFUSED = sound("feedback.refused");
    public static final DeferredHolder<SoundEvent, SoundEvent> FEEDBACK_DONE = sound("feedback.done");
    public static final DeferredHolder<SoundEvent, SoundEvent> FEEDBACK_WARNING = sound("feedback.warning");
    /** A world alarm is heard 48 blocks off; a personal one is sent to its player only. */
    public static final DeferredHolder<SoundEvent, SoundEvent> FEEDBACK_DANGER = fixedSound("feedback.danger", 48);
    /** A bare jar tapping what it can't take hold of. */
    public static final DeferredHolder<SoundEvent, SoundEvent> JAR_TINK = sound("jar.tink");
    /** A jar key with no module behind it: bubbles, and a layer of real water under them. */
    public static final DeferredHolder<SoundEvent, SoundEvent> JAR_GLUG = sound("jar.glug");
    public static final DeferredHolder<SoundEvent, SoundEvent> JAR_GLUG_TEXTURE = sound("jar.glug_texture");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(HeadInAJar.id(name)));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> fixedSound(String name, int range) {
        return SOUNDS.register(name, () -> SoundEvent.createFixedRangeEvent(HeadInAJar.id(name), range));
    }

    public static void register(IEventBus bus) {
        com.coolfreeze23.headinajar.block.ChairSounds.load();
        com.coolfreeze23.headinajar.block.DoloresVoice.load();
        com.coolfreeze23.headinajar.mecha.HopperSounds.load();
        com.coolfreeze23.headinajar.machine.MachineSounds.load();
        com.coolfreeze23.headinajar.fx.FxSounds.load();
        com.coolfreeze23.headinajar.mecha.ArmSounds.load();
        SOUNDS.register(bus);
    }

    private ModSounds() {
    }
}
