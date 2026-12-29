package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/**
 * Explains why a key has no effect in the current form. Sneak on a flying host descends before dismounting, as
 * handled by {@link com.coolfreeze23.headinajar.host.FlierSeat}.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class KeyAnswers {
    public static final String SWAP_BODY = "swap.body", DRIVE_BODY = "drive.body";

    static {
        Refusals.allowFromClient(SWAP_BODY, Refusals.Cue.PLAIN);
        Refusals.allowFromClient(DRIVE_BODY, Refusals.Cue.PLAIN);
    }

    private KeyAnswers() {
    }

    @SubscribeEvent
    public static void dismount(EntityMountEvent event) {
        com.coolfreeze23.headinajar.host.FlierSeat.dismount(event);
    }
}
