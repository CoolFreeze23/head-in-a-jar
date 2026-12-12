package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Cerebral Array: up to nine jarred heads make FE by thinking very hard about broth (1 mB of Nutrient Broth per head per
 * second). Five or more heads hold a Board Meeting: +10% output, and now and then a vote. A Dragon Head needs the Board Room
 * Core in the tenth slot. Power goes out to every neighbour that takes FE.
 */
public class CerebralArrayBlockEntity extends LabMachine implements com.coolfreeze23.headinajar.machine.KitMachine, software.bernie.geckolib.animatable.GeoBlockEntity,
        com.coolfreeze23.headinajar.staff.Badged {
    /** One staff badge for the whole Board (-1 none), worked out on the server and synced with the kit. */
    private int badge = -1;

    @Override
    public int badge() {
        return badge;
    }

    @Override
    public void setBadge(int colour) {
        badge = colour;
    }

    /** Block event: the gavel lifts for a vote (it falls ten ticks later, as the vote is taken); param ayes | nays << 4 | motion << 8. */
    public static final int EV_VOTE = com.coolfreeze23.headinajar.machine.MachineKit.EV_OWN;
    private final com.coolfreeze23.headinajar.machine.MachineKit kit = new com.coolfreeze23.headinajar.machine.MachineKit(this);
    private boolean fedShown;
    /** A vote announced at the gavel's lift and taken at its strike: its tick and its numbers. */
    private long voteAt = -1;
    private int voteAyes, voteMotion;
    /** 0.8.1, Seniority: a tie the oldest member decides, as it was decided at the gavel's lift (1 aye, -1 nay, 0 none). */
    private int voteCasting;
    /** The last vote's line key, for tests (server). */
    private String lastVote;
    public static final int HEAD_SLOTS = 9, SLOT_CORE = 9, TANK = 8000, MEETING = 5, VOTE_TICKS = 6000;
    public static final int LUNCH_TICKS = 60 * 20;
    /** Inclusive world tick. The vote falls after that tick's draw, so exactly 60 future draws qualify. */
    private long lunchThrough = -1;
    private static final String[] MOTIONS = {"broth", "lunch", "windows", "chair", "union", "dental", "merger", "picnic", "heritage", "gardens",
            "airship", "window_seat", "canteen", "rust_proofing", "chairman"};
    /** The motions any board may table; the next two (0.8.1) only while a sniffer sits on it. */
    public static final int OPEN_MOTIONS = 8;
    /** 0.8.3: the two motions any board may table while the company has happy ghasts to acquire (the supplier's). */
    public static final int GHAST_MOTIONS = 10;
    /** 0.8.4: the three motions any board may table while the company has copper golems (the supplier's). */
    public static final int COPPER_MOTIONS = 12;
    private final FluidTank broth = new FluidTank(TANK, f -> f.getFluid().isSame(ModFluids.BROTH.source.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private int output;
    /** What the clients last saw in the head slots (the rack is drawn from it). */
    private int shownHeads = -1;
    private final HeadInfo.Cache[] info = HeadInfo.caches(HEAD_SLOTS);
    private static final MachineItems.Role[] ROLES = MachineItems.all(HEAD_SLOTS + 1, MachineItems.Role.HAND);

    public CerebralArrayBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.ARRAY_BE.get(), pos, state, LabMenu.Kind.CEREBRAL_ARRAY, 500_000, 20_000);
    }

    @Override
    protected boolean valid(int slot, ItemStack stack) {
        if (slot == SLOT_CORE) return stack.is(ModRegistry.BOARD_ROOM_CORE.get());
        return (HeadJobs.type(stack) != null || stack.is(Items.DRAGON_HEAD)) && seatRefusal(slot, stack) == null;
    }

    /**
     * 0.8.4, the Gallery: the back row's centre seat (slot 7). At true size a head in an Overflow Bell sits there and
     * nowhere else, one at a time, and while it sits the two seats beside it (slots 6 and 8) are withdrawn: its bell
     * stands over their room. A head already in a seat stays there whatever the rule says (an Array saved before 0.8.4
     * keeps every head where it was; the renderer draws such a bell in its own seat).
     */
    public static final int GALLERY = 7, WING_L = 6, WING_R = 8;

    /** A head that comes in an Overflow Bell (too big for its jar's glass, not a giant reduced on intake). */
    public static boolean belled(ItemStack stack) {
        return stack.is(ModRegistry.JARRED_HEAD.get()) && com.coolfreeze23.headinajar.form.BigHeads.oversize(
                com.coolfreeze23.headinajar.item.JarredHeadItem.type(stack), com.coolfreeze23.headinajar.item.JarredHeadItem.entityTag(stack));
    }

    /**
     * Why this head may not take this seat now (a refusal key, {@code refusal.headinajar.<key>}), or null when it may:
     * a belled head anywhere but the Gallery, a second belled head, a belled head while a seat beside the Gallery is
     * taken, any head in a seat withdrawn for the bell. Anything that is not a head is not the Gallery's business.
     */
    public String seatRefusal(int slot, ItemStack stack) {
        if (slot < 0 || slot >= HEAD_SLOTS || stack.isEmpty() || HeadJobs.type(stack) == null) return null;
        boolean galleryBelled = belled(items.getStackInSlot(GALLERY));
        if (belled(stack)) {
            if (galleryBelled) return "array.gallery_taken";
            if (slot != GALLERY) return "array.gallery_only";
            if (!items.getStackInSlot(WING_L).isEmpty() || !items.getStackInSlot(WING_R).isEmpty()) return "array.gallery_elbows";
            return null;
        }
        return galleryBelled && (slot == WING_L || slot == WING_R) ? "array.seat_withdrawn" : null;
    }

    /** Whether a seat is withdrawn for the bell in the Gallery now (the renderer's placards). */
    public boolean withdrawn(int slot) {
        return (slot == WING_L || slot == WING_R) && belled(items.getStackInSlot(GALLERY));
    }

    /** Heads and the Board Room Core go in by hand only. */
    @Override
    public MachineItems.Role[] roles() {
        return ROLES;
    }

    /** What the head in slot {@code i} is (cached until the slot changes). */
    public HeadInfo headInfo(int i) {
        return info[i].get(items.getStackInSlot(i));
    }

    @Override
    protected int value(int i) {
        return switch (i) {
            case 2 -> broth.getFluidAmount();
            case 3 -> heads();
            default -> 0;
        };
    }

    public IFluidHandler broth() {
        return broth;
    }

    public int heads() {
        int n = 0;
        for (int i = 0; i < HEAD_SLOTS; i++) if (!items.getStackInSlot(i).isEmpty()) n++;
        return n;
    }

    /**
     * FE/t right now, before broth: each head's output, +10% at a Board Meeting. The first
     * {@code staff.promotedArrayCap} heads promoted to the Board (in slot order) make {@code staff.promotedArrayBonus}
     * percent of their species' rate, rounded; every other head exactly its rate. A promoted head is one head of five.
     */
    public int potential() {
        boolean boardRoom = !items.getStackInSlot(SLOT_CORE).isEmpty();
        int sum = 0, working = 0;
        boolean dragon = false;
        int promotedLeft = com.coolfreeze23.headinajar.Config.get(com.coolfreeze23.headinajar.Config.PROMOTED_ARRAY_CAP, 3);
        int bonus = com.coolfreeze23.headinajar.Config.get(com.coolfreeze23.headinajar.Config.PROMOTED_ARRAY_BONUS, 150);
        for (int i = 0; i < HEAD_SLOTS; i++) {
            ItemStack head = items.getStackInSlot(i);
            if (head.isEmpty()) continue;
            if (head.is(Items.DRAGON_HEAD)) {
                // one chair at the head of the table: a second Dragon Head sits in and makes nothing
                if (dragon) continue;
                dragon = true;
                sum += boardRoom ? HeadJobs.DRAGON_HEAD : 0;
            } else {
                HeadInfo info = headInfo(i);
                // 0.8.3: the Chief Happiness Officer thinks twice as hard in the rain
                int rate = com.coolfreeze23.headinajar.airship.ChiefHappiness.arrayRate(info.type(), HeadJobs.arrayOutput(info.type()), wet());
                // 0.8.4: a fully oxidised Records Clerk is retired in place (4.2)
                if (com.coolfreeze23.headinajar.copper.RecordsClerk.is(info.type())) rate = com.coolfreeze23.headinajar.copper.RecordsClerk.arrayRate(head, rate);
                if (info.promoted() && promotedLeft > 0) {
                    promotedLeft--;
                    rate = promotedRate(rate, bonus);
                }
                sum += rate;
            }
            working++;
        }
        return working >= MEETING ? Math.round(sum * 1.1f) : sum;
    }

    /** A promoted head's rate: its species' rate times the bonus in percent, rounded half up (cow 10 at 150: 15). */
    public static int promotedRate(int rate, int bonusPercent) {
        return Math.round(rate * bonusPercent / 100f);
    }

    /** Broth owed to the next draw (a fraction of a mB, from a cow head's saving; not saved). */
    private float brothCarry;

    /** 0.8.3: rain or snow falls on the Array (looked at once a second; not saved). Tests may set {@link #wetOverride}. */
    private boolean wet;
    public Boolean wetOverride;

    public boolean wet() {
        return wetOverride != null ? wetOverride : wet;
    }

    public int output() {
        return output;
    }

    /** One mB off this Board's bill after the farmer and cow, never the last mB. No quorum, no discount. */
    public int brothAfterLunch(long tick, int bill) {
        return bill > 1 && tick <= lunchThrough && heads() >= MEETING ? bill - 1 : bill;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CerebralArrayBlockEntity a) {
        int heads = a.heads();
        if (heads > 0 && Math.floorMod(level.getGameTime() + pos.asLong(), 20L) == 0) a.wet = com.coolfreeze23.headinajar.airship.Airship.weatherAt(level, pos.above());
        // broth: 1 mB per head per second (a paid Farmer halves it)
        if (heads > 0 && level.getGameTime() % 20 == 0) {
            float farmer = HeadJobs.staff(level, pos, "farmer");
            int need = Math.max(1, Math.round(heads * (1 - 0.5f * farmer)));
            if (DeskJobs.cowNear(level, pos)) {
                // a fed cow head within 8 makes it last a tenth longer: whole mB drawn, the rest carried (not saved)
                float want = heads * (1 - 0.5f * farmer) / 1.1f + a.brothCarry;
                need = (int) Math.floor(want);
                a.brothCarry = want - need;
            } else {
                a.brothCarry = 0;
            }
            need = a.brothAfterLunch(level.getGameTime(), need);
            FluidStack got = need > 0 ? a.broth.drain(need, IFluidHandler.FluidAction.EXECUTE) : FluidStack.EMPTY;
            a.getPersistentData().putBoolean("Fed", need > 0 ? got.getAmount() >= need : a.broth.getFluidAmount() > 0);
        }
        boolean fed = a.getPersistentData().getBoolean("Fed");
        a.output = fed ? a.potential() : 0;
        a.progress = a.output;
        if (a.output > 0) a.energy.set(a.energy.getEnergyStored() + a.output);
        a.push(level, pos);
        if (level.getGameTime() % 10 == 0) {
            int signature = 0;
            // cheap: what is drawn is the creature in each slot, not the whole stored mob
            for (int i = 0; i <= SLOT_CORE; i++) {
                ItemStack stack = a.items.getStackInSlot(i);
                var type = i < HEAD_SLOTS ? a.headInfo(i).type() : null;
                signature = signature * 31 + (stack.isEmpty() ? 0 : stack.getItem().hashCode() * 7 + (type == null ? 0 : type.hashCode()) + stack.getCount());
            }
            if (signature != a.shownHeads) {
                a.shownHeads = signature;
                level.sendBlockUpdated(pos, state, state, 3);
            }
        }
        // the gavel lifts ten ticks before the vote is taken (the strike lands on it)
        if (heads >= MEETING && fed && (level.getGameTime() + 10) % VOTE_TICKS == Math.floorMod(pos.asLong(), (long) VOTE_TICKS)) a.callVote(level);
        if (a.voteAt >= 0 && level.getGameTime() >= a.voteAt) a.vote(level);
        if (fed && level.getGameTime() % 100 == 0) {
            if (heads >= MEETING) com.coolfreeze23.headinajar.Advance.nearby(level, pos.getCenter(), 16, "board_meeting");
            if (a.output >= 500) com.coolfreeze23.headinajar.Advance.nearby(level, pos.getCenter(), 16, "brain_trust");
        }
    }

    /** Shares FE among the neighbours that take it. */
    private void push(Level level, BlockPos pos) {
        PowerBlockEntities.share(level, pos, energy, 20_000);
    }

    /** The motion and its count, decided as the gavel lifts; the cards show them as it falls. Its mover votes aye. */
    private void callVote(Level level) {
        boolean sniffer = oldest() >= 0, ghasts = ghastsOnFile(), copper = copperOnFile();
        callVote(level, 1 + level.random.nextInt(heads()), tabled(level.random.nextInt(motions(sniffer, ghasts, copper)), sniffer, ghasts, copper));
    }

    /**
     * How many motions a board may table: the open ones, the sniffer's two while one sits, and (0.8.3) "a company airship"
     * and "a window seat for every jar" while the happy ghast exists. A draw below that count is {@link #tabled}'s.
     */
    public static int motions(boolean sniffer, boolean ghasts) {
        return OPEN_MOTIONS + (sniffer ? 2 : 0) + (ghasts ? 2 : 0);
    }

    /** The motion a draw of {@link #motions(boolean, boolean)} stands for (0.8.3's table: the open ones, the sniffer's first if one sits, then the ghasts'). */
    public static int tabled(int draw, boolean sniffer) {
        if (draw < OPEN_MOTIONS) return draw;
        return sniffer ? draw : draw + 2;
    }

    /**
     * 0.8.4: the same with the copper golem's three ("automate the canteen", "rust-proofing for all", "a statue of the
     * chairman") while it exists. Each motion tabled keeps an equal share.
     */
    public static int motions(boolean sniffer, boolean ghasts, boolean copper) {
        return motions(sniffer, ghasts) + (copper ? 3 : 0);
    }

    /** The motion a draw of {@link #motions(boolean, boolean, boolean)} stands for: the open ones, the sniffer's, the ghasts', the copper golem's. */
    public static int tabled(int draw, boolean sniffer, boolean ghasts, boolean copper) {
        if (draw < OPEN_MOTIONS) return draw;
        draw -= OPEN_MOTIONS;
        if (sniffer) {
            if (draw < 2) return OPEN_MOTIONS + draw;
            draw -= 2;
        }
        if (ghasts) {
            if (draw < 2) return GHAST_MOTIONS + draw;
            draw -= 2;
        }
        return copper && draw < 3 ? COPPER_MOTIONS + draw : 0;
    }

    /** 0.8.4: whether the copper golem is in the game (the supplier's), so the Board may table its motions. */
    public static boolean copperOnFile() {
        return com.coolfreeze23.headinajar.copper.Copper.present();
    }

    /** 0.8.3: whether the happy ghast is in the game (the supplier's), so the Board may table the airship motions. */
    public static boolean ghastsOnFile() {
        return com.coolfreeze23.headinajar.airship.Airship.happyGhastType().isPresent();
    }

    /** Lifts the gavel on motion {@code motion} with {@code ayes} for it and the other heads against; taken ten ticks on. */
    public void callVote(Level level, int ayes, int motion) {
        callVote(level, ayes, motion, null);
    }

    /**
     * The same, with the oldest member's casting vote on a tie given ({@code cast}: true aye, false nay; null: it makes up
     * its own mind, always aye on the two motions it tables, a coin on the rest). The cards are told the counts with the casting vote added
     * (one more than the seats, which no vote without it can be), so every game shows the motion going the right way.
     */
    public void callVote(Level level, int ayes, int motion, Boolean cast) {
        voteAyes = ayes;
        voteMotion = motion;
        voteAt = level.getGameTime() + 10;
        int nays = heads() - voteAyes;
        voteCasting = 0;
        if (ayes == nays && oldest() >= 0) {
            boolean aye = cast != null ? cast : motion >= OPEN_MOTIONS && motion < GHAST_MOTIONS || level.random.nextBoolean();
            voteCasting = aye ? 1 : -1;
        }
        int shownAyes = voteAyes + (voteCasting > 0 ? 1 : 0), shownNays = nays + (voteCasting < 0 ? 1 : 0);
        kit.event(EV_VOTE, shownAyes | shownNays << 4 | voteMotion << 8);
    }

    /**
     * 0.8.1, Seniority: the seat of the oldest member, a jarred sniffer (of two, the older staff number; a head with no
     * file comes after any with one), or -1 when no sniffer sits. 0.8.2: No. 0000 is older than anyone, so it always
     * casts.
     */
    public int oldest() {
        int best = -1;
        long bestNumber = Long.MAX_VALUE;
        for (int i = 0; i < HEAD_SLOTS; i++) {
            if (headInfo(i).type() != net.minecraft.world.entity.EntityType.SNIFFER) continue;
            var f = com.coolfreeze23.headinajar.staff.Staff.of(items.getStackInSlot(i));
            long n = f != null ? f.seniority() : Long.MAX_VALUE - 1;
            if (best < 0 || n < bestNumber) {
                best = i;
                bestNumber = n;
            }
        }
        return best;
    }

    /** Server (tests): the casting vote of the vote being taken (1 aye, -1 nay, 0 none). */
    public int casting() {
        return voteCasting;
    }

    /** Server (tests): the last vote's line key. */
    public String lastVote() {
        return lastVote;
    }

    /** A motion's id by its number. */
    public static String motion(int i) {
        return MOTIONS[i];
    }

    /** A motion carries with more ayes than nays; a tie does not carry. */
    public static boolean carried(int ayes, int nays) {
        return ayes > nays;
    }

    private void vote(Level level) {
        voteAt = -1;
        int ayes = Math.min(voteAyes, heads()), nays = heads() - ayes;
        // 0.8.1: a tie with the oldest member still seated goes its way
        boolean cast = voteCasting != 0 && ayes == nays && oldest() >= 0;
        boolean carried = cast ? voteCasting > 0 : carried(ayes, nays);
        voteCasting = 0;
        // 0.7.2: "unionise", honestly carried, walks out every site within 48 that already meets the strike test (0.8.1:
        // carried on the casting vote counts)
        boolean walkout = carried && "union".equals(MOTIONS[voteMotion]) && level instanceof net.minecraft.server.level.ServerLevel server
                && com.coolfreeze23.headinajar.staff.Strikes.boardCarried(server, worldPosition, ayes, nays) > 0;
        String key = cast ? (walkout ? "array.headinajar.vote_casting_walkout" : carried ? "array.headinajar.vote_casting" : "array.headinajar.vote_abstained")
                : walkout ? "array.headinajar.vote_walkout" : carried ? "array.headinajar.vote" : "array.headinajar.vote_lost";
        lastVote = key;
        String motionKey = "array.headinajar.motion." + MOTIONS[voteMotion];
        Component motion = voteMotion >= OPEN_MOTIONS ? com.coolfreeze23.headinajar.supplier.Lines.of(motionKey) : Component.translatable(motionKey);
        var line = cast ? com.coolfreeze23.headinajar.supplier.Lines.of(key, motion, ayes, nays) : Component.translatable(key, motion, ayes, nays);
        if (carried && "lunch".equals(MOTIONS[voteMotion]) && ayes + nays >= MEETING
                && getPersistentData().getBoolean("Fed") && level.getGameTime() > lunchThrough) {
            lunchThrough = level.getGameTime() + LUNCH_TICKS;
            setChanged();
            line.append(" ").append(com.coolfreeze23.headinajar.supplier.Lines.of("array.headinajar.lunch", MEETING, LUNCH_TICKS / 20));
        }
        if (carried) {
            String decision = MOTIONS[voteMotion];
            if (decision.equals("dental") || decision.equals("gardens") || decision.equals("heritage")) {
                line.append(" ").append(com.coolfreeze23.headinajar.supplier.Lines.of("array.headinajar.minutes." + decision));
            }
        }
        for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(worldPosition).inflate(32))) p.displayClientMessage(line, false);
        // 0.8.4: "a statue of the chairman", carried: the nearest copper golem statue turns to face the Board
        if (carried && "chairman".equals(MOTIONS[voteMotion]) && level instanceof net.minecraft.server.level.ServerLevel server) {
            com.coolfreeze23.headinajar.copper.CopperPaperwork.chairman(server, worldPosition);
        }
        // the gavel's strike and the room's murmur
        level.playSound(null, worldPosition, com.coolfreeze23.headinajar.machine.MachineSounds.ARRAY_GAVEL.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
        level.playSound(null, worldPosition, com.coolfreeze23.headinajar.machine.MachineSounds.ARRAY_MURMUR.get(), net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
    }

    /** The server's tick, then what the stand shows: the lamp, the urn's broth, whether the heads are fed. */
    public static void kitTick(Level level, BlockPos pos, BlockState state, CerebralArrayBlockEntity a) {
        serverTick(level, pos, state, a);
        com.coolfreeze23.headinajar.staff.StaffBlocks.stationTick(a, a.items, HEAD_SLOTS, null);
        boolean fed = a.getPersistentData().getBoolean("Fed");
        int heads = a.heads();
        a.fedShown = fed && heads > 0;
        com.coolfreeze23.headinajar.machine.MachineLamp lamp;
        if (heads == 0) lamp = com.coolfreeze23.headinajar.machine.MachineLamp.OFF;
        else if (!fed) lamp = com.coolfreeze23.headinajar.machine.MachineLamp.WAIT;
        else if (a.energy.getEnergyStored() >= a.energy.getMaxEnergyStored()) lamp = com.coolfreeze23.headinajar.machine.MachineLamp.READY;
        else lamp = com.coolfreeze23.headinajar.machine.MachineLamp.WORK;
        a.kit.level(CerebralArrayBlock.BROTH, com.coolfreeze23.headinajar.machine.MachineLamp.step(a.broth.getFluidAmount(), TANK));
        a.kit.tick(lamp, a.output > 0, a.output > 0, 0);
    }

    @Override
    public com.coolfreeze23.headinajar.machine.MachineKit kit() {
        return kit;
    }

    /** The heads are fed (upright; unfed they sag). */
    public boolean fed() {
        return fedShown;
    }

    @Override
    public void writeSync(CompoundTag tag) {
        if (level != null) tag.put("Items", HeadInfo.syncTag(items, level.registryAccess()));
        if (fedShown) tag.putBoolean("fed", true);
        if (badge >= 0) tag.putInt("Badge", badge);
    }

    @Override
    public void readSync(CompoundTag tag) {
        if (level != null && tag.contains("Items")) MachineItems.load(items, tag.getCompound("Items"), level.registryAccess());
        fedShown = tag.getBoolean("fed");
        badge = tag.contains("Badge") ? tag.getInt("Badge") : -1;
    }

    @Override
    public void clientTick() {
        // the broth urn steams faintly while the heads are fed
        com.coolfreeze23.headinajar.client.MachineLoopSound.follow(this, com.coolfreeze23.headinajar.machine.MachineSounds.ARRAY_STEAM, fedShown ? 1 : 0, 1);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = kit.syncTag();
        tag.putBoolean("Synced", true);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        kit.read(tag);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet,
                             HolderLookup.Provider registries) {
        kit.read(packet.getTag());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        return kit.triggerEvent(id, param);
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory,
                                                                         net.minecraft.world.entity.player.Player player) {
        kit.startOpen(player);
        return super.createMenu(id, inventory, player);
    }

    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) {
        com.coolfreeze23.headinajar.client.MachineAnimations3.array(this, controllers);
    }

    @Override
    public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object blockEntity) {
        return com.coolfreeze23.headinajar.client.MachineAnimations.now(this);
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Broth", broth.writeToNBT(registries, new CompoundTag()));
        if (lunchThrough >= 0) tag.putLong("LunchThrough", lunchThrough);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        broth.readFromNBT(registries, tag.getCompound("Broth"));
        lunchThrough = tag.contains("LunchThrough") ? tag.getLong("LunchThrough") : -1;
    }
}
