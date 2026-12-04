package dev.nova;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class MenuScreen extends Screen {
    private static final List<String> CATEGORIES = List.of("Combat", "Movement", "Player", "Render");

    public MenuScreen() {
        super(Component.literal("Nova Client"));
    }

    @Override
    protected void init() {
        int w = Math.min(100, (width - 20) / 4 - 4);
        int left = (width - (w + 4) * 4) / 2;
        for (int c = 0; c < CATEGORIES.size(); c++) {
            int x = left + c * (w + 4);
            int y = 40;
            for (Module m : Modules.ALL) {
                if (!m.category.equals(CATEGORIES.get(c))) continue;
                addRenderableWidget(Button.builder(label(m), b -> {
                    Nova.toggle(m);
                    b.setMessage(label(m));
                }).bounds(x, y, w, 20).build());
                y += 22;
            }
        }
    }

    private static Component label(Module m) {
        return Component.literal((m.enabled ? "§a" : "§7") + m.name);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int w = Math.min(100, (width - 20) / 4 - 4);
        int left = (width - (w + 4) * 4) / 2;
        for (int c = 0; c < CATEGORIES.size(); c++)
            g.drawCenteredString(font, CATEGORIES.get(c), left + c * (w + 4) + w / 2, 27, 0xFFB388FF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
