package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/** DORIS's signed original. The title and all pages stay translatable when passed to another player. */
final class ReceiversCopy {
    private ReceiversCopy() {}

    private static Filterable<Component> page(Component heading, String text) {
        return Filterable.passThrough(Component.empty().append(heading.copy().withStyle(ChatFormatting.DARK_AQUA))
                .append("\n\n").append(Lines.of(text)));
    }

    private static ItemStack book() {
        List<Filterable<Component>> pages = new ArrayList<>();
        for (int n = 1; n <= PreviousTenants.FRAGMENTS; n++) {
            pages.add(page(Lines.of("doris.headinajar.entry", n), PreviousTenants.text(n)));
        }
        pages.add(page(Lines.of("doris.headinajar.receivers"), "doris.headinajar.return"));
        pages.add(page(Lines.of("doris.headinajar.receivers"), "doris.headinajar.transfer"));
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough("Receivers’ Copy"), "DORIS", 0, List.copyOf(pages), true));
        book.set(DataComponents.CUSTOM_NAME, Lines.of("doris.headinajar.copy").withStyle(s -> s.withItalic(false)));
        return book;
    }

    static void award(ServerPlayer reader) {
        reader.getInventory().placeItemBackInInventory(book());
        reader.sendSystemMessage(Lines.of("doris.headinajar.issued").withStyle(ChatFormatting.AQUA));
    }

    static void hint(ServerPlayer reader) {
        reader.displayClientMessage(Lines.of("branch.headinajar.call.complete").withStyle(ChatFormatting.AQUA), true);
    }

    /** Only called at a verified service button after all twelve filings, including on existing saves. */
    static boolean rebind(ServerPlayer reader) {
        ItemStack blank = reader.getOffhandItem();
        if (!reader.getMainHandItem().isEmpty() || !ItemStack.isSameItemSameComponents(blank, new ItemStack(Items.BOOK))) return false;
        if (!reader.getAbilities().instabuild) blank.shrink(1);
        reader.getInventory().placeItemBackInInventory(book());
        reader.displayClientMessage(Lines.of("doris.headinajar.reprinted").withStyle(ChatFormatting.GOLD), true);
        return true;
    }
}
