package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/** Smoke-only survey. Locate a real start in a normal world and inspect it in local coordinates after rotation. */
final class BranchVisit {
    private BranchVisit() {}

    static String visit(ServerPlayer player, String args) {
        String[] fields = args.split(" +");
        String name = fields[0];
        boolean office = name.equals("field_office");
        var level = player.serverLevel();
        boolean terrain = fields[1].equals("terrain");
        BlockPos search = fields.length == 4
                ? new BlockPos(Integer.parseInt(fields[2]), 0, Integer.parseInt(fields[3]))
                : level.getSharedSpawnPos();
        var key = ResourceKey.create(Registries.STRUCTURE, HeadInAJar.id(name));
        var holder = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(key);
        var nearest = level.getChunkSource().getGenerator().findNearestMapStructure(
                level, HolderSet.direct(holder), search, 12, false);
        if (nearest == null) return "EXCEPTION no natural " + name;
        var start = level.getChunkAt(nearest.getFirst()).getStartForStructure(holder.value());
        if (start == null || !start.isValid()) return "EXCEPTION no start at " + nearest.getFirst();
        var piece = (PoolElementStructurePiece) start.getPieces().getFirst();
        BlockPos barrel = local(piece, office ? 9 : 5, 1, office ? 7 : 3);
        BlockPos gravel = local(piece, office ? 3 : 1, 1, office ? 7 : 2);
        if (terrain) return BranchTerrain.measure(level, name, piece, barrel, gravel);
        level.getChunkAt(barrel);
        level.getChunkAt(gravel);
        if (!level.getBlockState(barrel).is(Blocks.BARREL) || !level.getBlockState(gravel).is(Blocks.SUSPICIOUS_GRAVEL))
            return "EXCEPTION missing finds at " + barrel + " and " + gravel;
        int x = office ? 6 : 3;
        int z = office ? 4 : 2;
        Vec3 eye = Vec3.atCenterOf(switch (fields[1]) {
            case "inside" -> local(piece, office ? 4 : 3, 2, office ? 4 : 0);
            case "front" -> local(piece, x, office ? 4 : 3, office ? -10 : -7);
            case "aerial" -> local(piece, x + 9, 15, -12);
            default -> local(piece, x + (office ? 8 : 5), office ? 6 : 4, office ? -9 : -6);
        });
        Vec3 target = Vec3.atCenterOf(fields[1].equals("inside") ? barrel : local(piece, x, office ? 3 : 2, z));
        Vec3 delta = target.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance()));
        player.teleportTo(level, eye.x, eye.y - player.getEyeHeight(), eye.z, yaw, pitch);
        return "branch " + args + " generated at " + piece.getPosition() + " " + piece.getRotation()
                + " barrel " + barrel + " gravel " + gravel;
    }

    static BlockPos local(PoolElementStructurePiece piece, int x, int y, int z) {
        return StructureTemplate.transform(new BlockPos(x, y, z), Mirror.NONE, piece.getRotation(), BlockPos.ZERO)
                .offset(piece.getPosition());
    }
}
