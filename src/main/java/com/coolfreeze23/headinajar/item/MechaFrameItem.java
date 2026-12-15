package com.coolfreeze23.headinajar.item;

import com.coolfreeze23.headinajar.clarity.TooltipHelp;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;

import java.util.List;

/** A mecha chassis, assembled into a mecha at the Assembly Gantry. */
public class MechaFrameItem extends Item {
    private final MechaFrame frame;

    public MechaFrameItem(MechaFrame frame, Properties properties) {
        super(properties);
        this.frame = frame;
    }

    public MechaFrame frame() {
        return frame;
    }

    /** Both upgrades use the previous frame in the centre. Carry only its saved genes across crafting. */
    public static void upgrade(CraftingInput input, ItemStack result) {
        if (!(result.getItem() instanceof MechaFrameItem output) || input.width() != 3 || input.height() != 3) return;
        MechaFrame previous = switch (output.frame()) {
            case COLOSSUS -> MechaFrame.BULWARK;
            case EXECUTIVE -> MechaFrame.COLOSSUS;
            default -> null;
        };
        ItemStack centre = input.getItem(4);
        if (!(centre.getItem() instanceof MechaFrameItem source) || source.frame() != previous) return;
        CustomData data = centre.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains("Genes")) return;
        var genes = data.copyTag().getCompound("Genes");
        CustomData.update(DataComponents.CUSTOM_DATA, result, t -> t.put("Genes", genes));
    }

    /** Genes saved on a frame by the Gantry when a mecha is taken apart. */
    public static java.util.Optional<com.coolfreeze23.headinajar.genetics.GeneSet> genes(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains("Genes")) return java.util.Optional.empty();
        return com.coolfreeze23.headinajar.genetics.GeneSet.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, data.copyTag().get("Genes")).result();
    }

    public static void setGenes(ItemStack stack, com.coolfreeze23.headinajar.genetics.GeneSet genes) {
        if (genes.isEmpty()) return;
        com.coolfreeze23.headinajar.genetics.GeneSet.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, genes).result().ifPresent(tag ->
                CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.put("Genes", tag)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.headinajar.help.frame").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("mecha_frame.headinajar.stats", frame.health, frame.armor, frame.load, frame.battery / 1000).withStyle(ChatFormatting.GRAY));
        genes(stack).ifPresent(g -> tooltip.add(Component.translatable("mecha_frame.headinajar.genes_kept", g.serums.size()).withStyle(ChatFormatting.AQUA)));
        if (!TooltipHelp.details(context, flag, tooltip)) return;
        var slots = Component.empty();
        for (MechaModule.Slot s : MechaModule.Slot.values()) {
            if (frame.slots(s) == 0) continue;
            if (!slots.getSiblings().isEmpty()) slots.append(", ");
            slots.append(frame.slots(s) + " ").append(Component.translatable("mecha_slot.headinajar." + s.name().toLowerCase(java.util.Locale.ROOT)));
        }
        tooltip.add(slots.withStyle(ChatFormatting.GRAY));
        if (frame.genePorts() > 0) tooltip.add(Component.translatable("mecha_frame.headinajar.gene_ports", frame.genePorts()).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
