package com.coolfreeze23.headinajar.item;

import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.genetics.BloodType;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.genetics.Serum;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/** The genetics department's hand tools and the things they make. */
public final class GeneticsItems {
    private GeneticsItems() {
    }

    // --- samples ---------------------------------------------------------------------------------

    public static ItemStack sample(Item item, EntityType<?> species, int quality) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = new CompoundTag();
        tag.putString("Species", BuiltInRegistries.ENTITY_TYPE.getKey(species).toString());
        tag.putInt("Quality", quality);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        return stack;
    }

    public static EntityType<?> species(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        ResourceLocation id = ResourceLocation.tryParse(data.getUnsafe().getString("Species"));
        return id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    public static int quality(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.getUnsafe().getInt("Quality");
    }

    /** A Blood Sample or DNA Fraction: shows its creature and quality. */
    public static class SampleItem extends Item {
        public SampleItem(Properties properties) {
            super(properties);
        }

        @Override
        public Component getName(ItemStack stack) {
            EntityType<?> type = species(stack);
            return type == null ? super.getName(stack) : Component.translatable(getDescriptionId() + ".of", type.getDescription());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            EntityType<?> type = species(stack);
            if (type == null) return;
            tooltip.add(Component.translatable("item.headinajar.sample.quality", quality(stack)).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("blood.headinajar." + BloodType.of(type).name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_RED));
            List<Gene> genes = com.coolfreeze23.headinajar.genetics.Samples.genes(stack);
            if (genes.isEmpty()) {
                tooltip.add(Component.translatable(com.coolfreeze23.headinajar.genetics.Samples.nitwit(stack)
                        ? "item.headinajar.sample.nitwit" : "item.headinajar.sample.no_genes").withStyle(ChatFormatting.DARK_GRAY));
                return;
            }
            // which genes, by name, and how many auto-reads of samples this good take each of them to a Draft
            net.minecraft.network.chat.MutableComponent names = Component.empty();
            for (int i = 0; i < genes.size(); i++) {
                if (i > 0) names.append(", ");
                names.append(Component.translatable("gene.headinajar." + genes.get(i).id()));
            }
            tooltip.add(Component.translatable("item.headinajar.sample.carries", names).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("item.headinajar.sample.reads", readsToDraft(quality(stack), genes.size())).withStyle(ChatFormatting.DARK_GRAY));
        }

        /** Auto-reads at the Sequencer's own accuracy that take a gene from nothing to a Draft (30%). */
        public static int readsToDraft(int quality, int genes) {
            float gain = Genetics.readGain(Math.max(1, quality), com.coolfreeze23.headinajar.block.LabMachines.Sequencer.AUTO_ACCURACY, genes);
            return gain <= 0 ? 0 : (int) Math.ceil(30 / gain - 1e-4);
        }
    }

    // --- collecting --------------------------------------------------------------------------------

    /** A syringe or bloodless-collection tool: blood (or marrow, oil, ecto) from a living creature. */
    public static class SyringeItem extends Item {
        private final BloodType kind;
        private final int min, max;
        private final boolean harmless, bosses;

        /** {@code kind} WARM means a normal blood syringe (any non-bloodless type); MARROW, OIL, ECTO are the bloodless tools. */
        public SyringeItem(BloodType kind, int min, int max, boolean harmless, boolean bosses, Properties properties) {
            super(properties);
            this.kind = kind;
            this.min = min;
            this.max = max;
            this.harmless = harmless;
            this.bosses = bosses;
        }

        /** What it draws: WARM for blood, or the bloodless kind it is for. */
        public BloodType kind() {
            return kind;
        }

        /** Whether it gets through a thick hide (the Leviathan Needle, the bloodless tools). */
        public boolean bosses() {
            return bosses;
        }

        /**
         * Used on a block while sneaking: the game skips the block's own use then, so a sneaking draw from a placed
         * head or a station's head is handled here (the Living Library).
         */
        @Override
        public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
            if (context.getPlayer() == null || !context.getPlayer().isSecondaryUseActive()) return InteractionResult.PASS;
            var level = context.getLevel();
            var be = level.getBlockEntity(context.getClickedPos());
            if (be == null && level.getBlockState(context.getClickedPos()).getBlock() instanceof com.coolfreeze23.headinajar.machine.MachineTopBlock) {
                be = level.getBlockEntity(context.getClickedPos().below());
            }
            if (!(context.getPlayer() instanceof ServerPlayer player)) {
                // the client: a head or a station takes the click (the server answers), so the tool is not also used in the air
                return be instanceof com.coolfreeze23.headinajar.block.JarredHeadBlockEntity || be instanceof com.coolfreeze23.headinajar.block.HeadHolderBlock.Holder
                        || be instanceof com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
            ItemStack stack = context.getItemInHand();
            boolean done = false;
            if (be instanceof com.coolfreeze23.headinajar.block.JarredHeadBlockEntity head) done = com.coolfreeze23.headinajar.block.HeadDonor.plinth(player, stack, context.getHand(), head);
            else if (be instanceof com.coolfreeze23.headinajar.block.TurretPedestalBlockEntity t) done = com.coolfreeze23.headinajar.block.HeadDonor.station(player, stack, context.getHand(), t, t.head());
            else if (be instanceof com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity m) done = com.coolfreeze23.headinajar.block.HeadDonor.station(player, stack, context.getHand(), m, m.head());
            else if (be instanceof com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity s) done = com.coolfreeze23.headinajar.block.HeadDonor.station(player, stack, context.getHand(), s, s.head());
            else if (be instanceof com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity a) done = com.coolfreeze23.headinajar.block.HeadDonor.array(player, stack, context.getHand(), a);
            return done ? InteractionResult.CONSUME : InteractionResult.PASS;
        }

        /** Draws a sample from {@code target}. Returns the result to report. */
        public InteractionResult draw(ServerPlayer player, ItemStack stack, LivingEntity target, InteractionHand hand) {
            if (target instanceof Player) {
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "gene.syringe_player");
                return InteractionResult.FAIL;
            }
            BloodType blood = BloodType.of(target);
            boolean right = kind.draws(blood);
            if (!right) {
                // a bloodless tool on another bloodless kind names the one tool that creature takes
                Item takes = kind.bloodless && blood.bloodless ? toolFor(blood) : null;
                player.displayClientMessage(takes != null ? Component.translatable("message.headinajar.other_bloodless_tool", takes.getDescription())
                        : Component.translatable(blood.bloodless ? "message.headinajar.bloodless" : "message.headinajar.wrong_tool"), true);
                return refused(player, target);
            }
            if (target.getType().is(BloodType.THICK_HIDE) && !bosses) {
                player.displayClientMessage(Component.translatable("message.headinajar.boss_hide"), true);
                return refused(player, target);
            }
            int quality = quality(target, min + player.getRandom().nextInt(max - min + 1));
            // 0.8.3: a ghastling gives half (Cloud Nine's "Small, and mostly air.")
            if (com.coolfreeze23.headinajar.airship.Airship.isGhastling(target)) {
                quality = com.coolfreeze23.headinajar.airship.CloudNine.ghastling(target, quality);
                player.displayClientMessage(com.coolfreeze23.headinajar.supplier.Lines.of("message.headinajar.cloud_nine.ghastling"), true);
            }
            // the needle stings, but a sample never costs the specimen its last point of health
            if (!harmless) target.hurt(player.damageSources().playerAttack(player), Math.min(1, Math.max(0, target.getHealth() - 1)));
            com.coolfreeze23.headinajar.form.FormActions.give(player, com.coolfreeze23.headinajar.genetics.Samples.mark(
                    sample(ModRegistry.BLOOD_SAMPLE.get(), target.getType(), quality), com.coolfreeze23.headinajar.genetics.Samples.nitwit(target)));
            com.coolfreeze23.headinajar.staff.Staff.sampled(target, player);
            com.coolfreeze23.headinajar.genetics.Samples.drawn(player, target.getType());
            int drawn = player.getPersistentData().getInt("headinajar_samples") + 1;
            player.getPersistentData().putInt("headinajar_samples", drawn);
            if (drawn >= 10) com.coolfreeze23.headinajar.Advance.grant(player, "out_for_blood");
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            player.serverLevel().playSound(null, target.blockPosition(), com.coolfreeze23.headinajar.fx.HouseSounds.SYRINGE_JAB.get(), target.getSoundSource(), 0.8f, 1.4f);
            com.coolfreeze23.headinajar.body.BodyServer.tool(player, target, com.coolfreeze23.headinajar.fx.Fx.TOOL_SYRINGE);
            return InteractionResult.CONSUME;
        }

        /**
         * The wrong tool on a live creature: its line (said above) comes with the refusal sound and the creature shaking
         * its head, as the same tool on its placed head does.
         */
        private static InteractionResult refused(ServerPlayer player, LivingEntity target) {
            com.coolfreeze23.headinajar.block.HeadDonor.toolRefused(player, target instanceof net.minecraft.world.entity.Mob mob
                    ? com.coolfreeze23.headinajar.staff.StaffShake.at(mob) : com.coolfreeze23.headinajar.feedback.Refuser.at(target));
            return InteractionResult.FAIL;
        }

        /** The collection tool for a bloodless kind (Marrow Drill, Oil Tap, Ecto Trap), or null for a kind with blood. */
        public static Item toolFor(BloodType blood) {
            return switch (blood) {
                case MARROW -> ModRegistry.MARROW_DRILL.get();
                case OIL, SAP -> ModRegistry.OIL_TAP.get();
                case ECTO -> ModRegistry.ECTO_TRAP.get();
                default -> null;
            };
        }

        /** Used in the air: say what it is for. */
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer server) {
                // 0.8.2: with a Fossilised Sample in the other hand, the sample is what it was brought to
                ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
                if (other.is(com.coolfreeze23.headinajar.registry.ArchiveRegistry.FOSSILISED_SAMPLE.get())) com.coolfreeze23.headinajar.heritage.FossilSampleItem.refuse(server);
                else com.coolfreeze23.headinajar.feedback.Refusals.deny(server, "gene.syringe_air");
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }

        /** A healthy, calm creature gives better blood. */
        public static int quality(LivingEntity target, int base) {
            float health = target.getHealth() / target.getMaxHealth();
            float factor = 0.5f + 0.5f * Math.max(0, Math.min(1, (health - 0.1f) / 0.9f));
            float q = base * factor;
            if (target.hasEffect(MobEffects.POISON) || target.hasEffect(MobEffects.WITHER) || target.isOnFire()) q -= 20;
            return Math.max(1, Math.min(100, Math.round(q)));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.headinajar.syringe.quality", min, max).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(kind.bloodless ? "item.headinajar.syringe.bloodless" : "item.headinajar.syringe.how",
                    Component.translatable("blood.headinajar." + kind.name().toLowerCase(java.util.Locale.ROOT))).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    // --- serums ------------------------------------------------------------------------------------

    public static class SerumItem extends Item {
        public SerumItem(Properties properties) {
            super(properties);
        }

        /** Injects into a host mob (load 6, one serum) or a Chimera mecha's Gene Ports (load 8, three serums, never rejected). */
        public InteractionResult inject(ServerPlayer player, ItemStack stack, LivingEntity target) {
            var serum = Serum.of(stack);
            if (serum.isEmpty()) return InteractionResult.PASS;
            Genetics.Target kind;
            if (target instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha) {
                if (mecha.genePorts() == 0) {
                    player.displayClientMessage(Component.translatable("message.headinajar.mecha_gene_port"), true);
                    return refused(player, target);
                }
                if (!mecha.isOwnedBy(player)) {
                    player.displayClientMessage(Component.translatable("message.headinajar.not_your_mecha"), true);
                    return refused(player, target);
                }
                kind = Genetics.Target.MECHA;
            } else if (target instanceof Mob host && Hosts.isHost(host)) {
                kind = Genetics.Target.HOST;
            } else {
                // a plain creature, another player or a Headless Body: say where a serum does go
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "gene.serum_target",
                        Component.translatable("block.headinajar.injection_rig"), Component.translatable("item.headinajar.surgical_saw"));
                return InteractionResult.FAIL;
            }
            Genetics.Result result = Genetics.inject(target, serum.get(), kind, player.getRandom());
            if (result == Genetics.Result.FULL || result == Genetics.Result.TOO_HEAVY) {
                // a no: its line with the refusal sound and the body shaking it off, never the welcome sound
                player.displayClientMessage(Component.translatable("message.headinajar.inject." + result.name().toLowerCase(java.util.Locale.ROOT)), true);
                return refused(player, target);
            }
            report(player, result);
            if (result == Genetics.Result.OK || result == Genetics.Result.MUTATED) injected(player, serum.get(), target);
            stack.shrink(1);
            com.coolfreeze23.headinajar.form.FormActions.give(player, new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            Network.syncGenes(target);
            return InteractionResult.CONSUME;
        }

        /** A serum the host or mecha will not take: the refusal sound and its refusal (a host shakes its head, a mecha its cockpit). */
        private static InteractionResult refused(ServerPlayer player, LivingEntity target) {
            com.coolfreeze23.headinajar.feedback.Refuser refuser = target instanceof Mob mob && !(target instanceof com.coolfreeze23.headinajar.entity.MechaEntity)
                    ? com.coolfreeze23.headinajar.staff.StaffShake.at(mob) : com.coolfreeze23.headinajar.feedback.Refuser.at(target);
            net.minecraft.world.phys.Vec3 at = refuser.refusalOrigin();
            player.serverLevel().playSound(null, at.x, at.y, at.z, com.coolfreeze23.headinajar.registry.ModSounds.FEEDBACK_REFUSED.get(),
                    refuser.refusalSource(), 1, 1);
            refuser.showRefusal(player, "gene.serum_refused");
            REFUSED++;
            return InteractionResult.FAIL;
        }

        /** How many serums by hand were refused with the sound (tests). */
        public static int REFUSED;

        /** Used in the air: serums are never self-injected by hand. */
        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer server) {
                com.coolfreeze23.headinajar.feedback.Refusals.deny(server, "gene.serum_self", Component.translatable("block.headinajar.injection_rig"));
            }
            return net.minecraft.world.InteractionResultHolder.fail(stack);
        }

        public static void report(ServerPlayer player, Genetics.Result result) {
            if (result == Genetics.Result.MUTATED) {
                com.coolfreeze23.headinajar.Advance.grant(player, "mutated");
                player.serverLevel().playSound(null, player.blockPosition(), com.coolfreeze23.headinajar.registry.ModSounds.GENE_MUTATION.get(), player.getSoundSource(), 1, 1);
            }
            reportOnly(player, result);
        }

        /** Achievements for a serum that went in: a synergy pair, and a mecha carrying five or more genes. */
        public static void injected(ServerPlayer player, Serum serum, LivingEntity target) {
            java.util.Set<Gene> genes = new java.util.HashSet<>();
            for (Serum.Entry e : serum.genes()) genes.add(e.gene());
            for (Gene[] pair : Gene.SYNERGIES) if (genes.contains(pair[0]) && genes.contains(pair[1])) com.coolfreeze23.headinajar.Advance.grant(player, "synergy");
            if (target instanceof com.coolfreeze23.headinajar.entity.MechaEntity && Genetics.genes(target).strengths().size() >= 5) com.coolfreeze23.headinajar.Advance.grant(player, "chimera");
            // 0.8.4: Filing Instinct's arrival line
            com.coolfreeze23.headinajar.genetics.CopperGenes.injected(player, genes, target);
        }

        private static void reportOnly(ServerPlayer player, Genetics.Result result) {
            player.displayClientMessage(Component.translatable("message.headinajar.inject." + result.name().toLowerCase(java.util.Locale.ROOT)), true);
            player.serverLevel().playSound(null, player.blockPosition(), (result == Genetics.Result.REJECTED ? com.coolfreeze23.headinajar.fx.HouseSounds.GENE_REJECTED : com.coolfreeze23.headinajar.fx.HouseSounds.GENE_ACCEPTED).get(),
                    player.getSoundSource(), 1, 1.2f);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            Serum.of(stack).ifPresent(serum -> {
                for (Serum.Entry e : serum.genes()) {
                    tooltip.add(Component.translatable("item.headinajar.serum.gene", Component.translatable("gene.headinajar." + e.gene().id()),
                            Math.round(e.potency() * 100)).withStyle(ChatFormatting.AQUA));
                    String cost = "gene.headinajar." + e.gene().id() + ".cost";
                    if (e.gene().hasCostLine() && net.minecraft.locale.Language.getInstance().has(cost)) {
                        tooltip.add(Component.translatable(cost).withStyle(ChatFormatting.GRAY));
                    }
                    // Fetch needs an off hand: a host or a mecha has none
                    if (e.gene() == Gene.FETCH) tooltip.add(Component.translatable("gene.headinajar.fetch.no_hand").withStyle(ChatFormatting.DARK_GRAY));
                    // Filing Instinct files pickups: a mecha picks nothing up
                    if (e.gene() == Gene.FILING_INSTINCT) tooltip.add(Component.translatable("gene.headinajar.filing_instinct.no_mecha").withStyle(ChatFormatting.DARK_GRAY));
                }
                tooltip.add(Component.translatable("item.headinajar.serum.stats", serum.stability(), serum.load(),
                        Math.round(Genetics.mutationChance(serum.stability()) * 100)).withStyle(ChatFormatting.GRAY));
                if (serum.heirloom()) tooltip.add(Component.translatable("item.headinajar.serum.heirloom").withStyle(ChatFormatting.GOLD));
            });
            tooltip.add(Component.translatable("item.headinajar.serum.how").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** Gene Wash: drink it to clear every gene and mutation from your own body. */
    public static class GeneWashItem extends Item {
        public GeneWashItem(Properties properties) {
            super(properties);
        }

        /** Only a body can drink: a head in a jar (on a host, in a mecha, in a socket) is refused, and keeps the bottle. */
        private static boolean drinks(Player player) {
            Form form = player.getData(ModRegistry.JAR_STATE).form();
            return form == Form.BODY || form == Form.LINKED;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!drinks(player)) {
                if (player instanceof ServerPlayer server) com.coolfreeze23.headinajar.feedback.Refusals.deny(server, "gene.wash_jar");
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }
            return ItemUtils.startUsingInstantly(level, player, hand);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            if (entity instanceof ServerPlayer player) {
                if (!drinks(player)) {
                    com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "gene.wash_jar");
                    return stack;
                }
                Genetics.genes(player).clear();
                Network.syncGenes(player);
                player.displayClientMessage(Component.translatable("message.headinajar.washed"), true);
                stack.consume(1, player);
            }
            return stack;
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 32;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.DRINK;
        }
    }
}
