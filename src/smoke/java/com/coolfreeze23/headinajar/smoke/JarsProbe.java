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
 * Dev-only drivers for the jars and the Cradle's looks (0.8.3) until the therapy, the Chief Happiness Officer and the
 * tears' donor are merged in (not real input):
 * <ul>
 * <li>{@code jcstage X Y Z N}: this client's copy of the Cradle at X Y Z sees therapy stage N (1-4; 0 none), as the
 * synced {@code GhastStage} key would say;</li>
 * <li>{@code jchatch X Y Z}: the server sends {@link Fx#GHAST_HATCH} for the Cradle at X Y Z (its seat) to every
 * player in range, as the therapy does when the ghastling leaves;</li>
 * <li>{@code jccheer X1 Y1 Z1 X2 Y2 Z2}: the server sends {@link Fx#CHO_CHEER} from the point X1 Y1 Z1 (a jar's valve)
 * to X2 Y2 Z2 (another jar's glass), as the Chief Happiness Officer's cheer does;</li>
 * <li>{@code jctear}: reports whether the tears' donor component is registered and by whom.</li>
 * </ul>
 * When no mod part has registered {@code headinajar:tear_donor} (the tears' component), the smoke client registers a
 * stand-in of that id holding a string, so {@code /give @p ghast_tear[headinajar:tear_donor="..."]} makes a labelled
 * tear for the board; once the tears' own component is there, the stand-in is never registered.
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
