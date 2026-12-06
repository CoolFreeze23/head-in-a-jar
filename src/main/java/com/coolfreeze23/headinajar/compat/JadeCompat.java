package com.coolfreeze23.headinajar.compat;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.HeadJobs;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.host.Hosts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Jade: mecha power, heat and mass; host freshness and sync; whose body this is; genes carried; heads on the job. */
@WailaPlugin
public class JadeCompat implements IWailaPlugin {
    static final ResourceLocation MECHA = HeadInAJar.id("mecha"), HOST = HeadInAJar.id("host"), BODY = HeadInAJar.id("body"),
            GENES = HeadInAJar.id("genes"), HEADS = HeadInAJar.id("heads"), OWN_HEAD = HeadInAJar.id("own_head");

    @Override
    public void register(snownee.jade.api.IWailaCommonRegistration registration) {
        // the staff line's data, decided on the server for each viewer (the name only for those allowed to see it)
        JadeStaffData.Blocks blocks = new JadeStaffData.Blocks();
        registration.registerBlockDataProvider(blocks, com.coolfreeze23.headinajar.block.JarredHeadBlockEntity.class);
        registration.registerBlockDataProvider(blocks, com.coolfreeze23.headinajar.block.TurretPedestalBlockEntity.class);
        registration.registerBlockDataProvider(blocks, com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity.class);
        registration.registerBlockDataProvider(blocks, com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity.class);
        registration.registerBlockDataProvider(blocks, com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity.class);
        // a Leech Jar says why it cannot draw the head it touches (bloodless, or too thick a hide)
        registration.registerBlockDataProvider(blocks, com.coolfreeze23.headinajar.block.LeechJarBlockEntity.class);
        registration.registerEntityDataProvider(new JadeStaffData.Entities(), Mob.class);
        // 0.8.4: a copper golem statue's files (a retiree's plaque, the Mascot), asked of any block entity
        registration.registerBlockDataProvider(new JadeStatues.Server(), net.minecraft.world.level.block.entity.BlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(new StaffLine(), Mob.class);
        registration.registerBlockComponent(new StaffBlockLine(), Block.class);
        registration.registerEntityComponent(new Mecha(), MechaEntity.class);
        registration.registerEntityComponent(new Host(), Mob.class);
        registration.registerEntityComponent(new Body(), HeadlessBody.class);
        registration.registerEntityComponent(new OwnHead(), com.coolfreeze23.headinajar.entity.HeadJarEntity.class);
        registration.registerEntityComponent(new Genes(), LivingEntity.class);
        registration.registerBlockComponent(new Heads(), Block.class);
        // 0.8.3: a dried ghast is an applicant; a Cradle in Rehydration Therapy says its stage
        registration.registerBlockComponent(new Applicants(), Block.class);
        // where Jade's box is drawn, so the link bar at the top centre can stand under it
        registration.addAfterRenderCallback((box, rect, graphics, accessor) -> com.coolfreeze23.headinajar.client.OverlayRoom.seen(
                rect.rect.getX(), rect.rect.getY(), rect.rect.getWidth(), rect.rect.getHeight()));
    }

    static class Mecha implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof MechaEntity m)) return;
            tooltip.add(Component.translatable("jade.headinajar.mecha", m.battery() / 1000, Math.round(100 * m.heat() / m.frame().heatCap), m.mass(), m.frame().load));
        }

        @Override
        public ResourceLocation getUid() {
            return MECHA;
        }
    }

    static class Host implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof Mob mob) || mob instanceof MechaEntity || !Hosts.isHost(mob)) return;
            var data = Hosts.data(mob);
            if (data.shell) return;
            tooltip.add(Component.translatable("jade.headinajar.host", Math.round(data.freshness), Math.round(data.effectiveSync())).withStyle(ChatFormatting.GRAY));
            // a collared host: what sits on its neck, and its upkeep (0.7.1)
            for (Component line : com.coolfreeze23.headinajar.staff.second.SecondeeLook.jadeLines(accessor.getServerData(), mob.getType())) {
                tooltip.add(line.copy().withStyle(ChatFormatting.GRAY));
            }
            // what riding it would give, and at what sync
            var def = Hosts.definition(mob);
            if (def != null && (def.primary().isPresent() || def.secondary().isPresent())) {
                Component first = def.primary().map(a -> (Component) Component.translatable("jade.headinajar.clarity.ability",
                        Component.translatable("ability.headinajar." + a.type()), 50)).orElse(Component.empty());
                Component second = def.secondary().map(a -> (Component) Component.translatable("jade.headinajar.clarity.ability",
                        com.coolfreeze23.headinajar.client.HostHud.secondName(def), 75)).orElse(Component.empty());
                tooltip.add(Component.translatable("jade.headinajar.clarity.abilities", first, second).withStyle(ChatFormatting.GRAY));
            }
            // 0.8.4: the fitting it wears, for the head on it now (drawn from this client's fit files)
            Component fitting = JadeFitting.line(mob);
            if (fitting != null) tooltip.add(fitting.copy().withStyle(ChatFormatting.GRAY));
        }

        @Override
        public ResourceLocation getUid() {
            return HOST;
        }
    }

    static class Body implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof HeadlessBody body) || body.ownerName() == null) return;
            tooltip.add(Component.translatable(body.isCorpse() ? "jade.headinajar.corpse" : "jade.headinajar.body", body.ownerName()).withStyle(ChatFormatting.GRAY));
        }

        @Override
        public ResourceLocation getUid() {
            return BODY;
        }
    }

    /** Your own set-down head: its saline and glass, which only you are shown (your client has them; nobody else's does). */
    static class OwnHead implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof com.coolfreeze23.headinajar.entity.HeadJarEntity head)) return;
            var me = net.minecraft.client.Minecraft.getInstance().player;
            if (me == null || !me.getUUID().equals(head.ownerId())) return;
            var state = me.getData(com.coolfreeze23.headinajar.registry.ModRegistry.JAR_STATE);
            if (state.form() != com.coolfreeze23.headinajar.form.Form.LINKED) return;
            tooltip.add(Component.translatable("jade.headinajar.clarity.own_head", state.saline(), state.maxSaline(),
                    state.integrity(), state.maxIntegrity()).withStyle(ChatFormatting.AQUA));
        }

        @Override
        public ResourceLocation getUid() {
            return OWN_HEAD;
        }
    }

    static class Genes implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof LivingEntity e)) return;
            var set = Genetics.genes(e);
            if (set.isEmpty()) return;
            StringBuilder line = new StringBuilder();
            for (Gene g : set.strengths().keySet()) {
                if (!line.isEmpty()) line.append(", ");
                line.append(Component.translatable("gene.headinajar." + g.id()).getString());
            }
            tooltip.add(Component.translatable("jade.headinajar.genes", line.toString()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        @Override
        public ResourceLocation getUid() {
            return GENES;
        }
    }

    /** The head on a turret, mount or socket. */
    static class Heads implements IBlockComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlockEntity() instanceof com.coolfreeze23.headinajar.block.HasItems holder)) return;
            if (!(holder instanceof com.coolfreeze23.headinajar.block.HeadHolderBlock.Holder)) return;
            var head = holder.items().getStackInSlot(0);
            if (head.isEmpty()) return;
            String job = HeadJobs.profession(head);
            tooltip.add(job.isEmpty() ? head.getHoverName()
                    : Component.translatable("jade.headinajar.mount_staff", Component.translatable("entity.minecraft.villager." + job)));
        }

        @Override
        public ResourceLocation getUid() {
            return HEADS;
        }
    }

    /** The staff line on a creature on file: "No. 0012 · Livestock · Steve's staff", and the name for those allowed. */
    static class StaffLine implements IEntityComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            for (Component line : JadeStaffData.lines(accessor.getServerData())) tooltip.add(line.copy().withStyle(ChatFormatting.GRAY));
        }

        @Override
        public ResourceLocation getUid() {
            return JadeStaffData.STAFF;
        }
    }

    /**
     * 0.8.3: "Applicant. Add water." on any dried ghast; a Cradle in Rehydration Therapy, its stage (or that it is dry).
     * 0.8.4: a Downsizing Tank at work, its progress.
     */
    static class Applicants implements IBlockComponentProvider {
        static final ResourceLocation UID = HeadInAJar.id("applicants");

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (com.coolfreeze23.headinajar.airship.Airship.DRIED_GHAST.equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(accessor.getBlock()))) {
                tooltip.add(net.minecraft.network.chat.Component.translatable("jade.headinajar.applicant").withStyle(ChatFormatting.GRAY));
            } else if (accessor.getBlockEntity() instanceof com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity cradle && cradle.inTherapy()) {
                tooltip.add(net.minecraft.network.chat.Component.translatable("jade.headinajar.cradle.therapy", cradle.therapyStage(),
                        com.coolfreeze23.headinajar.airship.Therapy.STAGES).withStyle(ChatFormatting.GRAY));
                var state = accessor.getBlockState();
                if (state.hasProperty(com.coolfreeze23.headinajar.block.LifeSupportCradleBlock.SALINE) && state.getValue(com.coolfreeze23.headinajar.block.LifeSupportCradleBlock.SALINE) == 0) {
                    tooltip.add(net.minecraft.network.chat.Component.translatable("jade.headinajar.cradle.dry").withStyle(ChatFormatting.GRAY));
                }
            } else if (accessor.getBlockEntity() instanceof com.coolfreeze23.headinajar.block.DownsizingTank tank && tank.kit().running()) {
                // 0.8.4: a Downsizing Tank at work says how far along it is, by the clock its gauge reads
                int percent = Math.round(100 * tank.runShare(com.coolfreeze23.headinajar.client.MachineAnimations.now(tank)));
                tooltip.add(net.minecraft.network.chat.Component.translatable("jade.headinajar.downsizing.progress", percent).withStyle(ChatFormatting.GRAY));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    /** The staff line on a placed head or a station's head (the Board's on a Cerebral Array). */
    static class StaffBlockLine implements IBlockComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            for (Component line : JadeStaffData.lines(accessor.getServerData())) tooltip.add(line.copy().withStyle(ChatFormatting.GRAY));
        }

        @Override
        public ResourceLocation getUid() {
            return JadeStaffData.STAFF;
        }
    }
}
