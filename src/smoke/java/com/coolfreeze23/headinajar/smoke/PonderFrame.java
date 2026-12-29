package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;

import java.util.List;

/** Smoke-only contact sheet. A seek and a rendered frame are distinct from a held-W input test. */
final class PonderFrame extends PonderUI {
    private PonderFrame(PonderScene scene) {
        super(List.of(scene));
    }

    static void stage(Minecraft mc, String command, List<String> report) {
        String[] fields = command.split(" ");
        var subject = HeadInAJar.id(fields[0]);
        var id = HeadInAJar.id(fields[1]);
        int step = Integer.parseInt(fields[2]);
        int hold = Integer.parseInt(fields[3]);
        var ui = fields[1].startsWith("item_") ? PonderUI.of(subject)
                : new PonderFrame(PonderIndex.getSceneAccess().compile(subject).stream()
                        .filter(s -> s.getId().equals(id)).findFirst()
                        .orElseThrow(() -> new java.util.NoSuchElementException("No chapter " + id + " for " + subject)));
        mc.setScreen(ui);
        var scene = ui.getActiveScene();
        if (!scene.getId().equals(id)) throw new IllegalStateException("Unexpected opening page " + scene.getId() + " expected " + id);
        for (int i = 0; i < 26; i++) ui.tick();
        int at = step == 0 ? 0 : scene.getKeyframeTime(step - 1);
        ui.seekToTime(Math.min(at + hold, scene.getTotalTime() - 1));
        report.add("PONDER SAMPLE " + id + " tick=" + scene.getCurrentTime() + "/" + scene.getTotalTime());
    }

    static void check(Minecraft mc, String name) {
        if (!(mc.screen instanceof PonderUI ui) || !ui.getActiveScene().getId().equals(HeadInAJar.id(name)))
            throw new IllegalStateException("Wrong screen before capturing " + name);
    }
}
