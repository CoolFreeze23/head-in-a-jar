package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.network.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The genetics machines share energy, slots and progress tracking. Save the initiating player's library key as
 * {@code Owner} so unattended jobs still credit the correct team.
 */
public abstract class LabMachine extends BlockEntity implements MenuProvider, HasItems {
    protected final Buffer energy;
    protected final ItemStackHandler items;
    protected int progress;
    /** Why the machine is paused (a {@code MachineMenu} stall code), shown on its screen. */
    protected int stall;
    protected String owner = "";
    private final LabMenu.Kind kind;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            if (i == 0) return energy.getEnergyStored() / 10;
            if (i == 1) return shownProgress();
            return i == kind.data ? stall : value(i);
        }

        @Override
        public void set(int i, int v) {
        }

        @Override
        public int getCount() {
            return kind.data + 1;
        }
    };

    protected LabMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, LabMenu.Kind kind, int capacity) {
        this(type, pos, state, kind, capacity, 0);
    }

    protected LabMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, LabMenu.Kind kind, int capacity, int extract) {
        super(type, pos, state);
        this.kind = kind;
        this.energy = new Buffer(capacity, extract > 0 ? 0 : Math.max(1000, capacity / 20), extract, this::setChanged);
        this.items = new ItemStackHandler(kind.slots.length) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return valid(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    /** The progress the screen's arrow shows (a run longer than the arrow's own length shows it to scale). */
    protected int shownProgress() {
        return progress;
    }

    /** Synced number {@code i} (2 and up). */
    protected int value(int i) {
        return 0;
    }

    protected abstract boolean valid(int slot, ItemStack stack);

    /** What automation may do with each slot (see {@link MachineItems}). */
    public abstract MachineItems.Role[] roles();

    /** The slots as pipes and hoppers on {@code side} see them. */
    public net.neoforged.neoforge.items.IItemHandler automation(net.minecraft.core.Direction side) {
        return MachineItems.sided(items, roles(), side);
    }

    /** A refusal from this machine (its sound comes from here; the line shows over the open screen). */
    protected boolean refuse(ServerPlayer player, String reason, Object... args) {
        return com.coolfreeze23.headinajar.feedback.Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(this), reason, args);
    }

    /** A line for the player at the machine, shown over its screen (the action bar is hidden under an open screen). */
    protected static void tell(ServerPlayer player, Component line) {
        Network.refused(player, line);
    }

    public int stall() {
        return stall;
    }

    /** A menu button. */
    public boolean button(ServerPlayer player, int id) {
        return false;
    }

    public Buffer energy() {
        return energy;
    }

    @Override
    public ItemStackHandler items() {
        return items;
    }

    public int progress() {
        return progress;
    }

    /** Spends FE; false (and nothing spent) if there is not enough. */
    protected boolean spend(int fe) {
        if (energy.getEnergyStored() < fe) return false;
        energy.set(energy.getEnergyStored() - fe);
        return true;
    }

    /** Puts a result into an output slot; false if it does not fit. */
    protected boolean output(int slot, ItemStack stack, boolean simulate) {
        return items.insertItem(slot, stack, simulate).isEmpty();
    }

    /** Output slots refuse player inserts through {@link #valid}; this bypasses that check. */
    protected boolean place(int slot, ItemStack stack, boolean simulate) {
        // nothing to place always fits (0.8.3: a dried ghast spins into a fraction and no vial)
        if (stack.isEmpty()) return true;
        ItemStack there = items.getStackInSlot(slot);
        if (there.isEmpty()) {
            if (!simulate) items.setStackInSlot(slot, stack.copy());
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(there, stack) || there.getCount() + stack.getCount() > there.getMaxStackSize()) return false;
        if (!simulate) there.grow(stack.getCount());
        setChanged();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energy.serializeNBT(registries));
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Progress", progress);
        tag.putString("Owner", owner);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Energy")) energy.deserializeNBT(registries, tag.get("Energy"));
        MachineItems.load(items, tag.getCompound("Items"), registries);
        progress = tag.getInt("Progress");
        owner = tag.getString("Owner");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.headinajar." + kind.id());
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        if (player instanceof ServerPlayer server) {
            Network.syncArchive(server);
            // The Sequencer's Staff Directory tab also reads the key's directory.
            if (kind == LabMenu.Kind.DNA_SEQUENCER) com.coolfreeze23.headinajar.genetics.Directory.sync(server);
        }
        return new LabMenu(kind, id, inventory, items, data, worldPosition);
    }
}
