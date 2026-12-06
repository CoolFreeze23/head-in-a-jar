package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.machine.KitMachine;
import com.coolfreeze23.headinajar.machine.MachineKit;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.menu.MachineMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.UUID;

/**
 * 0.8.4, the Downsizing Tank: a tall glass vat on Galvanic Pile power that draws the water out of a head through a dry
 * sponge until it is {@link Downsizing#RATIO} of its size, and re-jars it in a Reduced Jar ({@link Downsizing} does the
 * paperwork). A run takes {@value #TICKS} ticks at {@value #FE_PER_TICK} FE a tick, one dry Sponge (it comes out a Wet
 * Sponge; a furnace dries it, vanilla's rule) and one Saline Bottle (the new jar's 250 mB; the bottle comes back).
 * <p>
 * Two kinds of patient. A creature's jarred head goes in slot {@value #HEAD} and the run starts by itself. A player's own
 * head is admitted in person: a jar Uses the Tank and is stood in the vat ({@link #admit}); only you can put your own
 * head in, and the Tank never takes another player. Leaving the vat, logging out or breaking the Tank mid-run interrupts
 * it: the head comes out unchanged and the sponge keeps what it took (it comes out wet). At the end a player's surplus
 * module (the Reduced Jar has two slots) goes to slot {@value #OUT_MODULE}, or back to them if that is full.
 * <p>
 * Slots: {@value #HEAD} head, {@value #SPONGE} sponge, {@value #SALINE} saline in; {@value #OUT_HEAD} downsized head,
 * {@value #OUT_SPONGE} wet sponge, {@value #OUT_BOTTLE} empty bottle, {@value #OUT_MODULE} surplus module out. Saved:
 * the lab machine's save plus {@code Occupant} (the admitted player's UUID) while a player is in the vat. Synced for
 * drawing: the head in the vat (trimmed as every placed head is), whether it is the finished one, the sponge (none, dry,
 * wet) and the occupant, beside the kit's clock (the in-glass shrink is drawn from it).
 */
public class DownsizingTank extends LabMachine implements KitMachine, software.bernie.geckolib.animatable.GeoBlockEntity {
    public static final int TICKS = 1200, FE_PER_TICK = 20, CAPACITY = 40_000;
    public static final int HEAD = 0, SPONGE = 1, SALINE = 2, OUT_HEAD = 3, OUT_SPONGE = 4, OUT_BOTTLE = 5, OUT_MODULE = 6;
    /** Where a head stands in the vat: on its grate, at its centre (px over the block's bottom centre). */
    public static final double FLOOR = 3;
    /** How far a player may stray from the vat's centre (blocks) before they count as having left. */
    public static final double STRAY = 0.3;
    /** How far the end of a creature's run is heard (its line on the action bar). */
    static final double HEARD = 8;
    /** The sponge as drawn: none in the tray, a dry one, a wet one. */
    public static final int SPONGE_NONE = 0, SPONGE_DRY = 1, SPONGE_WET = 2;

    private final MachineKit kit = new MachineKit(this);
    private static final MachineItems.Role[] ROLES = {MachineItems.Role.HAND, MachineItems.Role.INPUT, MachineItems.Role.INPUT,
            MachineItems.Role.HAND, MachineItems.Role.OUTPUT, MachineItems.Role.OUTPUT, MachineItems.Role.OUTPUT};

    /** The player in the vat, or null. */
    private UUID occupant;
    /** The refusal last said to whoever watches the screen (said once per stall, not every tick). */
    private String said;
    private boolean advanced;
    private int powerWindow;

    // synced for drawing
    private ItemStack shownHead = ItemStack.EMPTY;
    private boolean shownDone;
    private int sponge;
    private UUID shownOccupant;
    private final HeadInfo.Cache info = new HeadInfo.Cache();

    public DownsizingTank(BlockPos pos, BlockState state) {
        super(ModRegistry.DOWNSIZING_TANK_BE.get(), pos, state, LabMenu.Kind.DOWNSIZING_TANK, CAPACITY);
    }

