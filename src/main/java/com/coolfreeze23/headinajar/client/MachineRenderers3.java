package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.ChargingDockBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.cache.object.GeoBone;

/** The third batch's renderers on the kit ({@link MachineRenderers.Base}). */
public final class MachineRenderers3 {
    private MachineRenderers3() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.DOCK_BE.get(), c -> new Dock());
        event.registerBlockEntityRenderer(ModRegistry.TESLA_BE.get(), c -> new Tesla());
        event.registerBlockEntityRenderer(ModRegistry.RIG_BE.get(), c -> new Rig());
        event.registerBlockEntityRenderer(ModRegistry.SEQUENCER_BE.get(), c -> new Sequencer());
        event.registerBlockEntityRenderer(ModRegistry.ARRAY_BE.get(), c -> new Array());
        event.registerBlockEntityRenderer(ModRegistry.MOUNT_BE.get(), c -> new Mount());
    }

    /** The gene categories' colours (the Splicer's spools, the Rig's globe). */
    static final int[] CATEGORY = {0x5FA8D3, 0x8E9BA6, 0xB48AD8, 0xD9534F, 0x7CB342, 0xE8B931, 0x9C3FB0};

    /** The Rig's lit globe tinted by the loaded serum's category (on the machine's top cell, where the globe is). */
    public static void colors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> {
            if (tint != 0) return -1;
            int serum = state.hasProperty(com.coolfreeze23.headinajar.block.InjectionRigBlock.SERUM) ? state.getValue(com.coolfreeze23.headinajar.block.InjectionRigBlock.SERUM)
                    : state.getValue(com.coolfreeze23.headinajar.machine.MachineTopBlock.SALINE);
            return serum <= 0 ? -1 : CATEGORY[Math.min(CATEGORY.length, serum) - 1];
        }, ModRegistry.INJECTION_RIG.get(), ModRegistry.MACHINE_TOP.get());
    }

    // --- Charging Dock -----------------------------------------------------------------------------------------

    static class Dock extends MachineRenderers.Base<ChargingDockBlock.Entity> {
        Dock() {
            super("charging_dock", -8, 0, -8, 8, 32, 8);
        }

        @Override
        protected boolean awake(ChargingDockBlock.Entity dock, double now) {
            return MachineAnimations3.awake(dock, now);
        }

        /** The dial's needle: the occupant's charge, E (0) to F (180) through the top. */
        @Override
        protected void pose(ChargingDockBlock.Entity dock, MachineRenderers.Model<ChargingDockBlock.Entity> model, float partial) {
            GeoBone needle = model.bone("needle");
            if (needle == null) return;
            float angle = Mth.lerp(partial, dock.needlePrev, dock.needle);
            needle.setRotZ(needle.getInitialSnapshot().getRotZ() + (float) Math.toRadians(angle));
        }
    }

    // --- Tesla Node ----------------------------------------------------------------------------------------------

    static class Tesla extends MachineRenderers.Base<com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode> {
        Tesla() {
            // the ring's corners pass the block by a pixel as it spins; the ball rides its rim
            super("tesla_node", -9.1, 0, -9.1, 9.1, 33.5, 9.1);
        }

        @Override
        protected boolean awake(com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode node, double now) {
            return MachineAnimations3.awake(node, now);
        }

        /** The big shape is a bone: drawn as far as a linked pair is seen. */
        @Override
        public int getViewDistance() {
            return 96;
        }

        @Override
        public boolean shouldRenderOffScreen(com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode node) {
            return true;
        }

        /**
         * The ring spins; the ball rides it but keeps its aim (its yaw is the aim less the spin), a spring toward the
         * partner, swept round on a perk and shaking its head on a refusal.
         */
        @Override
        protected void pose(com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode node, MachineRenderers.Model<com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode> model,
                            float partial) {
            GeoBone torus = model.bone("torus"), pointer = model.bone("pointer");
            if (torus == null || pointer == null) return;
            float spin = Mth.lerp(partial, node.spinPrev, node.spin);
            float aim = Mth.rotLerp(partial, node.aimPrev, node.aim) - node.turn();
            double now = MachineAnimations.now(node);
            double perk = node.kit().since(com.coolfreeze23.headinajar.machine.MachineKit.EV_OWN, now);
            if (perk >= 6 && perk < 32) aim += (float) (100 * Math.sin(2 * Math.PI * (perk - 6) / 26));
            double r = node.kit().since(com.coolfreeze23.headinajar.machine.MachineKit.EV_REFUSE, now);
            if (r >= 0 && r < 12) aim += (float) (40 * Math.sin(2 * Math.PI * r / 6) * (1 - r / 12));
            torus.setRotY(torus.getInitialSnapshot().getRotY() + (float) Math.toRadians(spin));
            pointer.setRotY(pointer.getInitialSnapshot().getRotY() + (float) Math.toRadians(aim - spin));
            // each pulse of a send kicks the ring (and the ball on it) up a pixel
            if (pulse(node, partial) > 0) torus.setPosY(torus.getPosY() + 1);
            node.torusY = torus.getPosY();
        }

        /** Ticks of a pulse ({@value #PULSE} long, one a second, on the server's arc tick) while this node sends or is sent to; 0 none. */
        private static final int PULSE = 4;

        static float pulse(com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode node, float partial) {
            var level = node.getLevel();
            if (level == null || com.coolfreeze23.headinajar.client.fx.Comfort.photosensitive()) return 0;
            boolean live = node.sending();
            if (!live && node.source() != null && level.getBlockEntity(node.source()) instanceof com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode s) live = s.sending();
            if (!live) return 0;
            float t = (level.getGameTime() % 20) + partial;
            return t < PULSE ? PULSE - t : 0;
        }

        /** The send made to read from ten blocks: the ball lit on each pulse (the arc between the balls is the effect kit's, {@code BlockBeams}). */
        @Override
        public void render(com.coolfreeze23.headinajar.block.PowerBlockEntities.TeslaNode node, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
                           net.minecraft.client.renderer.MultiBufferSource buffers, int light, int overlay) {
            super.render(node, partial, pose, buffers, light, overlay);
            float p = pulse(node, partial);
            if (p <= 0 || MachineRenderers.shadowPass() || (MachineRenderers.debugOff & 2) != 0) return;
            float k = p / PULSE;
            var buffer = buffers.getBuffer(net.minecraft.client.renderer.RenderType.lightning());
            var base = node.getBlockPos();
            net.minecraft.world.phys.Vec3 from = node.arcStart(partial).subtract(base.getX(), base.getY(), base.getZ());
            // the ball: a glow just round it (7 x 7 x 7 px about its centre, 2 px in from the arc's start)
            float theta = (float) Math.toRadians(Mth.rotLerp(partial, node.aimPrev, node.aim));
            double cx = 0.5 + 5 / 16.0 * Math.sin(theta), cz = 0.5 + 5 / 16.0 * Math.cos(theta);
            pose.pushPose();
            pose.translate(cx, from.y, cz);
            pose.mulPose(com.mojang.math.Axis.YP.rotation(theta));
            glowBox(buffer, pose.last().pose(), 3.6f / 16, 0.55f, 0.75f, 1f, 0.55f * k);
            pose.popPose();
        }

        private static void glowBox(com.mojang.blaze3d.vertex.VertexConsumer b, org.joml.Matrix4f m, float h, float red, float green, float blue, float alpha) {
            float y0 = -h, y1 = h;
            var v = new net.minecraft.world.phys.Vec3[8];
            for (int i = 0; i < 8; i++) v[i] = new net.minecraft.world.phys.Vec3((i & 1) == 0 ? -h : h, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? -h : h);
            int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 2, 6, 4}, {1, 5, 7, 3}, {0, 4, 5, 1}, {2, 3, 7, 6}};
            for (int[] f : faces) quad(b, m, v[f[0]], v[f[1]], v[f[2]], v[f[3]], red, green, blue, alpha);
        }

        private static void quad(com.mojang.blaze3d.vertex.VertexConsumer b, org.joml.Matrix4f m, net.minecraft.world.phys.Vec3 p0, net.minecraft.world.phys.Vec3 p1,
                                 net.minecraft.world.phys.Vec3 p2, net.minecraft.world.phys.Vec3 p3, float red, float green, float blue, float alpha) {
            for (var p : new net.minecraft.world.phys.Vec3[]{p0, p1, p2, p3, p3, p2, p1, p0}) {
                b.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(red, green, blue, alpha);
            }
        }
    }

    // --- Injection Rig -------------------------------------------------------------------------------------------

    static class Rig extends MachineRenderers.Base<com.coolfreeze23.headinajar.block.LabMachines.InjectionRig> {
        private static final double RECOIL = 18, SHUDDER = 8;

        Rig() {
            // the arm swings the syringe round the globe, the needle reaching 14 px past the front
            super("injection_rig", -23, 0, -23, 23, 35, 23);
        }

        @Override
        protected boolean awake(com.coolfreeze23.headinajar.block.LabMachines.InjectionRig rig, double now) {
            return MachineAnimations3.awake(rig, now);
        }

        /** The cassette on its ledge while loaded. */
        @Override
        protected void contents(com.coolfreeze23.headinajar.block.LabMachines.InjectionRig rig, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, float partial) {
            if (rig.loaded()) item(pose, buffers, light, rig, new net.minecraft.world.item.ItemStack(ModRegistry.SERUM_CASSETTE.get()), 2.5, 5, -5.5, 0.25f, 0, 0);
        }

        /** The arm's swing (code): out to the patient's bearing, the result's answer, home; a cancel eases it home. */
        @Override
        protected void pose(com.coolfreeze23.headinajar.block.LabMachines.InjectionRig rig, MachineRenderers.Model<com.coolfreeze23.headinajar.block.LabMachines.InjectionRig> model, float partial) {
            GeoBone arm = model.bone("nozzle_arm");
            if (arm == null) return;
            double now = MachineAnimations.now(rig);
            double t = MachineAnimations3.shot(rig, now);
            double yaw = 0;
            if (t >= 0 && t < 47) yaw = armYaw(t, aim(rig), MachineAnimations3.cancelledAt(rig, now), MachineAnimations3.result(rig, now));
            // Blockbench's sense (+ swings the syringe from the holster toward the front); the geometry's y is negated
            arm.setRotY(arm.getInitialSnapshot().getRotY() - (float) Math.toRadians(yaw));
        }

        /** The patient's bearing in the machine's frame: 0 the holster side (+X), 90 straight out of the front, 180 its left; 30-180. */
        private static double aim(com.coolfreeze23.headinajar.block.LabMachines.InjectionRig rig) {
            var level = rig.getLevel();
            net.minecraft.world.entity.Entity patient = level == null || rig.patientId() < 0 ? null : level.getEntity(rig.patientId());
            if (patient == null) return 90;
            var c = rig.getBlockPos().getCenter();
            var d = new net.minecraft.world.phys.Vec3(patient.getX() - c.x, 0, patient.getZ() - c.z);
            // into the machine's own frame (the inverse of its turn)
            float turn = switch (MachineRenderers.Base.facing(rig)) {
                case SOUTH -> 180;
                case WEST -> 90;
                case EAST -> 270;
                default -> 0;
            };
            d = d.yRot((float) -Math.toRadians(turn));
            double a = Math.toDegrees(Math.atan2(-d.z, d.x));
            if (a < -90) a += 360;
            return Math.max(30, Math.min(180, a));
        }

        private static double eoQuad(double x) {
            x = Mth.clamp(x, 0, 1);
            return 1 - (1 - x) * (1 - x);
        }

        private static double eioSine(double x) {
            x = Mth.clamp(x, 0, 1);
            return -(Math.cos(Math.PI * x) - 1) / 2;
        }

        /** The model's schedule (rig_anim.arm_yaw): degrees at shot tick t for bearing phi. */
        static double armYaw(double t, double phi, double tc, int result) {
            if (!Double.isNaN(tc) && t >= tc) {
                double y0 = armYaw(tc, phi, Double.NaN, 0);
                return y0 * (1 - eioSine((t - tc - 2) / 8.0));
            }
            if (t < 7) return 0;
            if (t < 9) return -0.08 * phi * eoQuad((t - 7) / 2.0);
            if (t < 18) return -0.08 * phi + 1.12 * phi * eioSine((t - 9) / 9.0);
            if (t < 21) return 1.04 * phi - 0.04 * phi * eioSine((t - 18) / 3.0);
            if (t < 30) return phi;
            if (t < 34) {
                if (result == 1) return phi - RECOIL * (t < 32 ? eoQuad((t - 30) / 2.0) : 1);
                if (result == 2) return phi + SHUDDER * Math.sin(Math.PI * (t - 30) * 1.5) * (1 - (t - 30) / 4.0);
                return phi;
            }
            double start = result == 1 ? phi - RECOIL : phi;
            if (t < 41) return start - (start + 0.03 * phi) * eioSine((t - 34) / 7.0);
            if (t < 43) return -0.03 * phi * (1 - eioSine((t - 41) / 2.0));
            return 0;
        }
    }

    // --- DNA Sequencer -----------------------------------------------------------------------------------------

    static class Sequencer extends MachineRenderers.Base<com.coolfreeze23.headinajar.block.LabMachines.Sequencer> {
        /** The keys' colours, A C G T (the call plate takes the struck base's). */
        private static final int[] BASE_COLOUR = {0x6FBF4A, 0x3F9BE4, 0xF0A030, 0xE05050};

        Sequencer() {
            super("dna_sequencer", -8, 0, -9, 8, 35, 8);
        }

        @Override
        protected boolean awake(com.coolfreeze23.headinajar.block.LabMachines.Sequencer s, double now) {
            return MachineAnimations3.awake(s, now);
        }

        /** The DNA Fraction standing in the reader on top while loaded. */
        @Override
        protected void contents(com.coolfreeze23.headinajar.block.LabMachines.Sequencer s, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, float partial) {
            if (s.loaded()) item(pose, buffers, light, s, new net.minecraft.world.item.ItemStack(ModRegistry.DNA_FRACTION.get()), 2.5, 28, 2.5, 0.25f, 0, 0);
        }

        /** The receipt's length: a pixel per two calls rung, fed while the crank turns; gone once torn. */
        @Override
        protected void pose(com.coolfreeze23.headinajar.block.LabMachines.Sequencer s, MachineRenderers.Model<com.coolfreeze23.headinajar.block.LabMachines.Sequencer> model, float partial) {
            GeoBone receipt = model.bone("receipt");
            if (receipt == null) return;
            double now = MachineAnimations.now(s);
            int count = 0;
            double since = 99;
            double t = MachineAnimations3.tally(s, now);
            double end = MachineAnimations3.ending(s, now);
            if (end >= 6 + 2) {
                count = 0;
            } else if (t >= 0) {
                int slots = (int) Math.min(12, Math.floor(t / 7) + 1);
                int mask = s.kit().eventParam(com.coolfreeze23.headinajar.block.LabMachines.Sequencer.EV_TALLY);
                count = Integer.bitCount(mask & ((1 << slots) - 1));
                since = t - 7 * (slots - 1);
            } else if (s.kit().running() && s.beat >= 0) {
                count = s.beat + 1;
                since = now - s.beatAt;
            }
            receipt.setPosY(receipt.getInitialSnapshot().getOffsetY() + (float) receiptLength(count, since));
        }

        private static double receiptLength(int count, double since) {
            if (count <= 0) return 0;
            int base = (count - 1) / 2;
            if (count % 2 == 1) return base;
            double f = Mth.clamp((since - 3) / 5.0, 0, 1);
            return base + -(Math.cos(Math.PI * f) - 1) / 2;
        }

        /** The call flag: the plate tinted by the struck base; in a tally the banner shows for a wrong call. */
        @Override
        protected int hiddenCubes(com.coolfreeze23.headinajar.block.LabMachines.Sequencer s, GeoBone bone) {
            if (!bone.getName().equals("flag")) return 0;
            double t = MachineAnimations3.tally(s, MachineAnimations.now(s));
            if (t >= 0 && t < 96) {
                int slot = (int) Math.min(11, Math.floor(t / 7));
                boolean right = (s.kit().eventParam(com.coolfreeze23.headinajar.block.LabMachines.Sequencer.EV_TALLY) & (1 << slot)) != 0;
                return right ? 0b10 : 0b01;
            }
            return 0b10;
        }

        @Override
        protected int cubeTint(com.coolfreeze23.headinajar.block.LabMachines.Sequencer s, GeoBone bone) {
            if (!bone.getName().equals("flag")) return -1;
            double now = MachineAnimations.now(s);
            double t = MachineAnimations3.tally(s, now);
            int slot = t >= 0 ? (int) Math.min(11, Math.floor(t / 7)) : Math.max(0, s.beat);
            int base = s.shownBases()[slot] & 3;
            // a key struck in the screen: the plate takes the struck base
            if (t < 0 && MachineAnimations3.keyBeat(s, now) >= 0) base = s.kit().eventParam(com.coolfreeze23.headinajar.block.LabMachines.Sequencer.EV_BEAT) & 3;
            return BASE_COLOUR[base] & 0xFFFFFF;
        }
    }

    // --- Cerebral Array ---------------------------------------------------------------------------------------

    public static class Array extends MachineRenderers.Base<com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity> {
        private static final int AYE = 0x5DBB4A, NAY = 0xD9534F, BUFF = 0xE8DCC0;
        /**
         * 0.8.4, at true size: the seats' jar feet (px), x across from the viewer's left, the three raked rows front
         * first (art/machines/cerebral_array/array_geo.py: SEAT_X, H, ROW_Z).
         */
        static final float[] SEAT_X = {16, 0, -16}, ROW_Y = {2, 15, 29}, ROW_Z = {-16, 0, 16};
        /** The jar's lid top and half its width (px): where a seat's voting card lies. */
        static final float LID = 14.3f, LID_HALF = 7.15f;
        /** The Gallery bell's foot centre z (px) by bell (S, M): it stands back over the open centre bay. */
        static final float[] BELL_Z = {16, 17};

        Array() {
            // three blocks by three, to the urn's lid (58 px) and a Bell M's valve in the Gallery (62), which stands 8 px past the back
            super("cerebral_array", -24, 0, -24, 24, 64, 33);
        }

        /** 0.8.4: the heads at true size are the point of it: drawn as far as the machine is. */
        @Override
        protected double contentDistance() {
            return getViewDistance();
        }

        /** The bell (0 none, 1 S, 2 M) the head in this slot stands in, as this client draws it. */
        static int bell(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, int slot) {
            var stack = a.items().getStackInSlot(slot);
            if (stack.isEmpty() || stack.is(net.minecraft.world.item.Items.DRAGON_HEAD)) return 0;
            var info = a.headInfo(slot);
            return info.type() == null ? 0 : JarredHeadRenderer.bell(info.type(), info.size(), info.villagerData(), info.jar());
        }

        /** Where the jar's foot of the head in this slot stands (px): its seat, or for a bell in the Gallery, back over the centre bay. */
        static float[] seat(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, int slot) {
            float x = SEAT_X[slot % 3], y = ROW_Y[slot / 3], z = ROW_Z[slot / 3];
            int bell = slot == com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.GALLERY ? bell(a, slot) : 0;
            if (bell > 0) z = BELL_Z[Math.min(bell, BELL_Z.length) - 1];
            return new float[]{x, y, z};
        }

        @Override
        protected boolean awake(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, double now) {
            return MachineAnimations3.awake(a, now);
        }

        /**
         * While the board sits (fed, with a head in a seat) the gavel lifts and settles every 40 to 80 ticks, on the
         * machine's own clock (two Arrays are never in step); a vote or a refusal plays its clip instead.
         */
        @Override
        protected void pose(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, MachineRenderers.Model<com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity> model, float partial) {
            // 0.8.4: the Gallery's card lies on its bell's lid when a bell sits there (the bones are shared: set every frame)
            GeoBone card = model.bone("card_" + (com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.GALLERY + 1));
            if (card != null) {
                int bell = bell(a, com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.GALLERY);
                float dy = 0, dz = 0;
                if (bell > 0) {
                    int n = JarredHeadRenderer.BELLS[Math.min(bell, JarredHeadRenderer.BELLS.length) - 1];
                    dy = n + 6 - LID;
                    dz = (BELL_Z[Math.min(bell, BELL_Z.length) - 1] - (n + 6) / 2f) - (ROW_Z[2] - LID_HALF);
                }
                card.setPosY(card.getInitialSnapshot().getOffsetY() + dy);
                card.setPosZ(card.getInitialSnapshot().getOffsetZ() + dz);
            }
            GeoBone gavel = model.bone("gavel");
            if (gavel == null || a.getLevel() == null) return;
            double lift = MachineAnimations3.gavelLift(a, a.getLevel().getGameTime() + partial);
            if (lift >= 0) gavel.setRotZ(gavel.getInitialSnapshot().getRotZ() - (float) Math.toRadians(40 * lift));
        }

        /** Which seats vote aye: the ayes shuffled over the occupied seats, the same for every player (seeded by the vote). */
        private static boolean aye(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, int seat) {
            java.util.List<Integer> occupied = new java.util.ArrayList<>();
            for (int i = 0; i < com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.HEAD_SLOTS; i++) if (!a.items().getStackInSlot(i).isEmpty()) occupied.add(i);
            int ayes = MachineAnimations3.ayes(a);
            // 0.8.1, Seniority: a tie decided by the oldest member comes with its casting vote counted (one more than the
            // seats); its card votes the way the motion went, and the others split the tie between them
            int elder = elder(a, occupied);
            if (elder >= 0) {
                boolean carried = ayes > MachineAnimations3.nays(a);
                if (seat == elder) return carried;
                occupied.remove(Integer.valueOf(elder));
                ayes = carried ? ayes - 2 : ayes;
            }
            double at = MachineAnimations.now(a) - MachineAnimations3.vote(a, MachineAnimations.now(a));
            java.util.Collections.shuffle(occupied, new java.util.Random((long) at * 31 + a.getBlockPos().asLong()));
            int index = occupied.indexOf(seat);
            return index >= 0 && index < ayes;
        }

        /** The seat of the sniffer whose casting vote decided this tie (the first sniffer seated), or -1 for no casting vote. */
        private static int elder(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, java.util.List<Integer> occupied) {
            if (MachineAnimations3.ayes(a) + MachineAnimations3.nays(a) != occupied.size() + 1) return -1;
            for (int i : occupied) if (a.headInfo(i).type() == net.minecraft.world.entity.EntityType.SNIFFER) return i;
            return -1;
        }

        private static int seat(GeoBone bone) {
            String name = bone.getName();
            return name.startsWith("card_") ? name.charAt(5) - '1' : -1;
        }

        /**
         * An empty seat's card is not there, nor one inside a bell kept outside the Gallery (an Array from before 0.8.4);
         * a withdrawn seat's placard stands only while the bell sits in the Gallery and the seat is empty (bone
         * {@code withdrawn}: cubes 0-1 the left seat's placard and foot, 2-3 the right's).
         */
        @Override
        protected int hiddenCubes(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, GeoBone bone) {
            if (bone.getName().equals("withdrawn")) {
                int hide = 0;
                if (!a.withdrawn(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.WING_L) || !a.items().getStackInSlot(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.WING_L).isEmpty()) hide |= 0b0011;
                if (!a.withdrawn(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.WING_R) || !a.items().getStackInSlot(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.WING_R).isEmpty()) hide |= 0b1100;
                return hide;
            }
            int seat = seat(bone);
            if (seat < 0) return 0;
            if (a.items().getStackInSlot(seat).isEmpty()) return ~0;
            return seat != com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.GALLERY && bell(a, seat) > 0 ? ~0 : 0;
        }

        /** A card shows its vote from its rise until it is down again; buff otherwise. */
        @Override
        protected int cubeTint(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, GeoBone bone) {
            int seat = seat(bone);
            if (seat < 0) return -1;
            double t = MachineAnimations3.vote(a, MachineAnimations.now(a));
            // the oldest member's card turns last of all (after the ninth seat's)
            java.util.List<Integer> occupied = new java.util.ArrayList<>();
            for (int i = 0; i < com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.HEAD_SLOTS; i++) if (!a.items().getStackInSlot(i).isEmpty()) occupied.add(i);
            int turn = seat == elder(a, occupied) ? com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.HEAD_SLOTS + 1 : seat;
            if (t >= 14 + 3 * turn && t < 56) return aye(a, seat) ? AYE : NAY;
            return BUFF;
        }

        /**
         * 0.8.4: the heads at their true size, each in the jar it came in, standing in its seat; a head in an Overflow
         * Bell in the Gallery stands back over the open centre bay. Fed, they look about now and then; unfed, they sag.
         * An Array saved before 0.8.4 keeps every head where it was: a bell outside the Gallery is drawn in its own
         * seat (its glass runs into its neighbours'), and the heads in seats beside a Gallery bell stay drawn.
         */
        @Override
        protected void contents(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, float partial) {
            float age = a.getLevel() == null ? 0 : a.getLevel().getGameTime() + partial;
            // one staff badge for the whole Board, on the lowest rail
            StaffBadge.draw(pose, buffers, light, a.badge(), StaffBadge.ARRAY);
            // the nine jars handed on in a few batches, one per render type (BatchedBuffers), not one draw per part
            net.minecraft.client.renderer.MultiBufferSource level = buffers;
            if (BATCH) buffers = BATCHED;
            for (int i = 0; i < com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.HEAD_SLOTS; i++) {
                var stack = a.items().getStackInSlot(i);
                if (stack.isEmpty()) continue;
                float[] at = seat(a, i);
                if (stack.is(net.minecraft.world.item.Items.DRAGON_HEAD)) {
                    item(pose, buffers, light, a, stack, at[0], at[1] + 4, at[2], 1f, 0, 0);
                    continue;
                }
                var info = a.headInfo(i);
                if (info.type() == null) continue;
                // fed, a glance aside now and then (inside the glass); unfed, they sag
                float yaw = a.fed() && alive(a, i, age) == HeadFaces.ASIDE ? ((i & 1) == 0 ? 5 : -5) : 0;
                float pitch = a.fed() ? 0 : 10;
                pose.pushPose();
                pose.translate(at[0] / 16.0, at[1] / 16.0, at[2] / 16.0);
                JarredHeadRenderer.drawJar(info.type(), info.villagerData(), info.size(), info.jar(), pose, buffers, light, age, yaw, pitch, 1);
                pose.popPose();
            }
            if (BATCH) BATCHED.flush(level);
        }

        /** 0.8.4: the Board's jars in batches (false: each jar's parts handed on as drawn; for measuring both). */
        public static boolean BATCH = true;
        private static final BatchedBuffers BATCHED = new BatchedBuffers();

        /**
         * A fed head between votes: a blink (3 ticks) every 3 to 7 seconds and, one cycle in four, a glance aside for a
         * second; each seat on its own clock.
         */
        private static int alive(com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a, int seat, float age) {
            long seed = a.getBlockPos().asLong() * 31 + seat * 7919L;
            int period = 60 + (int) Math.floorMod(seed, 81L);
            long tick = (long) age + Math.floorMod(seed, 1000L);
            int t = (int) Math.floorMod(tick, (long) period);
            if (t < 3) return HeadFaces.SHUT;
            long cycle = Math.floorDiv(tick, (long) period);
            if (Math.floorMod(cycle * 13 + seat, 4L) == 0 && t >= period / 2 && t < period / 2 + 20) return HeadFaces.ASIDE;
            return HeadFaces.OPEN;
        }
    }

    // --- Employee Mount ---------------------------------------------------------------------------------------

    static class Mount extends MachineRenderers.Base<com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity> {
        Mount() {
            // 0.8.4: two blocks tall at true size; the stamp lifted to 34 px, the handset taken down in front of the desk
            super("employee_mount", -10, 0, -12, 10, 36, 9);
        }

        /** 0.8.4: the heads at true size are the point of it: drawn as far as the machine is. */
        @Override
        protected double contentDistance() {
            return getViewDistance();
        }

        @Override
        protected boolean awake(com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity m, double now) {
            return MachineAnimations3.awake(m, now);
        }

        /** The Life Support Jar's foot on the desk (px): the jar stands centred, 1 px forward of the block's centre. */
        static final float JAR_X = 0, JAR_Y = 6, JAR_Z = -1;

        /**
         * 0.8.4: the villager's head at its true size in the jar it came in, standing on the desk (the jar turns with
         * the head past a little turn, as a player's does); the day's emerald in the pay cup while paid.
         */
        @Override
        protected void contents(com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity m, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, float partial) {
            // the staff badge on the desk's edge
            StaffBadge.draw(pose, buffers, light, m.badge(), StaffBadge.MOUNT);
            if (m.head().isEmpty() || m.getLevel() == null) return;
            if (m.paid()) item(pose, buffers, light, m, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD), -5, 6, -9, 0.25f, 0, 0);
            var info = m.headInfo();
            if (info.type() == null) return;
            float age = m.getLevel().getGameTime() + partial;
            boolean paid = m.paid();
            long missed = m.daysMissed();
            // paid: a small glance now and then (inside the jar); unpaid: head down; three days or more, or a strike on
            // its site: turned to the wall, jar and all (a half turn, so the jar's square foot stays on the desk)
            float yaw = missed >= 3 && !paid || m.solidarity() ? 180 : (float) (5 * Math.sin(age * 0.02 + m.getBlockPos().asLong()));
            float pitch = paid ? 0 : 10;
            pose.pushPose();
            pose.translate(JAR_X / 16.0, JAR_Y / 16.0, JAR_Z / 16.0);
            JarredHeadRenderer.drawJar(info.type(), info.villagerData(), info.size(), info.jar(), pose, buffers, light, age, yaw, pitch, 1);
            pose.popPose();
        }
    }
}
