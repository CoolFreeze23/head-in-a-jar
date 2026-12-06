package com.coolfreeze23.headinajar.client.hostfit;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.staff.StaffFit;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 0.8.4, the host fittings: how the company fits a jar to one species' body, in place of the generic bayonet collar on
 * a neck offset. Client resources {@code assets/<ns>/host_fit/<species>.json} (written by the art's fit script,
 * art/entity/host_fit/fit_table.py, never by hand), keyed by their {@code entity} field. Bones are named as the staff
 * fit names them ({@link StaffFit.Bone}: a model field, or {@code root}, and a child path), every number in model px in
 * that bone's own space (y down, the front toward -z):
 * <ul>
 * <li>{@code hide}: parts hidden while it is a host, on top of the head part (a creature whose head is not called a
 * head: the nautilus's tentacles are its {@code body});</li>
 * <li>{@code seat}: the jar's base centre and turn, so the jar is drawn in that bone's frame and moves as it moves;</li>
 * <li>{@code collar}: {@code ring} (the bayonet ring, as before) or {@code none} (the fitting holds the jar itself);</li>
 * <li>{@code pieces}: our GeckoLib models (art/entity/host_fit/), each in a bone's frame, drawn by {@link HostFitLayer}.</li>
 * </ul>
 * And, all optional (0.8.4's Host Fit pass): in {@code seat}, {@code upright} (0 to 1, how much of its rest angle the
 * jar keeps as the bone tips: a nodding neck carries it without tipping it out; with {@code upright_within}, degrees, only
 * while the bone is turned less than that from rest, so a bat that turns over to roost carries its jar over with it)
 * and {@code scale} (the jar drawn smaller
 * on a small body; the seat is never stretched by the renderer's own scale); and {@code head: false}, the head part
 * left on (the fit hides only what {@code hide} names, a horse's skull but not its neck) when the fit's bones are found.
 * The seat is always rigid and at the jar's own size (the head in it is 1:1 on every body: neither the renderer's scale
 * nor the bone's animation stretches it), so a seat's {@code rigid} is accepted and changes nothing; {@code scale} below
 * 1 is read as 1.
 * <p>
 * Variants: a species may have more than one fit, each file naming its {@code variant}; the one marked
 * {@code "alternative": true} is drawn only when the player picks it ({@code Config.hostFitVariant}, client side, never
 * synced), the other is the default. A variant's placement is all in its own file: the host file's neck, which the
 * server seats the rider by, is the default fit's.
 * <p>
 * Sizes (0.8.4, Downsizing): a file saying {@code "size": "reduced"} is the fit a downsized head gets on that species
 * (a small body's small fitting, round the Reduced Jar's own foot; it carries no seat {@code scale}: the jar is small
 * because the head is). A downsized head on a species with no such file gets the default fit and a Reducer Bushing in
 * its socket ({@link HostFitLayer#bushing}). Which size a host's fit is chosen for is the head on it now
 * ({@link com.coolfreeze23.headinajar.form.Downsizing#headReduced}); an empty host gets the default.
 * A species with no file, or a model without the bones a file names (a model-replacing pack), is drawn as in 0.8.3:
 * the jar on the host file's neck with the ring. Nothing here is synced; the server still seats the jar at the neck.
 */
public final class HostFit {
    /**
     * One of a fit's models; {@code scale} (0.8.4, the ghasts' neck: built at our own 16 px to a block on a body drawn
     * 4.5x) and {@code motion} optional. {@code seat} (0.8.4, a piece saying {@code "seat": true}): drawn in the seat's
     * own frame, as the jar is (rigid, at the jar's own size, kept upright with it), its origin at the jar's base centre:
     * a socket built round the jar's foot in whole pixels whatever the renderer's scale; its {@code frame} is null.
     */
    public record Piece(ResourceLocation geo, ResourceLocation texture, StaffFit.Frame frame, Set<String> bones, float scale,
                        HostFitMotion.Spec motion, boolean seat) {
    }

    /**
     * A fit; {@code seatPiece} and {@code seatBone} (optional): the seat rides that piece's bone as drawn (-1, null: the seat's
     * own bone); {@code uprightWithin} (degrees, 180 when not given): {@code upright} holds only while the bone is turned less
     * than that from rest.
     */
    public record Fit(List<StaffFit.Bone> hide, StaffFit.Frame seat, boolean ring, List<Piece> pieces, boolean head,
                      float upright, float scale, int seatPiece, String seatBone, float uprightWithin) {
    }

    /**
     * Where a fitted host's jar was drawn: the seat's frame relative to the host's own origin (as its render began), and
     * the same frame as drawn (camera-relative), with when it was taken.
     */
    private static final class Seat {
        final Matrix4f rel = new Matrix4f(), abs = new Matrix4f();
        final Matrix3f relN = new Matrix3f(), absN = new Matrix3f();
        /** The way the seat faces (a yaw in degrees, as an entity's), for the head's turn inside the jar. */
        float yaw;
        /** The frame ({@link #frame}) it was drawn in. */
        long frame;
    }

    /**
     * Frames this client has drawn (counted as each begins). A seat not drawn this frame or the last is not used; counted
     * in frames, not time, so a frame after a stall still finds the seat drawn the frame before it.
     */
    static long frame;
    private static volatile Map<EntityType<?>, Fit> fits = Map.of();
    /** 0.8.4: the fits for a downsized head, by species (only the small bodies have one). */
    private static volatile Map<EntityType<?>, Fit> reducedFits = Map.of();
    /** A reduced fit's key in {@link #all}: this, then its variant's name ("" for the default). */
    static final String REDUCED = "reduced/";
    /** Every fit loaded: the default under "", the alternatives by their variant names, reduced ones under {@link #REDUCED}. */
    private static volatile Map<EntityType<?>, Map<String, Fit>> all = Map.of();
    private static final Int2ObjectMap<Seat> SEATS = new Int2ObjectOpenHashMap<>();
    /** The pose at the host's origin as its render began (set at Pre, read by the layer), and for which host. */
    private static final Matrix4f ORIGIN = new Matrix4f();
    private static final Matrix3f ORIGIN_N = new Matrix3f();
    private static int originFor = Integer.MIN_VALUE;

    private HostFit() {
    }

    /** The fit of a species for a full-size head, or null. */
    public static Fit of(EntityType<?> type) {
        return fits.get(type);
    }

    /** The fit of a species for a head of this size: a downsized head's small fitting where it has one, else the default. */
    public static Fit of(EntityType<?> type, boolean reduced) {
        if (reduced) {
            Fit small = reducedFits.get(type);
            if (small != null) return small;
        }
        return fits.get(type);
    }

    /** The fit this host wears now, for the head on it. */
    public static Fit of(Entity e) {
        return e == null ? null : of(e.getType(), com.coolfreeze23.headinajar.form.Downsizing.headReduced(e));
    }

    /** 0.8.4: whether this species has a small fitting for a downsized head (else a downsized head takes a Reducer Bushing). */
    public static boolean hasReduced(EntityType<?> type) {
        return reducedFits.containsKey(type);
    }

    /** Whether the head on this host sits in a Reducer Bushing: downsized, on a fitted body with no small fitting for it. */
    public static boolean bushed(Entity host) {
        return host != null && fits.containsKey(host.getType()) && !reducedFits.containsKey(host.getType())
                && com.coolfreeze23.headinajar.form.Downsizing.headReduced(host);
    }

    /** Whether this host's jar is held by its fitting (no bayonet ring round it). */
    public static boolean ringless(Entity host) {
        Fit fit = of(host);
        return fit != null && !fit.ring();
    }

    // --- hiding ---------------------------------------------------------------------------------------------------

    /** The parts of {@code model} this species' fit hides while it is a host (none when it has no fit or no such part). */
    public static List<ModelPart> hidden(EntityType<?> type, EntityModel<?> model) {
        return hidden(fits.get(type), model);
    }

    /** As above, for the fit this host wears now (its head's size). */
    public static List<ModelPart> hidden(Entity host, EntityModel<?> model) {
        return hidden(of(host), model);
    }

    private static List<ModelPart> hidden(Fit fit, EntityModel<?> model) {
        if (fit == null || fit.hide().isEmpty()) return List.of();
        List<ModelPart> out = new ArrayList<>();
        for (StaffFit.Bone b : fit.hide()) {
            ModelPart[] chain = StaffFit.chain(model, b);
            if (chain != null) out.add(chain[chain.length - 1]);
        }
        return out;
    }

    /**
     * Whether this species' fit leaves the head part on ({@code head: false}) on this model: only when every part it
     * hides instead is found there, so a model-replacing pack's horse still loses its head as in 0.8.3.
     */
    public static boolean keepsHead(EntityType<?> type, EntityModel<?> model) {
        return keepsHead(fits.get(type), model);
    }

    /** As above, for the fit this host wears now (its head's size). */
    public static boolean keepsHead(Entity host, EntityModel<?> model) {
        return keepsHead(of(host), model);
    }

    private static boolean keepsHead(Fit fit, EntityModel<?> model) {
        if (fit == null || fit.head()) return false;
        if (fit.seat() != null && StaffFit.chain(model, fit.seat().bone()) == null) return false;
        for (StaffFit.Bone b : fit.hide()) if (StaffFit.chain(model, b) == null) return false;
        return true;
    }

    // --- the seat -------------------------------------------------------------------------------------------------

    /** A host's render begins: its pose is at the host's own origin. */
    static void origin(Entity host, PoseStack pose) {
        ORIGIN.set(pose.last().pose());
        ORIGIN_N.set(pose.last().normal());
        originFor = host.getId();
    }

    /** The layer is at the seat's frame (y up, the jar's front toward -Z): kept for the jar drawn after it. */
    static void seated(Entity host, PoseStack pose) {
        if (originFor != host.getId()) return;
        Seat s = SEATS.computeIfAbsent(host.getId(), id -> new Seat());
        s.abs.set(pose.last().pose());
        s.absN.set(pose.last().normal());
        s.rel.set(ORIGIN).invert().mul(s.abs);
        s.relN.set(ORIGIN_N).invert().mul(s.absN);
        org.joml.Vector3f front = s.rel.transformDirection(new org.joml.Vector3f(0, 0, -1));
        s.yaw = (float) Math.toDegrees(Math.atan2(-front.x, front.z));
        s.frame = frame;
    }

    /**
     * Moves {@code pose}, which is at {@code from}'s place this frame (a jar riding the host, drawn from its own render),
     * to the host's seat as last drawn, its base at the origin and its front toward -Z. False (the pose untouched) when
     * the host has no fresh seat: the caller places the jar as before.
     */
    public static boolean toSeat(PoseStack pose, Entity host, Entity from, float pt) {
        Seat s = fresh(host);
        if (s == null) return false;
        Vec3 d = host.getPosition(pt).subtract(from.getPosition(pt));
        pose.translate(d.x, d.y, d.z);
        pose.last().pose().mul(s.rel);
        pose.last().normal().mul(s.relN);
        return true;
    }

    /** Sets {@code pose} to the host's seat as drawn this frame (for what is drawn within the host's own render). */
    public static boolean atSeat(PoseStack pose, Entity host) {
        Seat s = fresh(host);
        if (s == null || originFor != host.getId()) return false;
        pose.last().pose().set(s.abs);
        pose.last().normal().set(s.absN);
        return true;
    }

    /** The way a fitted host's seat faces (degrees, as an entity's yaw), or {@code otherwise} without a fresh seat. */
    public static float seatYaw(Entity host, float otherwise) {
        Seat s = fresh(host);
        return s == null ? otherwise : s.yaw;
    }

    private static Seat fresh(Entity host) {
        if (host == null || !fits.containsKey(host.getType()) && !reducedFits.containsKey(host.getType())) return null;
        Seat s = SEATS.get(host.getId());
        return s == null || frame - s.frame > 1 ? null : s;
    }

    /** Forgets every seat (leaving a world). */
    public static void forget() {
        SEATS.clear();
        HostFitMotion.forget();
        originFor = Integer.MIN_VALUE;
    }

    // --- loading --------------------------------------------------------------------------------------------------

    static Fit parse(JsonObject o) {
        List<StaffFit.Bone> hide = new ArrayList<>();
        if (o.get("hide") instanceof JsonArray a) for (JsonElement e : a) hide.add(bone(e.getAsJsonObject()));
        StaffFit.Frame seat = o.get("seat") instanceof JsonObject s ? frame(s) : null;
        boolean ring = !"none".equals(o.has("collar") ? o.get("collar").getAsString() : "ring");
        List<Piece> pieces = new ArrayList<>();
        if (o.get("pieces") instanceof JsonArray a) {
            for (JsonElement e : a) {
                JsonObject p = e.getAsJsonObject();
                String geo = p.get("geo").getAsString(), tex = p.get("texture").getAsString();
                Set<String> bones = null;
                if (p.get("bones") instanceof JsonArray b) {
                    bones = new java.util.HashSet<>();
                    for (JsonElement n : b) bones.add(n.getAsString());
                }
                boolean atSeat = p.has("seat") && p.get("seat").getAsBoolean();
                float size = p.has("scale") ? p.get("scale").getAsFloat() : 1;
                HostFitMotion.Spec motion = p.get("motion") instanceof JsonObject m ? HostFitMotion.parse(m) : null;
                pieces.add(new Piece(id(geo, "geo/entity/host_fit/", ".geo.json"), id(tex, "textures/entity/host_fit/", ".png"),
                        atSeat ? null : frame(p), bones, size > 0 ? size : 1, motion, atSeat));
            }
        }
        JsonObject so = o.get("seat") instanceof JsonObject s ? s : new JsonObject();
        float upright = so.has("upright") ? so.get("upright").getAsFloat() : 0;
        float scale = so.has("scale") ? so.get("scale").getAsFloat() : 1;
        boolean head = !o.has("head") || o.get("head").getAsBoolean();
        int seatPiece = so.has("piece") && so.has("geo_bone") ? so.get("piece").getAsInt() : -1;
        String seatBone = seatPiece >= 0 && seatPiece < pieces.size() ? so.get("geo_bone").getAsString() : null;
        return new Fit(List.copyOf(hide), seat, ring, List.copyOf(pieces), head, Math.max(0, Math.min(1, upright)), Math.max(1, scale),
                seatBone == null ? -1 : seatPiece, seatBone, so.has("upright_within") ? so.get("upright_within").getAsFloat() : 180);
    }

    private static ResourceLocation id(String name, String folder, String ext) {
        ResourceLocation r = name.contains(":") ? ResourceLocation.parse(name) : HeadInAJar.id(name);
        return ResourceLocation.fromNamespaceAndPath(r.getNamespace(), folder + r.getPath() + ext);
    }

    private static StaffFit.Bone bone(JsonObject b) {
        return new StaffFit.Bone(b.get("field").getAsString(), b.has("path") ? b.get("path").getAsString() : "");
    }

    private static StaffFit.Frame frame(JsonObject o) {
        return new StaffFit.Frame(bone(o.getAsJsonObject("bone")), vec(o.get("at")), vec(o.get("rot")));
    }

    private static float[] vec(JsonElement e) {
        float[] v = new float[3];
        if (e instanceof JsonArray a) for (int i = 0; i < 3 && i < a.size(); i++) v[i] = a.get(i).getAsFloat();
        return v;
    }

    /** Picks each species' fit again: its variant as the player has chosen it, else its default (on load and on a config change). */
    public static void choose() {
        Map<EntityType<?>, Fit> out = new HashMap<>(), small = new HashMap<>();
        for (Map.Entry<EntityType<?>, Map<String, Fit>> e : all.entrySet()) {
            String want = com.coolfreeze23.headinajar.Config.hostFitVariant(BuiltInRegistries.ENTITY_TYPE.getKey(e.getKey()).getPath());
            Fit fit = want == null ? null : e.getValue().get(want);
            if (fit == null) fit = e.getValue().get("");
            if (fit != null) out.put(e.getKey(), fit);
            // the same choice of variant for a downsized head (the nautilus's mouth or shell, small)
            Fit reduced = want == null ? null : e.getValue().get(REDUCED + want);
            if (reduced == null) reduced = e.getValue().get(REDUCED);
            if (reduced != null) small.put(e.getKey(), reduced);
        }
        fits = Map.copyOf(out);
        reducedFits = Map.copyOf(small);
    }

    public static final class Loader extends SimplePreparableReloadListener<Map<EntityType<?>, Map<String, Fit>>> {
        @Override
        protected Map<EntityType<?>, Map<String, Fit>> prepare(ResourceManager manager, ProfilerFiller profiler) {
            Map<EntityType<?>, Map<String, Fit>> out = new HashMap<>();
            for (Map.Entry<ResourceLocation, Resource> file : manager.listResources("host_fit", id -> id.getPath().endsWith(".json")).entrySet()) {
                try (Reader reader = file.getValue().openAsReader()) {
                    JsonObject o = JsonParser.parseReader(reader).getAsJsonObject();
                    // a fit for a creature this game has not got (the supplier's, without the supplier) is skipped
                    var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(o.get("entity").getAsString()));
                    // a default fit under "" (whatever its variant's name), an alternative under its variant's name
                    String variant = o.has("alternative") && o.get("alternative").getAsBoolean() && o.has("variant") ? o.get("variant").getAsString() : "";
                    // 0.8.4: a downsized head's fit, beside the full-size ones
                    if (o.has("size") && "reduced".equals(o.get("size").getAsString())) variant = REDUCED + variant;
                    if (type.isPresent()) out.computeIfAbsent(type.get(), t -> new HashMap<>()).put(variant, parse(o));
                } catch (Exception e) {
                    HeadInAJar.LOGGER.warn("Host fit {}: {}", file.getKey(), e.toString());
                }
            }
            return out;
        }

        @Override
        protected void apply(Map<EntityType<?>, Map<String, Fit>> loaded, ResourceManager manager, ProfilerFiller profiler) {
            all = Map.copyOf(loaded);
            choose();
            SEATS.clear();
        }
    }

    /** For the harness and the notes: how many species have a fit. */
    public static int count() {
        return fits.size();
    }
}
