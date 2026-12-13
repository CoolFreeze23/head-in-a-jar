package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

import javax.annotation.Nullable;
import java.util.Arrays;

/** The old service buttons play back a few of DORIS's calls. Paper originals still come from trail ruins. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class BranchCalls {
    static final TagKey<Structure> BRANCHES = TagKey.create(Registries.STRUCTURE, HeadInAJar.id("branches"));

    private BranchCalls() {}

    private enum Desk {
        OFFICE("field_office", new BlockPos(6, 2, 1), new BlockPos(9, 1, 7), 4, 2),
        KIOSK("returns_kiosk", new BlockPos(2, 2, 1), new BlockPos(5, 1, 3), 8);

        final ResourceLocation structure;
        final BlockPos button;
        final BlockPos barrel;
        final String saved;
        final int[] preferred;

        Desk(String name, BlockPos button, BlockPos barrel, int... preferred) {
            this.structure = HeadInAJar.id(name);
            this.button = button;
            this.barrel = barrel;
            this.saved = "headinajar_calls_" + name;
            this.preferred = preferred;
        }
    }

    // Check the real rotated counter, not the terrain-adjusted start bounds or a player's imitation.
    @Nullable
    private static Desk desk(ServerLevel level, BlockPos at, boolean barrel) {
        var start = level.structureManager().getStructureWithPieceAt(at, BRANCHES);
        if (!start.isValid()) return null;
        var id = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(start.getStructure());
        for (Desk desk : Desk.values()) {
            if (!desk.structure.equals(id)) continue;
            BlockPos local = barrel ? desk.barrel : desk.button;
            for (var part : start.getPieces()) {
                if (part instanceof PoolElementStructurePiece piece
                        && piece.getPosition().offset(local.rotate(piece.getRotation())).equals(at)) return desk;
            }
        }
        return null;
    }

    /** Show the lead when the menu closes, including for a second player who found an empty barrel. */
    @SubscribeEvent
    public static void closed(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator() || p instanceof FakePlayer
                || !(event.getContainer() instanceof ChestMenu menu) || !(menu.getContainer() instanceof BarrelBlockEntity box)
                || box.getLevel() != p.serverLevel()) return;
        Desk desk = desk(p.serverLevel(), box.getBlockPos(), true);
        if (desk == null) return;
        if (PreviousTenants.count(p) == PreviousTenants.FRAGMENTS) {
            ReceiversCopy.hint(p);
            return;
        }
        int filed = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getIntArray(desk.saved).length;
        if (filed < desk.preferred.length) {
            String hint = desk == Desk.KIOSK ? "kiosk" : filed == 0 ? "office" : "again";
            p.displayClientMessage(Lines.of("branch.headinajar.call." + hint).withStyle(ChatFormatting.AQUA), true);
        }
    }

    /** Vanilla fires BLOCK_ACTIVATE only when the button actually depresses. Leave the bell/chime and redstone intact. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void pressed(VanillaGameEvent event) {
        if (!event.getVanillaEvent().is(GameEvent.BLOCK_ACTIVATE) || !(event.getCause() instanceof ServerPlayer p)
                || p.isSpectator() || p instanceof FakePlayer || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos at = BlockPos.containing(event.getEventPosition());
        var state = level.getBlockState(at);
        if (!state.is(Blocks.STONE_BUTTON) || !state.getValue(ButtonBlock.POWERED)) return;
        Desk desk = desk(level, at, false);
        if (desk == null) return;
        Advance.grant(p, "branch_call");

        // The allowance belongs to the listener, across all branches of this type, even after death or relog.
        var kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        int[] heard = kept.getIntArray(desk.saved);
        boolean complete = PreviousTenants.count(p) == PreviousTenants.FRAGMENTS;
        if (complete && ReceiversCopy.rebind(p)) return;
        if (heard.length >= desk.preferred.length || complete) {
            if (complete) ReceiversCopy.hint(p);
            for (int n : heard) if (PreviousTenants.has(p, n)) p.sendSystemMessage(PreviousTenants.line(n));
            return;
        }

        var choices = PreviousTenants.unread(p);
        int number = choices.getFirst();
        for (int preferred : desk.preferred) {
            if (choices.contains(preferred)) {
                number = preferred;
                break;
            }
        }
        int[] recorded = Arrays.copyOf(heard, heard.length + 1);
        recorded[heard.length] = number;
        kept.putIntArray(desk.saved, recorded);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        PreviousTenants.read(p, number);
        if (recorded.length < desk.preferred.length && PreviousTenants.count(p) < PreviousTenants.FRAGMENTS) {
            p.sendSystemMessage(Lines.of("branch.headinajar.call.again").withStyle(ChatFormatting.AQUA));
        }
    }
}