    @Override
    protected boolean valid(int slot, ItemStack stack) {
        return switch (slot) {
            // any jarred head goes in: one the Tank cannot take is refused with its reason, not silently kept out
            case HEAD -> stack.is(ModRegistry.JARRED_HEAD.get());
            // a wet sponge goes in too, and is refused ("That sponge is full. Dry it first.")
            case SPONGE -> stack.is(Items.SPONGE) || stack.is(Items.WET_SPONGE);
            case SALINE -> stack.is(ModRegistry.SALINE_BOTTLE.get());
            default -> false;
        };
    }

    @Override
    public MachineItems.Role[] roles() {
        return ROLES;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DownsizingTank t) {
        if (level instanceof ServerLevel server) t.work(server);
        t.show();
    }

    // --- the run ----------------------------------------------------------------------------------------------------

    private void work(ServerLevel level) {
        advanced = false;
        if (occupant != null) {
            workOccupant(level);
            return;
        }
        ItemStack head = items.getStackInSlot(HEAD);
        if (head.isEmpty()) {
            // the head was taken out mid-run: the sponge keeps what it took
            if (progress > 0) wring(level);
            progress = 0;
            stall = MachineMenu.RUNNING;
            said = null;
            return;
        }
        String why = Downsizing.refusal(head);
        Object[] args = why != null && (why.equals("downsizing.heavy") || why.equals("downsizing.oversize")) ? new Object[]{species(head)} : new Object[0];
        if (why == null) why = supplies();
        if (why != null) {
            if (progress > 0) wring(level);
            progress = 0;
            stall = MachineMenu.NO_INPUT;
            tellWatchers(level, why, args);
            return;
        }
        said = null;
        if (!items.getStackInSlot(OUT_HEAD).isEmpty() || !place(OUT_SPONGE, new ItemStack(Items.WET_SPONGE), true)
                || !place(OUT_BOTTLE, new ItemStack(Items.GLASS_BOTTLE), true)) {
            stall = MachineMenu.OUTPUT_BLOCKED;
            return;
        }
        if (!spend(FE_PER_TICK)) {
            stall = MachineMenu.NO_POWER;
            return;
        }
        stall = MachineMenu.RUNNING;
        advanced = true;
        if (progress == 0) level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.BLOCKS, 0.8f, 0.8f);
        if (++progress >= TICKS) finishHead(level);
    }

    /** What the run lacks in its trays (a refusal key), or null when the sponge is dry and the saline is in. */
    private String supplies() {
        ItemStack s = items.getStackInSlot(SPONGE);
        if (s.isEmpty()) return "downsizing.no_sponge";
        if (s.is(Items.WET_SPONGE)) return "downsizing.wet_sponge";
        if (items.getStackInSlot(SALINE).isEmpty()) return "downsizing.no_saline";
        return null;
    }

    /** A creature's head is done: it comes out in a Reduced Jar; the sponge wet, the bottle empty. */
    private void finishHead(ServerLevel level) {
        ItemStack in = items.getStackInSlot(HEAD).copy();
        ItemStack out = Downsizing.downsize(in, level);
        items.extractItem(HEAD, 1, false);
        place(OUT_HEAD, out, false);
        spend(level);
        progress = 0;
        finished(level, 0);
        Component who = label(out);
        Vec3 at = Vec3.atCenterOf(worldPosition);
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(at) > HEARD * HEARD) continue;
            Component line = Lines.of("message.headinajar.downsizing.done", who);
            if (watching(p)) tell(p, line);
            else p.displayClientMessage(line, true);
        }
    }

    /** The sponge and the saline a finished run used: a Wet Sponge and an empty bottle out. */
    private void spend(ServerLevel level) {
        items.extractItem(SPONGE, 1, false);
        items.extractItem(SALINE, 1, false);
        if (!place(OUT_SPONGE, new ItemStack(Items.WET_SPONGE), false)) Block.popResource(level, worldPosition.above(), new ItemStack(Items.WET_SPONGE));
        if (!place(OUT_BOTTLE, new ItemStack(Items.GLASS_BOTTLE), false)) Block.popResource(level, worldPosition.above(), new ItemStack(Items.GLASS_BOTTLE));
    }

    /** A run cut short: the dry sponge in the tray has taken what it took, and comes out wet. */
    private void wring(ServerLevel level) {
        ItemStack s = items.getStackInSlot(SPONGE);
        if (!s.is(Items.SPONGE)) return;
        items.extractItem(SPONGE, 1, false);
        if (!place(OUT_SPONGE, new ItemStack(Items.WET_SPONGE), false)) Block.popResource(level, worldPosition.above(), new ItemStack(Items.WET_SPONGE));
        level.playSound(null, worldPosition, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 0.8f, 1.2f);
    }

    private void finished(ServerLevel level, int param) {
        level.playSound(null, worldPosition, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1, 0.9f);
        level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 1, 0.8f);
        level.playSound(null, worldPosition, com.coolfreeze23.headinajar.registry.ModSounds.FEEDBACK_DONE.get(), SoundSource.BLOCKS, 1, 1);
        Vec3 seat = seat();
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, seat.x, seat.y + 0.9, seat.z, 14, 0.25, 0.1, 0.25, 0.05);
        kit.event(MachineKit.EV_FINISH, param);
    }

    // --- a player's own head ----------------------------------------------------------------------------------------

    /** Where a head stands in the vat, in the world. */
    public Vec3 seat() {
        return TallMachine.local(worldPosition, getBlockState(), 0, FLOOR, 0);
    }

    /**
     * A jar Uses the Tank: admitted (stood in the vat, the run begins) or refused with what is wrong. True when it was a
     * matter for the Tank at all (a jar on its own); false for anyone else (they get the screen).
     */
    public boolean admit(ServerPlayer player) {
        if (FormActions.state(player).form() != Form.JAR) return false;
        if (occupant != null) {
            if (occupant.equals(player.getUUID())) {
                player.displayClientMessage(Component.translatable("jade.headinajar.downsizing.progress", progress * 100 / TICKS), true);
            } else {
                refuse(player, "downsizing.occupied");
            }
            return true;
        }
        if (!items.getStackInSlot(HEAD).isEmpty()) {
            refuse(player, "downsizing.occupied");
            return true;
        }
        String why = Downsizing.refusal(player);
        if (why == null) why = supplies();
        if (why != null) {
            refuse(player, why);
            return true;
        }
        if (!place(OUT_SPONGE, new ItemStack(Items.WET_SPONGE), true) || !place(OUT_BOTTLE, new ItemStack(Items.GLASS_BOTTLE), true)) {
            refuse(player, "downsizing.trays_full");
            return true;
        }
        if (energy.getEnergyStored() < FE_PER_TICK) {
            refuse(player, "downsizing.no_power", Component.translatable("block.headinajar.galvanic_pile"));
            return true;
        }
        ServerLevel level = player.serverLevel();
        Vec3 seat = seat();
        // the jar's own size (a player's getDimensions is the standing body's, which would meet the cap)
        if (!level.noCollision(player, com.coolfreeze23.headinajar.form.FormEvents.jarSize(FormActions.state(player)).makeBoundingBox(seat))) {
            refuse(player, "downsizing.no_room");
            return true;
        }
        // stood in the vat, facing out of its glass front
        float yaw = getBlockState().getValue(MachineBlock.FACING).toYRot();
        player.teleportTo(level, seat.x, seat.y, seat.z, yaw, 0);
        player.setDeltaMovement(Vec3.ZERO);
        occupant = player.getUUID();
        progress = 0;
        said = null;
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.2f);
        level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.BLOCKS, 0.8f, 0.8f);
        player.displayClientMessage(Lines.of("message.headinajar.downsizing.admitted"), true);
        com.coolfreeze23.headinajar.clarity.Memos.send(player, com.coolfreeze23.headinajar.clarity.Memos.Memo.DOWNSIZING);
        return true;
    }

    private void workOccupant(ServerLevel level) {
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(occupant);
        if (p == null || p.level() != level || !inVat(p) || FormActions.state(p).form() != Form.JAR
                || Downsizing.refusal(p) != null || supplies() != null) {
            interrupt(level, p);
            return;
        }
        if (!spend(FE_PER_TICK)) {
            stall = MachineMenu.NO_POWER;
            return;
        }
        stall = MachineMenu.RUNNING;
        advanced = true;
        if (++progress >= TICKS) finishSelf(level, p);
    }

    /** Whether a player stands in the vat (on its grate, within {@link #STRAY} of its centre). */
    public boolean inVat(Player p) {
        Vec3 seat = seat();
        double dx = p.getX() - seat.x, dz = p.getZ() - seat.z;
        return dx * dx + dz * dz <= STRAY * STRAY && Math.abs(p.getY() - seat.y) < 0.5;
    }

    /** The player left (or was taken from) the vat mid-run: their head unchanged, the sponge wet. */
    private void interrupt(ServerLevel level, ServerPlayer p) {
        occupant = null;
        if (progress > 0) wring(level);
        progress = 0;
        stall = MachineMenu.RUNNING;
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.8f, 0.6f);
        if (p != null) p.displayClientMessage(Lines.of("message.headinajar.downsizing.interrupted"), true);
    }

    /** The player's own run is done: their head is 60%, the Reduced Jar's third slot is gone, the trays filled. */
    private void finishSelf(ServerLevel level, ServerPlayer p) {
        occupant = null;
        progress = 0;
        spend(level);
        List<ItemStack> surplus = Downsizing.downsize(p);
        for (ItemStack module : surplus) {
            if (!place(OUT_MODULE, module, false)) FormActions.give(p, module);
        }
        setChanged();
        finished(level, 1);
        // the surplus is filed in the chat (it stays there to be read); the result is on the action bar
        if (!surplus.isEmpty()) p.sendSystemMessage(Lines.of("message.headinajar.downsizing.surplus"));
        p.displayClientMessage(Lines.of("message.headinajar.downsizing.done_self"), true);
    }

    /** The Tank is broken (or replaced): a run in progress is interrupted, as if its patient had left. */
    public void removed() {
        if (!(level instanceof ServerLevel server)) return;
        if (occupant != null) {
            interrupt(server, server.getServer().getPlayerList().getPlayer(occupant));
        } else if (progress > 0) {
            wring(server);
            progress = 0;
        }
    }

    // --- who is told --------------------------------------------------------------------------------------------

    /** Whether this player has the Tank's screen open. */
    private boolean watching(Player p) {
        return p.containerMenu instanceof LabMenu menu && menu.pos().equals(worldPosition);
    }

    /** A stall's refusal, said once to everyone with the screen open (its sound, its line, the red lamp). */
    private void tellWatchers(ServerLevel level, String why, Object... args) {
        if (why.equals(said)) return;
        boolean any = false;
        for (ServerPlayer p : level.players()) {
            if (!watching(p)) continue;
            refuse(p, why, args);
            any = true;
        }
        // said only once someone heard it: a player who opens the screen later hears it then
        if (any) said = why;
    }

    /** The species a head is of, for a line. */
    private static Component species(ItemStack head) {
        EntityType<?> type = JarredHeadItem.type(head);
        return type == null ? head.getHoverName() : type.getDescription();
    }

    /** "No. 0042 (Cat)" for a head on file, else the species. */
    static Component label(ItemStack head) {
        StaffFile file = Staff.of(head);
        Component species = species(head);
        if (file == null || file.number <= 0) return species;
        return Component.translatable("gui.headinajar.time_clock.number", Staff.number(file.number)).append(" (").append(species).append(")");
    }

    // --- what is drawn ------------------------------------------------------------------------------------------

    private void show() {
        boolean power = stall == MachineMenu.NO_POWER;
        powerWindow = ((powerWindow << 1) | (power ? 1 : 0)) & 0xFFFFF;
        MachineLamp lamp;
        if (advanced) lamp = powerWindow != 0 ? MachineLamp.LOW : MachineLamp.WORK;
        else if (power) lamp = MachineLamp.LOW;
        else if (stall != MachineMenu.RUNNING) lamp = MachineLamp.WAIT;
        else lamp = MachineLamp.READY;
        ItemStack in = items.getStackInSlot(HEAD), out = items.getStackInSlot(OUT_HEAD);
        // the vat shows the head in it; when it is empty and nobody stands in it, the finished head waiting to be taken
        boolean done = in.isEmpty() && occupant == null && !out.isEmpty();
        ItemStack head = !in.isEmpty() ? in : done ? out : ItemStack.EMPTY;
        if (!ItemStack.isSameItemSameComponents(head, shownHead)) shownHead = head.copy();
        shownDone = done;
        ItemStack s = items.getStackInSlot(SPONGE);
        sponge = s.is(Items.SPONGE) ? SPONGE_DRY : s.is(Items.WET_SPONGE) || items.getStackInSlot(OUT_SPONGE).is(Items.WET_SPONGE) ? SPONGE_WET : SPONGE_NONE;
        shownOccupant = occupant;
        boolean active = progress > 0 || advanced;
        kit.tick(lamp, advanced, active, progress);
    }

    @Override
    public MachineKit kit() {
        return kit;
    }

    @Override
    public void writeSync(CompoundTag tag) {
        if (!shownHead.isEmpty() && level != null) {
            ItemStackHandler one = new ItemStackHandler(1);
            one.setStackInSlot(0, shownHead);
            tag.put("head", HeadInfo.syncTag(one, level.registryAccess()));
        }
        if (shownDone) tag.putBoolean("done", true);
        if (sponge != 0) tag.putByte("sponge", (byte) sponge);
        if (shownOccupant != null) tag.putUUID("occ", shownOccupant);
    }

    @Override
    public void readSync(CompoundTag tag) {
        if (tag.contains("head") && level != null) {
            ItemStackHandler one = new ItemStackHandler(1);
            one.deserializeNBT(level.registryAccess(), tag.getCompound("head"));
            shownHead = one.getStackInSlot(0);
        } else {
            shownHead = ItemStack.EMPTY;
        }
        shownDone = tag.getBoolean("done");
        sponge = tag.getByte("sponge");
        shownOccupant = tag.hasUUID("occ") ? tag.getUUID("occ") : null;
    }

    /** Client: the head in the vat (empty for none). */
    public ItemStack shownHead() {
        return shownHead;
    }

    /** Client: what is known of the head in the vat, for drawing. */
    public HeadInfo shownInfo() {
        return info.get(shownHead);
    }

    /** Client: the head in the vat is the finished one, downsized, waiting to be taken out. */
    public boolean shownDone() {
        return shownDone;
    }

    /** The sponge in the tray: {@link #SPONGE_NONE}, {@link #SPONGE_DRY} or {@link #SPONGE_WET} (both sides). */
    public int sponge() {
        return sponge;
    }

    /** The player standing in the vat, as clients are told (null for none). */
    public UUID shownOccupant() {
        return shownOccupant;
    }

    /** The player in the vat (server), or null. */
    public UUID occupant() {
        return occupant;
    }

    /** The run's share done, 0 to 1, by the kit's clock (client) at {@code now} (game time and partial tick). */
    public float runShare(double now) {
        double e = kit.elapsed(now);
        return e < 0 ? 0 : (float) Math.min(1, e / TICKS);
    }

    // --- the plumbing ---------------------------------------------------------------------------------------------

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return kit.syncTag();
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        kit.read(tag);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        kit.read(packet.getTag());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        return kit.triggerEvent(id, param);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        kit.startOpen(player);
        // whoever opens it hears what the Tank is waiting for, even if it was said before
        said = null;
        return super.createMenu(id, inventory, player);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (occupant != null) tag.putUUID("Occupant", occupant);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        occupant = tag.hasUUID("Occupant") ? tag.getUUID("Occupant") : null;
    }

    @Override
    public void clientTick() {
        com.coolfreeze23.headinajar.client.DownsizingTankClient.tick(this);
    }

    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) {
        com.coolfreeze23.headinajar.client.DownsizingTankClient.controllers(this, controllers);
    }

    @Override
    public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object blockEntity) {
        return com.coolfreeze23.headinajar.client.MachineAnimations.now(this);
    }
}
