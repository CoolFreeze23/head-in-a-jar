package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.copper.CopperMarks;
import com.coolfreeze23.headinajar.copper.LookFrames;
import com.coolfreeze23.headinajar.fx.Fx;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Dev-only setup and inspection commands for statues and the Records Clerk. They bypass player input
 * and can show retirement, Mascot and filing effects without waiting for those events.
 * <ul>
 * <li>{@code samark X Y Z KIND COLOUR BITS [LX LY LZ] [NAME...]} sends a statue mark to players watching
 * the chunk. Use {@code retiree}, {@code mascot} or {@code none} for KIND and the employer's RGB value
 * in hex for COLOUR. BITS encodes grade and pension status or the weekly pose index. The optional coordinates
 * identify the Mascot's Time Clock. NAME identifies the retiree.</li>
 * <li>{@code sapost X1 Y1 Z1 X2 Y2 Z2 ITEM} sends {@link Fx#CLERK_POST} with ITEM between the two containers.</li>
 * <li>{@code saclerk X Y Z STAGE} sets the golem's {@code weather_state} on the client's copy of the
 * jarred head. Use a stage from 0 through 3.</li>
 * <li>{@code saknown} reports the client's known marks and chunk unloads since the first query.</li>
 * </ul>
 */
final class SaProbe {
    private static boolean listening;
    private static int clientUnloads;

    private SaProbe() {
    }

    static String run(Minecraft mc, String[] parts) {
        String[] a = parts.length > 1 ? parts[1].trim().split("\\s+") : new String[0];
        try {
            return switch (parts[0]) {
                case "samark" -> {
                    BlockPos pos = pos(a, 0);
                    int kind = switch (a[3]) {
                        case "retiree" -> CopperMarks.RETIREE;
                        case "mascot" -> CopperMarks.MASCOT;
                        default -> CopperMarks.NONE;
                    };
                    int colour = (int) Long.parseLong(a[4], 16);
                    int bits = Integer.parseInt(a[5]);
                    BlockPos link = a.length >= 9 ? pos(a, 6) : pos;
                    StringBuilder name = new StringBuilder();
                    for (int i = a.length >= 9 ? 9 : 6; i < a.length; i++) name.append(name.isEmpty() ? "" : " ").append(a[i]);
                    CopperMarks.Mark mark = kind == CopperMarks.NONE ? CopperMarks.Mark.none(pos)
                            : new CopperMarks.Mark(pos, kind, colour, bits, link, name.toString());
                    var server = mc.getSingleplayerServer();
                    server.execute(() -> {
                        var level = server.getLevel(mc.level.dimension());
                        if (level != null) CopperMarks.changed(level, mark);
                    });
                    yield "samark " + pos.toShortString() + " -> " + a[3] + " colour " + a[4] + " bits " + bits + " link " + link.toShortString()
                            + " name '" + name + "' sent";
                }
                case "sapost" -> {
                    Vec3 from = Vec3.atCenterOf(pos(a, 0)), to = Vec3.atCenterOf(pos(a, 3));
                    var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(a[6]));
                    int id = BuiltInRegistries.ITEM.getId(item);
                    var server = mc.getSingleplayerServer();
                    server.execute(() -> {
                        var level = server.getLevel(mc.level.dimension());
                        if (level != null) Fx.send(level, Fx.of(Fx.CLERK_POST, from, to, -1, -1, id));
                    });
                    yield "sapost " + from + " -> " + to + " " + a[6] + " (" + id + ") sent";
                }
                case "saclerk" -> {
                    BlockPos pos = pos(a, 0);
                    if (!(mc.level.getBlockEntity(pos) instanceof JarredHeadBlockEntity head)) yield "saclerk " + pos.toShortString() + " -> no jarred head";
                    int stage = Integer.parseInt(a[3]);
                    var registries = mc.level.registryAccess();
                    CompoundTag tag = head.getUpdateTag(registries);
                    CompoundTag look = head.look().copy();
                    look.putString("weather_state", LookFrames.STAGES.get(stage));
                    tag.put("Look", look);
                    head.handleUpdateTag(tag, registries);
                    yield "saclerk " + pos.toShortString() + " -> " + head.look() + ", type " + head.entityType();
                }
                case "saknown" -> {
                    if (!listening) {
                        listening = true;
                        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Unload e) -> {
                            if (e.getLevel().isClientSide()) clientUnloads++;
                        });
                    }
                    yield "saknown -> " + CopperMarks.all().size() + " marks known here, " + clientUnloads + " client chunk unloads seen since asked first"
                            + "; player at " + mc.player.blockPosition().toShortString() + ", chunk 0 0 held " + mc.level.hasChunk(0, 0)
                            + ", " + mc.level.getChunkSource().getLoadedChunksCount() + " chunks held";
                }
                default -> parts[0] + " -> unknown";
            };
        } catch (RuntimeException e) {
            return parts[0] + " -> " + e;
        }
    }

    private static BlockPos pos(String[] a, int i) {
        return new BlockPos(Integer.parseInt(a[i]), Integer.parseInt(a[i + 1]), Integer.parseInt(a[i + 2]));
    }
}
