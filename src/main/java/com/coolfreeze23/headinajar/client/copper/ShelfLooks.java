package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.client.JarredHeadRenderer;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.LookFrames;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * The Archive's shelves (22 On Leave Tags, and the Jarred Head's look on a shelf). A shelf is the supplier's block,
 * drawn by its renderer; it is a vanilla {@link Container} on the client too (its items are synced for drawing), so its
 * slots are read through that, by the shelves' tag, with no class of the supplier's named.
 * <ul>
 * <li>A Jarred Head on a shelf is drawn as the real jar with its colleague's head inside, at the shelf's scale,
 * standing on the bottom ledge, its head dozing a little (heads on leave never tick): a library wall of colleagues,
 * not a row of 4 px pictures. The item's own sprite steps aside there: the item property {@code headinajar:shelved}
 * is 1 for the very stack a shelf this client has seen holds, and the item model's override for it draws nothing.</li>
 * <li>Under each, a manila tag on a thread hangs from the ledge, and within a few blocks it reads ON LEAVE.</li>
 * <li>A Records Clerk on a shelf is drawn at its copper stage, as green as it is.</li>
 * </ul>
 * The shelves near the player are found by looking through the loaded chunks' block entities every few ticks.
 */
final class ShelfLooks {
    static final LookPiece TAG = new LookPiece("on_leave_tag");
    /** Found within this of the player; drawn within {@link #DRAW}; the tag's words within {@link #WORDS} (blocks). */
    private static final int REACH_CHUNKS = 2;
    private static final double DRAW = 32, WORDS = 4;
    /** The jar's size on a shelf: a wide jar (13 px of glass) a little under a slot's 5 px; it stands against the back. */
    static final float JAR_SCALE = 0.34f, JAR_HALF_DEPTH = 2.3f;
    /** On leave: the head dozes, its chin down this much (degrees). */
    private static final float DOZE = 14;
    private static final String WORDS_KEY = "look.headinajar.on_leave_tag";
    /** The words' middle on the tag (px up from the floor of the shelf): the lower row of its face, under the hole. */
    private static final float WORDS_Y = 1.55f;

    /** How much smaller than the standard jar's miniature a bell's is, to fit the same slot (1 for no bell). */
    private static float bellFit(Shelved s) {
        CompoundTag villager = s.record != null && s.record.contains("VillagerData") ? s.record.getCompound("VillagerData") : null;
        int bell = JarredHeadRenderer.bell(s.type, JarredHeadRenderer.size(s.record), villager, s.jar);
        if (bell == 0) return 1;
        int n = JarredHeadRenderer.BELLS[bell - 1];
        return Math.min(14.3f / (n + 6), 15.2f / (n + 8));
    }

    /** One shelved jarred head. */
    record Shelved(BlockPos pos, Direction facing, int slot, ItemStack stack, EntityType<?> type, CompoundTag record, String jar, int stage) {
    }

    private static List<Shelved> shelved = List.of();
    private static final Set<ItemStack> STACKS = Collections.newSetFromMap(new IdentityHashMap<>());

    private ShelfLooks() {
    }

    static void forget() {
        shelved = List.of();
        STACKS.clear();
    }

    /** The item property: 1 for a stack a shelf here holds (its own sprite then steps aside for the drawn jar). */
    static float shelved(ItemStack stack) {
        return STACKS.contains(stack) ? 1 : 0;
    }

    /** What the shelves near the player hold (every few ticks). */
    static void scan(ClientLevel level, BlockPos near) {
        List<Shelved> found = new ArrayList<>();
        STACKS.clear();
        if (Copper.present()) {
            ChunkPos centre = new ChunkPos(near);
            for (int dx = -REACH_CHUNKS; dx <= REACH_CHUNKS; dx++) {
                for (int dz = -REACH_CHUNKS; dz <= REACH_CHUNKS; dz++) {
                    LevelChunk chunk = level.getChunkSource().getChunk(centre.x + dx, centre.z + dz, false);
                    if (chunk == null) continue;
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        if (!(be instanceof Container c) || !be.getBlockState().is(Copper.SHELVES)) continue;
                        var state = be.getBlockState();
                        Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                                ? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
                        for (int slot = 0; slot < Math.min(3, c.getContainerSize()); slot++) {
                            ItemStack stack = c.getItem(slot);
                            if (!stack.is(ModRegistry.JARRED_HEAD.get())) continue;
                            EntityType<?> type = JarredHeadItem.type(stack);
                            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                            CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
                            CompoundTag record = tag.getCompound("Entity");
                            int stage = Copper.COPPER_GOLEM.toString().equals(tag.getString("Type"))
                                    ? Math.max(LookFrames.stage(record), LookFrames.stage(tag)) : 0;
                            found.add(new Shelved(be.getBlockPos(), facing, slot, stack, type, record,
                                    tag.contains("Jar") ? tag.getString("Jar") : null, stage));
                            STACKS.add(stack);
                        }
                    }
                }
            }
        }
        shelved = found;
    }

    static void render(PoseStack pose, MultiBufferSource buffers, ClientLevel level, Vec3 cam, Frustum frustum) {
        if (shelved.isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        for (Shelved s : shelved) {
            if (s.pos.distToCenterSqr(cam) > DRAW * DRAW) continue;
            if (frustum != null && !frustum.isVisible(new AABB(s.pos))) continue;
            int light = LevelRenderer.getLightColor(level, s.pos);
            pose.pushPose();
            pose.translate(s.pos.getX() + 0.5 - cam.x, s.pos.getY() - cam.y, s.pos.getZ() + 0.5 - cam.z);
            pose.mulPose(Axis.YP.rotationDegrees(LookFrames.yaw(s.facing)));
            float x = LookFrames.slotX(s.slot);
            // the jar, its back against the back board, on the ledge, facing out (a jar's own front is +z)
            if (s.type != null) {
                pose.pushPose();
                pose.translate(x / 16, LookFrames.LEDGE_TOP / 16, (LookFrames.BACK - JAR_HALF_DEPTH) / 16);
                pose.mulPose(Axis.YP.rotationDegrees(180));
                // 0.8.4: a miniature for every jar, a bell's included: an Overflow Bell's miniature is made to the slot,
                // as wide and tall as the standard jar's, so it stands in its slot as the others do
                float mini = JAR_SCALE * bellFit(s);
                pose.scale(mini, mini, mini);
                JarredHeadRenderer.drawShelved(s.type, s.record, s.jar, s.stage, pose, buffers, light, DOZE);
                pose.popPose();
            }
            // the tag under it
            pose.pushPose();
            pose.translate(x / 16, 0, 0);
            TAG.draw("tag", pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TAG.texture)), light, OverlayTexture.NO_OVERLAY, -1);
            if (s.pos.distToCenterSqr(cam) < WORDS * WORDS) words(pose, buffers, font, light);
            pose.popPose();
            pose.popPose();
        }
    }

    /** ON LEAVE across the tag's lower row (3 x 2 px at z 2, under the hole), in the game's own font, a hair in front. */
    private static void words(PoseStack pose, MultiBufferSource buffers, Font font, int light) {
        Component text = Component.translatable(WORDS_KEY);
        int w = font.width(text);
        float k = (2.6f / 16) / Math.max(1, w);
        pose.pushPose();
        pose.translate(0, WORDS_Y / 16, (LookFrames.LEDGE_FRONT - 1.02f) / 16);
        // the font draws toward +x with y down, read from +z: turned to be read from the front (-z), y up
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(k, -k, k);
        font.drawInBatch(text, -w / 2f, -4, 0xFF34405E, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }
}
