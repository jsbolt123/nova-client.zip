package dev.nova;

import net.minecraft.client.Minecraft;

public class Module {
    public final String name;
    public final String category;
    public int key;
    public boolean enabled;
    boolean wasDown;

    public Module(String name, String category, int key) {
        this.name = name;
        this.category = category;
        this.key = key;
    }

    public void tick(Minecraft mc) {}

    public void disable(Minecraft mc) {}
}
