package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.client.jars.TearLabel;
import com.coolfreeze23.headinajar.fx.Fx;
import com.mojang.serialization.Codec;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Dev-only fixtures for jar and Cradle visuals. These commands set the therapy stage, trigger effects
 * or check the tear donor component directly, bypassing player input.
 * <ul>
 * <li>{@code jcstage X Y Z N} sets the therapy stage on the client's copy of the Cradle.
 * Use 1 through 4 for treatment or 0 to clear it.</li>
 * <li>{@code jchatch X Y Z} sends {@link Fx#GHAST_HATCH} from the Cradle seat to players in range.</li>
 * <li>{@code jccheer X1 Y1 Z1 X2 Y2 Z2} sends {@link Fx#CHO_CHEER} from the first point to the second,
 * simulating the Chief Happiness Officer's cheer from one jar's valve to another jar's glass.</li>
 * <li>{@code jctear} reports whether the mod or the smoke fixture registered the tear donor component.</li>
 * </ul>
 * If {@code headinajar:tear_donor} is unregistered, the smoke client supplies a string component for
 * labelled test tears such as {@code /give @p ghast_tear[headinajar:tear_donor="..."]}.
 * It leaves an existing component untouched.
 */
final class JarsProbe {
    private JarsProbe() {
    }

    private static boolean standIn;

    static void register(IEventBus modBus) {
        modBus.addListener(EventPriority.LOWEST, (RegisterEvent e) -> {
            if (!e.getRegistryKey().equals(Registries.DATA_COMPONENT_TYPE)) return;
            if (BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(TearLabel.DONOR)) return;
            standIn = true;
            e.register(Registries.DATA_COMPONENT_TYPE, TearLabel.DONOR, () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build());
        });
    }

    static String run(Minecraft mc, String[] parts) {
        String[] a = parts.length > 1 ? parts[1].trim().split("\\s+") : new String[0];
        try {
            return switch (parts[0]) {
                case "jcstage" -> {
                    BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                    if (!(mc.level.getBlockEntity(pos) instanceof LifeSupportCradleBlockEntity c)) yield "jcstage " + pos.toShortString() + " -> no Cradle";
                    c.setGhastStage(Integer.parseInt(a[3]));
                    yield "jcstage " + pos.toShortString() + " -> stage " + c.ghastStage() + ", in therapy " + c.drawTherapy();
                }
                case "jchatch" -> {
                    BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                    Vec3 seat = Vec3.atBottomCenterOf(pos).add(0, 6 / 16.0, 0);
                    yield send(mc, Fx.of(Fx.GHAST_HATCH, seat, null, -1, -1, 0), "jchatch " + pos.toShortString());
                }
                case "jccheer" -> {
                    Vec3 from = new Vec3(Double.parseDouble(a[0]), Double.parseDouble(a[1]), Double.parseDouble(a[2]));
                    Vec3 to = new Vec3(Double.parseDouble(a[3]), Double.parseDouble(a[4]), Double.parseDouble(a[5]));
                    yield send(mc, Fx.of(Fx.CHO_CHEER, from, to, -1, -1, 0), "jccheer " + from + " -> " + to);
                }
                case "jctear" -> "jctear -> tear_donor " + (BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(TearLabel.DONOR)
                        ? standIn ? "registered by the smoke stand-in" : "registered by the mod" : "not registered");
                default -> parts[0] + " -> unknown";
            };
        } catch (RuntimeException e) {
            return parts[0] + " -> " + e;
        }
    }

    private static String send(Minecraft mc, Fx fx, String what) {
        var server = mc.getSingleplayerServer();
        int[] n = {-1};
        server.execute(() -> {
            var level = server.getLevel(mc.level.dimension());
            if (level != null) n[0] = Fx.send(level, fx);
        });
        return what + " -> sent";
    }
}
