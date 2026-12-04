package dev.nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Nova implements ClientModInitializer {
    public static final Module ESP = new Module("ESP", "Render", GLFW.GLFW_KEY_UNKNOWN);
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");
    private boolean menuWasDown;

    @Override
    public void onInitializeClient() {
        load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nova", "hud"), (g, delta) -> hud(g));
    }

    private void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        boolean menu = down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (menu && !menuWasDown && mc.screen == null) mc.setScreen(new MenuScreen());
        menuWasDown = menu;
        for (Module m : Modules.ALL) {
            boolean d = m.key != GLFW.GLFW_KEY_UNKNOWN && down(mc, m.key);
            if (d && !m.wasDown && mc.screen == null) toggle(m);
            m.wasDown = d;
            if (m.enabled) m.tick(mc);
        }
    }

    private static boolean down(Minecraft mc, int key) {
        return GLFW.glfwGetKey(mc.getWindow().handle(), key) == GLFW.GLFW_PRESS;
    }

    static void toggle(Module m) {
        Minecraft mc = Minecraft.getInstance();
        m.enabled = !m.enabled;
        if (!m.enabled && mc.player != null) m.disable(mc);
        save();
    }

    private void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        int y = 4;
        g.drawString(mc.font, "Nova", 4, y, 0xFFB388FF, true);
        for (Module m : Modules.ALL) {
            if (m.enabled) g.drawString(mc.font, m.name, 4, y += 10, 0xFFFFFFFF, true);
        }
        if (Modules.COORDS.enabled) {
            String pos = String.format("XYZ %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            g.drawString(mc.font, pos, 4, y + 14, 0xFF80FFEA, true);
        }
    }

    private static void load() {
        if (!Files.exists(CONFIG)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(CONFIG)) {
            p.load(r);
        } catch (IOException e) {
            return;
        }
        for (Module m : Modules.ALL) m.enabled = Boolean.parseBoolean(p.getProperty(m.name));
    }

    private static void save() {
        Properties p = new Properties();
        for (Module m : Modules.ALL) p.setProperty(m.name, String.valueOf(m.enabled));
        try (Writer w = Files.newBufferedWriter(CONFIG)) {
            p.store(w, "Nova Client");
        } catch (IOException e) {
            System.err.println("Nova: could not save config: " + e.getMessage());
        }
    }
}
