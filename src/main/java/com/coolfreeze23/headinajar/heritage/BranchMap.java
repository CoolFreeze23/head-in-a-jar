package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import javax.annotation.Nullable;
import java.util.Optional;

/** The vanilla master cartographer has a single offer. Leave all earlier levels and the globe in place. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class BranchMap implements VillagerTrades.ItemListing {
    private static final BranchMap OFFER = new BranchMap();

    private BranchMap() {}

    @SubscribeEvent
    public static void trades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.CARTOGRAPHER) return;
        var master = event.getTrades().get(5);
        if (!master.contains(OFFER)) master.add(OFFER);
    }

    /** Vanilla hides non-player decorations on the outermost pixel of a map.
     * Locate returns a chunk corner. Its centre stays two map pixels inside the grid even on a seam. */
    public static BlockPos marker(BlockPos start) {
        return new ChunkPos(start).getMiddleBlockPosition(start.getY());
    }

    @Override
    @Nullable
    public MerchantOffer getOffer(Entity trader, RandomSource random) {
        if (!(trader.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return null;
        // Bound the search in oceans and custom worlds. Visitors can still file calls at old branches,
        // so avoid claiming a structure reference or forcing the next map to point farther away.
        var target = level.findNearestMapStructure(BranchCalls.BRANCHES, trader.blockPosition(), 6, false);
        if (target == null) return null;
        var pin = marker(target);
        var map = MapItem.create(level, pin.getX(), pin.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, pin, "+", MapDecorationTypes.CYAN_BANNER);
        map.set(DataComponents.ITEM_NAME, Component.translatable("filled_map.headinajar.branch"));
        return new MerchantOffer(new ItemCost(Items.EMERALD, 8), Optional.of(new ItemCost(Items.COMPASS)),
                map, 12, 30, 0.2F);
    }
}
