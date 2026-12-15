package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.PowerBlockEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;

import java.util.List;

/** Smoke-only checks against the real quad baker and, optionally, a visible Signal Jammer. */
public final class RestBakeProbe {
    private RestBakeProbe() {}

    public static String run(Minecraft mc, String[] parts) {
        if (parts.length == 1) {
            var up = face(1);
            var down = face(-1);
            var crossing = face(0);
            boolean pass = up.upper().isEmpty() && oneFace(up.lower(), 1, 1)
                    && down.lower().isEmpty() && oneFace(down.upper(), 0, 0)
                    && oneFace(crossing.lower(), 0.75f, 1) && oneFace(crossing.upper(), 0, 0.25f);
            return result(pass) + "seam lower/upper counts: up=" + counts(up) + " down=" + counts(down)
                    + " crossing=" + counts(crossing);
        }
        String[] args = parts[1].trim().split(" +");
        var pos = new BlockPos(Integer.parseInt(args[0]), Integer.parseInt(args[1]), Integer.parseInt(args[2]));
        if (!(mc.level.getBlockEntity(pos) instanceof PowerBlockEntities.Station jammer) || jammer.mast())
            return result(false) + "no Signal Jammer at " + pos;
        var bake = jammer.kit().restBake instanceof RestBake.Baked b ? b : null;
        float height = bake == null ? 0 : extent(bake.lower(), true) * 16;
        boolean shown = bake != null && bake.shown(RestBake.frame());
        boolean forced = (MachineRenderers.debugOff & 64) != 0;
        boolean pass = switch (args[3]) {
            case "idle" -> !forced && jammer.speed == 0 && shown && bake.upper().isEmpty() && height > 16;
            case "active" -> !forced && jammer.speed > 0 && bake == null;
            case "drawn" -> forced && jammer.speed == 0 && bake == null;
            default -> false;
        };
        return result(pass) + args[3] + " speed=" + jammer.speed + " shown=" + shown
                + " lower/upper=" + (bake == null ? "none" : counts(bake)) + " lowerHeight=" + height;
    }

    private static String result(boolean pass) {
        return pass ? "restprobe PASS " : "restprobe FAIL ";
    }

    private static String counts(RestBake.Baked b) {
        return b.lower().size() + "/" + b.upper().size();
    }

    private static boolean oneFace(List<BakedQuad> quads, float low, float high) {
        return quads.size() == 1 && extent(quads, false) == low && extent(quads, true) == high;
    }

    private static float extent(List<BakedQuad> quads, boolean max) {
        float value = max ? Float.NEGATIVE_INFINITY : Float.POSITIVE_INFINITY;
        for (BakedQuad quad : quads) {
            int[] v = quad.getVertices();
            for (int i = 1; i < v.length; i += v.length / 4) {
                float y = Float.intBitsToFloat(v[i]);
                value = max ? Math.max(value, y) : Math.min(value, y);
            }
        }
        return value;
    }

    /** A horizontal quad right on the seam or a vertical quad crossing it from 12 to 20 px. */
    private static RestBake.Baked face(int normalY) {
        var capture = new RestBake.Capture();
        for (int i = 0; i < 4; i++) {
            float u = i < 2 ? 0 : 1, v = i == 1 || i == 2 ? 1 : 0;
            float y = normalY == 0 ? 0.75f + v / 2 : 1;
            float z = normalY == 0 ? 0 : normalY > 0 ? v : 1 - v;
            capture.addVertex(u, y, z, -1, u, v, 0, 0, 0, normalY, normalY == 0 ? -1 : 0);
        }
        return capture.bake(AtlasConsumer.sprite(HeadInAJar.id("block/machine/signal_jammer")), 0, 0, true);
    }
}
