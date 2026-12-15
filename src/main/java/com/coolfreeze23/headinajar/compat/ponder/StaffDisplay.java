package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity;
import com.coolfreeze23.headinajar.block.TurretPedestalBlockEntity;
import com.coolfreeze23.headinajar.client.JarredHeadRenderer;
import com.coolfreeze23.headinajar.client.body.CollarRing;
import com.coolfreeze23.headinajar.client.hostfit.HostFit;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.math.Axis;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.foundation.element.TrackedElementBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Fill the actual renderer slots in the disposable schematic. No staff or client sync records are created. */
final class StaffDisplay {
    private StaffDisplay() {}

    static void apply(SceneBuilder scene, Step step, BlockPos pos, ElementLink<EntityElement> host) {
        boolean remove = step.cue().equals("take");
        switch (step.focus()) {
            case "cerebral_array" -> scene.world().modifyBlockEntity(pos, CerebralArrayBlockEntity.class, a -> {
                var slots = a.items();
                var level = a.getLevel();
                switch (step.icon()) {
                    case "board_room_core" -> slots.setStackInSlot(CerebralArrayBlockEntity.SLOT_CORE,
                            new ItemStack(ModRegistry.BOARD_ROOM_CORE.get()));
                    case "minecraft:dragon_head" -> slots.setStackInSlot(4, new ItemStack(Items.DRAGON_HEAD));
                    case "jarred_head" -> {
                        if (slots.getStackInSlot(4).isEmpty())
                            slots.setStackInSlot(4, JarredHeadItem.of(EntityType.COW.create(level)));
                        if (step.cue().equals("success")) {
                            slots.setStackInSlot(0, JarredHeadItem.of(EntityType.PIG.create(level)));
                            slots.setStackInSlot(2, JarredHeadItem.of(EntityType.SHEEP.create(level)));
                            slots.setStackInSlot(6, JarredHeadItem.of(EntityType.ZOMBIE.create(level)));
                            slots.setStackInSlot(8, JarredHeadItem.of(EntityType.VILLAGER.create(level)));
                        }
                    }
                    case "nutrient_broth_bucket" -> {
                        var tag = new CompoundTag();
                        tag.putBoolean("fed", true);
                        a.readSync(tag);
                    }
                }
            });
            case "employee_mount" -> scene.world().modifyBlockEntity(pos, EmployeeMountBlockEntity.class, mount -> {
                var villager = EntityType.VILLAGER.create(mount.getLevel());
                villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.FISHERMAN));
                mount.items().setStackInSlot(0, remove ? ItemStack.EMPTY : JarredHeadItem.of(villager));
            });
            case "turret_pedestal" -> {
                if (step.icon().equals("jarred_head") && (remove || step.cue().equals("use")))
                    scene.world().modifyBlockEntity(pos, TurretPedestalBlockEntity.class, pedestal ->
                            pedestal.items().setStackInSlot(0, remove ? ItemStack.EMPTY
                                    : JarredHeadItem.of(EntityType.COW.create(pedestal.getLevel()))));
            }
            case "@host" -> {
                if (step.icon().equals("secondment_collar"))
                    scene.addInstruction(s -> s.resolveOptional(host).ifPresent(ref ->
                            ref.ifPresent(e -> s.addElement(new Collar(e)))));
                if (step.icon().equals("jarred_head"))
                    scene.addInstruction(s -> s.forEach(Collar.class, collar -> collar.seated = !remove));
            }
        }
    }

    private static final class Collar extends TrackedElementBase<Entity> {
        private boolean seated;

        Collar(Entity host) { super(host); }

        @Override
        public void renderLast(PonderLevel world, MultiBufferSource buffers, GuiGraphics graphics, float pt) {
            ifPresent(host -> {
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(host.getX(), host.getY(), host.getZ());
                boolean fitted = HostFit.toSeat(pose, host, host, pt);
                if (!fitted) {
                    var neck = Hosts.neck(host).yRot(-host.getYRot() * Mth.DEG_TO_RAD);
                    pose.translate(neck.x, neck.y, neck.z);
                    pose.mulPose(Axis.YP.rotationDegrees(180 - host.getYRot()));
                }
                if (!fitted || !HostFit.ringless(host))
                    CollarRing.render(pose, buffers, LightTexture.FULL_BRIGHT, false, 0);
                if (seated) JarredHeadRenderer.drawJar(EntityType.VILLAGER, null, pose, buffers,
                        LightTexture.FULL_BRIGHT, host.tickCount + pt);
                pose.popPose();
            });
        }
    }
}
