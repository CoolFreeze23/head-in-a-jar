package com.coolfreeze23.headinajar.menu;

import com.coolfreeze23.headinajar.block.BodyPrinterBlockEntity;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The first four data slots carry energy in tens of FE, saline in mB, progress and the stall reason. Slots 4
 * through 8 describe the template preview using {@link #SPECIES}, {@link #SIZE}, {@link #QUALITY}, {@link #LOCKED}
 * and {@link #REASON}. Species -1 means no model. Button 0 starts printing.
 */
public class BodyPrinterMenu extends MachineMenu {
    public static final int[][] SLOTS = {{30, 20}, {48, 20}, {30, 40}, {48, 40}, {96, 42}};
    public static final int SPECIES = 4, SIZE = 5, QUALITY = 6, LOCKED = 7, REASON = 8, DATA = 9;

    public BodyPrinterMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, new SimpleContainerData(DATA), buf.readBlockPos());
    }

    private BodyPrinterMenu(int id, Inventory inventory, ContainerData data, BlockPos pos) {
        // the client's copy of the slots takes what the printer's do, so a refused click is not shown going in
        this(id, inventory, new ItemStackHandler(SLOTS.length) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (slot) {
                    case 0 -> stack.is(net.minecraft.world.item.Items.ROTTEN_FLESH);
                    case 1 -> stack.is(net.minecraft.world.item.Items.BONE_BLOCK);
                    case 2 -> stack.is(net.minecraft.world.item.Items.REDSTONE_BLOCK);
                    case 3 -> stack.is(net.minecraft.world.item.Items.SLIME_BALL);
                    case BodyPrinterBlockEntity.TEMPLATE -> BodyPrinterBlockEntity.takesTemplate(stack, data.get(LOCKED) == 0);
                    default -> false;
                };
            }

            @Override
            public int getSlotLimit(int slot) {
                return slot == BodyPrinterBlockEntity.TEMPLATE ? 1 : super.getSlotLimit(slot);
            }
        }, data, pos);
    }

    public BodyPrinterMenu(int id, Inventory inventory, IItemHandler items, ContainerData data, BlockPos pos) {
        super(ModRegistry.PRINTER_MENU.get(), id, inventory, items, data, pos, SLOTS);
    }

    @Override
    public int statusIndex() {
        return 3;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id == 0 && player instanceof ServerPlayer server && machine(player) instanceof BodyPrinterBlockEntity printer
                && printer.start(server);
    }
}
