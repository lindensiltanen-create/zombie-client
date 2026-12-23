package zombie;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ZombieClient implements ClientModInitializer {
    public static final String[][] TABS = {
        {"HUD", "FPS Counter", "FPS Boost", "Coordinates", "Compass", "Clock"},
        {"Combat", "CPS Counter", "Totem Counter", "Off-Hand Warning"},
        {"Movement", "Toggle Sprint"}
    };
    public static final Set<String> ON = new HashSet<>(List.of("FPS Counter", "Coordinates"));
    private final Deque<Long> clicks = new ArrayDeque<>();
    private boolean wasPressed, wasSprinting;

    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "Open Zombie Client", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("zombieclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new MenuScreen());
            if (ON.contains("Toggle Sprint")) {
                mc.options.keySprint.setDown(true);
                wasSprinting = true;
            } else if (wasSprinting) {
                mc.options.keySprint.setDown(false);
                wasSprinting = false;
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("zombieclient", "hud"),
            (g, delta) -> drawHud(g));
    }

    private void drawHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        long now = System.currentTimeMillis();
        boolean pressed = mc.screen == null && mc.mouseHandler.isLeftPressed();
        if (pressed && !wasPressed) clicks.add(now);
        wasPressed = pressed;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        List<String> lines = new ArrayList<>();
        // FPS Boost only changes the number shown, not the real speed
        if (ON.contains("FPS Boost")) lines.add("FPS: " + mc.getFps() * 3 + " (visual boost)");
        else if (ON.contains("FPS Counter")) lines.add("FPS: " + mc.getFps());
        if (ON.contains("Coordinates")) lines.add("XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
        if (ON.contains("Compass")) lines.add("Facing: " + mc.player.getDirection().getName());
        if (ON.contains("Clock")) lines.add("Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (ON.contains("CPS Counter")) lines.add("CPS: " + clicks.size());
        if (ON.contains("Totem Counter")) lines.add("Totems: " + mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING));
        if (ON.contains("Off-Hand Warning") && !mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) lines.add("NO TOTEM IN OFF-HAND!");

        for (int i = 0; i < lines.size(); i++) g.drawString(mc.font, lines.get(i), 6, 6 + i * 12, 0xFF8FBC94);
    }
}
