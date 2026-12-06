package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.registry.RetirementRegistry;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * The statue's files go with it (4.6, 4.7). A copper golem statue's own loot table copies only its custom name onto the
 * item it drops (26.2's and the supplier's alike), so a retiree's file and a Mascot's would be lost to a pickaxe. This
 * global loot modifier copies them from the block entity onto the statue's item as it drops, however it is broken (by
 * hand, by a blast); placing the item puts them back on the new block entity, as the game does any component a block
 * entity does not use itself. It looks only at drops of a statue block that has a file; everything else passes through.
 */
public final class RetireeLoot extends LootModifier {
    public static final MapCodec<RetireeLoot> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, RetireeLoot::new));

    public RetireeLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null || !Copper.isStatue(state)) return loot;
        BlockEntity be = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        Retiree retiree = StatueFiles.retiree(be);
        MascotFile mascot = StatueFiles.mascot(be);
        if (retiree == null && mascot == null) return loot;
        for (ItemStack stack : loot) {
            if (!stack.is(state.getBlock().asItem())) continue;
            if (retiree != null) stack.set(RetirementRegistry.RETIREE.get(), retiree);
            if (mascot != null) stack.set(RetirementRegistry.MASCOT.get(), mascot);
            break;
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
