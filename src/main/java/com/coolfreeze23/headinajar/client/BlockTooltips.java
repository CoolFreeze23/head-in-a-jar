package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.block.SalineMixerBlockEntity;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.clarity.Expedition;
import com.coolfreeze23.headinajar.clarity.TooltipHelp;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Start with placement and requirements. Keep secondary uses and technical readouts under Shift. */
public final class BlockTooltips {
    private BlockTooltips() {
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockItem) || stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)) return;
        TooltipHelp tip = new TooltipHelp(event);
        if (stack.is(ModRegistry.GALVANIC_PILE_ITEM.get())) {
            int flesh = GalvanicPileBlockEntity.fuelValue(new ItemStack(Items.ROTTEN_FLESH));
            int operationCost = SeparationChairBlockEntity.energyCost();
            int fleshNeeded = (operationCost + flesh - 1) / flesh;
            tip.line("tooltip.headinajar.help.pile.start", fleshNeeded, Items.ROTTEN_FLESH.getDescription());
            tip.line("tooltip.headinajar.pile.queue");
            if (tip.details()) {
                tip.line("tooltip.headinajar.pile.what");
                tip.line("tooltip.headinajar.pile.operation", Component.translatable("block.headinajar.separation_chair"),
                        operationCost, fleshNeeded, Items.ROTTEN_FLESH.getDescription());
                tip.line("tooltip.headinajar.pile.fuels", Items.ROTTEN_FLESH.getDescription(), flesh,
                        Items.SPIDER_EYE.getDescription(), GalvanicPileBlockEntity.fuelValue(new ItemStack(Items.SPIDER_EYE)),
                        GalvanicPileBlockEntity.fuelValue(new ItemStack(Items.BEEF)));
                tip.line("tooltip.headinajar.remote.pile");
            }
        } else if (stack.is(ModRegistry.SEPARATION_CHAIR_ITEM.get())) {
            tip.line("tooltip.headinajar.clarity.chair.power");
            tip.line("tooltip.headinajar.help.chair.load", SeparationChairBlockEntity.SALINE_NEEDED);
            if (tip.details()) {
                tip.line("tooltip.headinajar.clarity.chair.space");
                tip.line("tooltip.headinajar.clarity.chair.pack");
            }
        } else if (stack.is(ModRegistry.SALINE_MIXER_ITEM.get())) {
            tip.line("tooltip.headinajar.help.mixer");
            tip.line("tooltip.headinajar.fed_by", ModRegistry.GALVANIC_PILE_ITEM.get().getDescription());
            if (tip.details()) tip.line("tooltip.headinajar.help.mixer.batch",
                    SalineMixerBlockEntity.FE_PER_TICK * SalineMixerBlockEntity.BATCH_TICKS);
        } else if (stack.is(ModRegistry.ASSEMBLY_GANTRY_ITEM.get())) {
            tip.line("tooltip.headinajar.gantry.pad");
            tip.line("tooltip.headinajar.gantry.cost", AssemblyGantryBlockEntity.ASSEMBLE_COST);
        } else if (stack.is(ModRegistry.CHARGING_DOCK_ITEM.get())) {
            tip.line("tooltip.headinajar.dock.how", ModRegistry.HEAD_SATCHEL.get().getDescription());
            tip.line("tooltip.headinajar.fed_by", ModRegistry.GALVANIC_PILE_ITEM.get().getDescription());
        } else if (stack.is(ModRegistry.CRADLE_ITEM.get())) {
            tip.line("tooltip.headinajar.cradle.how", ModRegistry.SALINE_BOTTLE.get().getDescription());
            tip.line("tooltip.headinajar.fed_by", ModRegistry.GALVANIC_PILE_ITEM.get().getDescription());
            if (tip.details()) {
                tip.line("tooltip.headinajar.remote.cradle");
                tip.line("tooltip.headinajar.remote.trip", Expedition.DISTANCE);
            }
        } else if (stack.is(ModRegistry.DOWNSIZING_TANK_ITEM.get())) {
            // The permanent effect and its reversal always stay in view.
            tip.line("block.headinajar.downsizing_tank.desc");
            tip.line("block.headinajar.downsizing_tank.desc2");
        } else if (stack.is(ModRegistry.EMPLOYEE_MOUNT_ITEM.get())) {
            tip.line("tooltip.headinajar.mount.how", Component.keybind("key.sneak"));
            tip.line("tooltip.headinajar.mount.staff");
        }
    }
}
