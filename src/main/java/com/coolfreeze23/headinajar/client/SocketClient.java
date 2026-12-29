package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Handles Neural Socket controls and shows each face's input and output. Scroll or use the secondary key
 * to select a face. Number keys set power and zero switches it off. The ability key pulses the face.
 * Sneak and use the jar menu key to disconnect.
 */
public final class SocketClient {
    private static final int FACES = 6;
    private static final int ITEMS = 2 * FACES, TANK_FILL = ITEMS + 1, TANK_CAPACITY = ITEMS + 2;

    /** Server status contains output and input levels for each face, then item and tank totals. */
    public static List<Integer> status = List.of();
    private static int face;

    private SocketClient() {
    }

    private static boolean socketed() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getData(ModRegistry.JAR_STATE).form() == Form.SOCKET;
    }

    public static void pulse() {
        PacketDistributor.sendToServer(new Network.SocketInput(1, face, 15));
    }

    public static void nextFace() {
        face = (face + 1) % FACES;
    }

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (!socketed() || Minecraft.getInstance().screen != null) return;
        face = Math.floorMod(face + (event.getScrollDeltaY() > 0 ? -1 : 1), FACES);
        event.setCanceled(true);
    }

    /** The 0 key turns the face off (no hotbar key is bound to it by default). */
    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        if (!socketed() || Minecraft.getInstance().screen != null || event.getAction() != GLFW.GLFW_PRESS) return;
        if (event.getKey() == GLFW.GLFW_KEY_0) PacketDistributor.sendToServer(new Network.SocketInput(0, face, 0));
    }

    /**
     * The hotbar keys (however they are bound) set the face's level, 1 to 15; they are taken before the game sees them,
     * so a plugged-in jar's hotbar stays where it was.
     */
    @SubscribeEvent
    public static void hotbarKeys(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!socketed() || mc.screen != null) return;
        for (int i = 0; i < mc.options.keyHotbarSlots.length; i++) {
            while (mc.options.keyHotbarSlots[i].consumeClick()) {
                PacketDistributor.sendToServer(new Network.SocketInput(0, face, com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity.levelForKey(i + 1)));
            }
        }
    }

    private static int level(int index) {
        return status.size() > index ? status.get(index) : 0;
    }

    public static void hud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!socketed() || mc.options.hideGui) return;
        int x = 8, y = 8;
        g.drawString(mc.font, Component.translatable("hud.headinajar.socket"), x, y, 0xFFB0E0FF);
        y += 12;
        for (Direction d : Direction.values()) {
            int i = d.get3DDataValue();
            int out = level(i), in = level(FACES + i);
            boolean selected = i == face;
            g.drawString(mc.font, Component.translatable("hud.headinajar.socket.face", Component.translatable("direction.headinajar." + d.getName()), out, in),
                    x + (selected ? 6 : 0), y, selected ? 0xFFFFFF60 : 0xFFC0C0C0);
            if (selected) g.drawString(mc.font, ">", x, y, 0xFFFFFF60);
            y += 10;
        }
        if (status.size() > TANK_CAPACITY) {
            g.drawString(mc.font, Component.translatable("hud.headinajar.socket.items", status.get(ITEMS)), x, y + 2, 0xFFA0E0A0);
            if (status.get(TANK_CAPACITY) > 0) g.drawString(mc.font, Component.translatable("hud.headinajar.socket.tank", status.get(TANK_FILL), status.get(TANK_CAPACITY)), x, y + 12, 0xFFA0C0E0);
        }
        g.drawString(mc.font, Component.translatable("hud.headinajar.socket.keys", ClientSetup.ABILITY.getTranslatedKeyMessage(), ClientSetup.SECONDARY.getTranslatedKeyMessage()), x, y + 26, 0xFF808080);
    }
}
