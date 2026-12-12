package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.RedundancyPackageEntity;
import com.coolfreeze23.headinajar.registry.SecondRegistry;
import com.coolfreeze23.headinajar.staff.second.SecondeeData;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.second.Secondment;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 0.8.4, seconded copper golems (4.17). A collared golem body takes any head at full rate (it is oil), carries 16 and
 * weathers as any golem does (its own tick runs on staff). Fully oxidised it may turn to a statue: the body is
 * discarded, not killed, so no death is heard and, before 0.8.4, the head and its file went with it. Now the body
 * <b>retires in place</b>: the head comes off its collar with "Retired in place" on its file and goes down to the
 * employer in a Redundancy Package from the statue's top, the collar is set down beside it, and the employer is told.
 * A golem that is staff itself (not a seated head) is retirement's business, not this.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class SecondedGolems {
    /** Heads retired in place (tests). */
    public static final List<String> EVENTS = new ArrayList<>();

    private SecondedGolems() {
    }

    /** A seated golem body leaves its level: if it left as a statue (discarded, a statue at its block), its head retires in place. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void left(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob host) || !Copper.isGolem(host)) return;
        if (host.getRemovalReason() != Entity.RemovalReason.DISCARDED || !Secondees.seated(host)) return;
        BlockPos at = host.blockPosition();
        if (!level.isLoaded(at) || !Copper.isStatue(level.getBlockState(at))) return;
        retire(level, host, at);
    }

    /** The head off its collar and into the post; the collar set down; the employer told. */
    static void retire(ServerLevel level, Mob host, BlockPos statue) {
        SecondeeData d = Secondees.data(host);
        if (d == null || !d.seated()) return;
        Component name = Workforce.name(host);
        UUID employer = d.employer;
        ItemStack head = Secondment.takeHead(host, d, "retired_in_place");
        Vec3 top = Vec3.atBottomCenterOf(statue).add(0, 1.1, 0);
        boolean launched = RedundancyPackageEntity.launch(level, top, new Vec3(0, 0.3, 0), host.getYRot(), head, employer) != null;
        d.collar = false;
        net.minecraft.world.entity.item.ItemEntity collar = new net.minecraft.world.entity.item.ItemEntity(level, top.x, top.y, top.z,
                new ItemStack(SecondRegistry.SECONDMENT_COLLAR.get()));
        if (!level.addFreshEntity(collar)) com.coolfreeze23.headinajar.item.RecoveryDrops.defer(level, statue.above(), collar.getItem());
        if (!launched) return;
        ServerPlayer boss = employer == null ? null : level.getServer().getPlayerList().getPlayer(employer);
        if (boss != null) boss.sendSystemMessage(Component.translatable("chat.headinajar.copper.retired_in_place", name, statue.getX(), statue.getY(), statue.getZ()));
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("retired " + statue.toShortString());
    }
}
