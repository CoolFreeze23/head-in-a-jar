package com.coolfreeze23.headinajar.menu;

import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The chair's console: four input slots, the checklist and Form 27-B. */
public class SeparationChairMenu extends AbstractContainerMenu {
    public static final int BUTTON_SIGN = 0;
    public static final int[][] SLOT_XY = {{26, 26}, {26, 48}, {48, 26}, {48, 48}};

    private final SeparationChairBlockEntity chair;
    private final ContainerData data;
    private final BlockPos pos;
    private final DataSlot botchChance;

    /** The same order as the chair's payment checks, after patient and clearance checks. */
    public enum Step {
        RUNNING, ALREADY, BLOCKED, POWER,
        JAR(SeparationChairBlockEntity.SLOT_JAR), GOGGLES(SeparationChairBlockEntity.SLOT_GOGGLES),
        COLLAR(SeparationChairBlockEntity.SLOT_COLLAR), SALINE(SeparationChairBlockEntity.SLOT_SALINE),
        SIT, READY;

        public final int slot;

        Step() {
            this(-1);
        }

        Step(int slot) {
            this.slot = slot;
        }
    }

    /** Client side. */
    public SeparationChairMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, inventory.player.level().getBlockEntity(buf.readBlockPos()) instanceof SeparationChairBlockEntity c ? c : null,
                new SimpleContainerData(3));
    }

    public SeparationChairMenu(int id, Inventory inventory, SeparationChairBlockEntity chair, ContainerData data) {
        super(ModRegistry.CHAIR_MENU.get(), id);
        this.chair = chair;
        this.data = data;
        this.pos = chair == null ? BlockPos.ZERO : chair.getBlockPos();
        ItemStackHandler items = chair == null ? new ItemStackHandler(SLOT_XY.length) : chair.items();
        for (int i = 0; i < SLOT_XY.length; i++) addSlot(new PartSlot(items, i, SLOT_XY[i][0], SLOT_XY[i][1]));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new net.minecraft.world.inventory.Slot(inventory, col + row * 9 + 9, 8 + col * 18, 98 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new net.minecraft.world.inventory.Slot(inventory, col, 8 + col * 18, 156));
        addDataSlots(data);
        // Risk depends on this viewer's previous procedures, not the chair alone.
        botchChance = addDataSlot(new DataSlot() {
            private int synced;

            @Override
            public int get() {
                return inventory.player instanceof ServerPlayer sp ? SeparationChairBlockEntity.botchChance(sp, wear()) : synced;
            }

            @Override
            public void set(int value) {
                synced = value;
            }
        });
    }

    /** A part slot: locked from the signature to the end of the operation, so nothing leaves before the cut uses it. */
    private class PartSlot extends MachineMenu.MachineSlot {
        PartSlot(ItemStackHandler items, int index, int x, int y) {
            super(items, index, x, y);
        }

        private boolean locked() {
            return chair != null && chair.running();
        }

        @Override
        public boolean mayPickup(Player player) {
            return !locked() && super.mayPickup(player);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (getSlotIndex() == SeparationChairBlockEntity.SLOT_JAR && chair != null && chair.trayBlocked() != null) return false;
            return !locked() && super.mayPlace(stack);
        }
    }

    /** A jar placed in the jar slot with the tray's space blocked is refused, and the player is told why. */
    @Override
    public void clicked(int slotId, int button, net.minecraft.world.inventory.ClickType type, Player player) {
        if (chair != null && player instanceof ServerPlayer sp && !chair.running()) {
            boolean jarIn = slotId == SeparationChairBlockEntity.SLOT_JAR && SeparationChairBlockEntity.validFor(SeparationChairBlockEntity.SLOT_JAR, getCarried())
                    || type == net.minecraft.world.inventory.ClickType.QUICK_MOVE && slotId >= SLOT_XY.length && slotId < slots.size()
                    && SeparationChairBlockEntity.validFor(SeparationChairBlockEntity.SLOT_JAR, slots.get(slotId).getItem());
            if (jarIn && chair.items().getStackInSlot(SeparationChairBlockEntity.SLOT_JAR).isEmpty() && chair.refuseJar(sp)) return;
        }
        super.clicked(slotId, button, type, player);
    }

    public SeparationChairBlockEntity chair() {
        return chair;
    }

    public int energy() {
        return data.get(0);
    }

    public int opTick() {
        return data.get(1);
    }

    public int wear() {
        return data.get(2);
    }

    public int botchChance() {
        return botchChance.get();
    }

    public int salineNeeded() {
        return Math.max(0, SeparationChairBlockEntity.SALINE_NEEDED - getSlot(SeparationChairBlockEntity.SLOT_SALINE).getItem().getCount());
    }

    public BlockPos obstruction() {
        if (chair == null || chair.getLevel() == null) return null;
        return SeparationChairBlockEntity.blockedAt(chair.getLevel(), pos, chair.facing());
    }

    public Step nextStep(Player viewer) {
        if (opTick() >= 0) return Step.RUNNING;
        if (viewer.getData(ModRegistry.JAR_STATE).form().isDecapitated()) return Step.ALREADY;
        if (obstruction() != null) return Step.BLOCKED;
        if (energy() < SeparationChairBlockEntity.energyCost()) return Step.POWER;
        if (!getSlot(Step.JAR.slot).hasItem()) return Step.JAR;
        if (!getSlot(Step.GOGGLES.slot).hasItem()) return Step.GOGGLES;
        if (!getSlot(Step.COLLAR.slot).hasItem()) return Step.COLLAR;
        if (salineNeeded() > 0) return Step.SALINE;
        return viewerSeated(viewer) ? Step.READY : Step.SIT;
    }

    /** Whether the viewer is the one sitting in this chair. */
    public boolean viewerSeated(Player player) {
        return player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.SeatEntity seat && seat.chairPos().equals(pos);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id == BUTTON_SIGN && player instanceof ServerPlayer server && chair != null && chair.sign(server);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // A merge into an existing saline stack can otherwise bypass PartSlot.mayPlace.
        if (chair != null && chair.running()) return ItemStack.EMPTY;
        var slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < SLOT_XY.length) {
            if (!moveItemStackTo(stack, SLOT_XY.length, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            for (int i = 0; i < SLOT_XY.length && !moved; i++) {
                if (SeparationChairBlockEntity.validFor(i, stack)) moved = moveItemStackTo(stack, i, i + 1, false);
            }
            if (!moved) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return chair != null && !chair.isRemoved() && player.distanceToSqr(pos.getCenter()) < 64;
    }
}
