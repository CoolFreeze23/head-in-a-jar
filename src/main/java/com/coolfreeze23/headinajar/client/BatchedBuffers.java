package com.coolfreeze23.headinajar.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Batch each machine's solid jar parts by render type before drawing any glass.
 * Keep saline and glass in their original batches and order. Sorting them across jars makes the glass look cloudy.
 * Use one instance per render thread and {@link #flush} after each machine.
 */
public final class BatchedBuffers implements MultiBufferSource {
    /** Solid parts, one recorder per render type. */
    private final Map<RenderType, Recorder> byType = new LinkedHashMap<>();
    /** Each consecutive run of the same sorted type gets its own recorder. */
    private final List<RenderType> seeTypes = new ArrayList<>();
    private final List<Recorder> seeThrough = new ArrayList<>();
    private int seeUsed;
    /** An intervening solid request also breaks a run of sorted vertices. */
    private RenderType lastAsked;

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        RenderType before = lastAsked;
        lastAsked = type;
        if (!type.sortOnUpload()) return byType.computeIfAbsent(type, t -> new Recorder());
        if (type == before && seeUsed > 0) return seeThrough.get(seeUsed - 1);
        if (seeUsed == seeThrough.size()) {
            seeThrough.add(new Recorder());
            seeTypes.add(type);
        } else {
            seeTypes.set(seeUsed, type);
        }
        Recorder r = seeThrough.get(seeUsed++);
        r.n = 0;
        return r;
    }

    /** Replay solids first, then the ordered translucent batches. Reuse recorders for the next machine. */
    void flush(MultiBufferSource out) {
        for (Map.Entry<RenderType, Recorder> e : byType.entrySet()) {
            if (e.getValue().n > 0) e.getValue().replay(out.getBuffer(e.getKey()));
        }
        for (int k = 0; k < seeUsed; k++) {
            if (seeThrough.get(k).n > 0) seeThrough.get(k).replay(out.getBuffer(seeTypes.get(k)));
        }
        seeUsed = 0;
        lastAsked = null;
        // a recorder per type is kept for the next machine; a long session's skins are let go now and then
        if (byType.size() > 48) byType.clear();
        else for (Recorder r : byType.values()) r.n = 0;
    }

    /** One render type's vertices, as written (position, colour, uv, overlay, light, normal). */
    private static final class Recorder implements VertexConsumer {
        private static final int F = 8, I = 3;
        float[] f = new float[F * 256];
        int[] i = new int[I * 256];
        int n;

        private void grow() {
            if ((n + 1) * F > f.length) {
                f = Arrays.copyOf(f, f.length * 2);
                i = Arrays.copyOf(i, i.length * 2);
            }
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            grow();
            int a = n * F, b = n * I;
            f[a] = x; f[a + 1] = y; f[a + 2] = z; f[a + 3] = u; f[a + 4] = v; f[a + 5] = nx; f[a + 6] = ny; f[a + 7] = nz;
            i[b] = color; i[b + 1] = overlay; i[b + 2] = light;
            n++;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            addVertex(x, y, z, -1, 0, 0, OverlayTexture.NO_OVERLAY, 0, 0, 1, 0);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            i[(n - 1) * I] = FastColor.ARGB32.color(alpha, red, green, blue);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            int a = (n - 1) * F;
            f[a + 3] = u; f[a + 4] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            i[(n - 1) * I + 1] = (u & 0xFFFF) | (v & 0xFFFF) << 16;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            i[(n - 1) * I + 2] = (u & 0xFFFF) | (v & 0xFFFF) << 16;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            int a = (n - 1) * F;
            f[a + 5] = x; f[a + 6] = y; f[a + 7] = z;
            return this;
        }

        void replay(VertexConsumer out) {
            for (int k = 0; k < n; k++) {
                int a = k * F, b = k * I;
                out.addVertex(f[a], f[a + 1], f[a + 2], i[b], f[a + 3], f[a + 4], i[b + 1], i[b + 2], f[a + 5], f[a + 6], f[a + 7]);
            }
        }
    }
}
