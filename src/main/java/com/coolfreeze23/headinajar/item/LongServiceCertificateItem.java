package com.coolfreeze23.headinajar.item;

import com.coolfreeze23.headinajar.registry.RetirementRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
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

/**
 * Replaces the Condolence Card on retirement. Store identity and service totals so each client can translate
 * the certificate.
 */
public class LongServiceCertificateItem extends Item {
    public LongServiceCertificateItem(Properties properties) {
        super(properties);
    }

    /** A certificate for the file of one who retired on {@code day}. */
    public static ItemStack of(StaffFile file, long day) {
        ItemStack stack = new ItemStack(RetirementRegistry.LONG_SERVICE_CERTIFICATE.get());
        CompoundTag tag = new CompoundTag();
        StaffDocument.writeIdentity(tag, file);
        tag.putInt("Grade", Grades.of(file));
        tag.putInt("Tasks", file.tasks);
        tag.putLong("Served", Math.max(0, day - file.joined));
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
        tooltip.add(Component.translatable("item.headinajar.long_service_certificate.presented", Staff.name(f),
                tag.getInt("Tasks"), tag.getLong("Served")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.headinajar.long_service_certificate.record", Staff.number(f.number), Staff.species(f),
                Grades.name(tag.getInt("Grade")), Staff.shown(tag.getLong("Day"))).withStyle(ChatFormatting.DARK_GRAY));
    }
}
