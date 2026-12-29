package com.coolfreeze23.headinajar.item;

import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/** Stores the employee's identity and departure date so each client can translate the card. */
public class CondolenceCardItem extends Item {
    public CondolenceCardItem(Properties properties) {
        super(properties);
    }

    /** A card for the file of one who left on {@code day}. */
    public static ItemStack of(StaffFile file, long day) {
        ItemStack stack = new ItemStack(ModRegistry.CONDOLENCE_CARD.get());
        CompoundTag tag = new CompoundTag();
        StaffDocument.writeIdentity(tag, file);
        tag.putLong("Day", day);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return;
        CompoundTag tag = data.getUnsafe();
        StaffFile f = StaffDocument.readIdentity(tag);
        tooltip.add(Component.translatable("item.headinajar.condolence_card.sorry", Staff.name(f)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.headinajar.condolence_card.record", Staff.number(f.number), Staff.species(f),
                Staff.shown(tag.getLong("Day"))).withStyle(ChatFormatting.DARK_GRAY));
    }
}
