package dev.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class Modules {
    static final Module KILL_AURA = new Module("KillAura", "Combat", GLFW.GLFW_KEY_R) {
        @Override public void tick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (mc.screen != null || p.getAttackStrengthScale(0f) < 1f) return;
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Enemy && e instanceof LivingEntity l && l.isAlive()
                        && p.distanceTo(e) <= 3.5f && p.hasLineOfSight(e)) {
                    mc.gameMode.attack(p, e);
                    p.swing(InteractionHand.MAIN_HAND);
                    break;
                }
            }
        }
    };

    static final Module AUTO_TOTEM = new Module("AutoTotem", "Combat", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (mc.screen != null || p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
            for (int slot = 9; slot < 45; slot++) {
                if (p.inventoryMenu.getSlot(slot).getItem().is(Items.TOTEM_OF_UNDYING)) {
                    mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, slot, 40, ClickType.SWAP, p);
                    break;
                }
            }
        }
    };

    static final Module FLIGHT = new Module("Flight", "Movement", GLFW.GLFW_KEY_G) {
        @Override public void tick(Minecraft mc) {
            mc.player.getAbilities().mayfly = true;
        }
        @Override public void disable(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.isCreative() && !p.isSpectator()) {
                p.getAbilities().mayfly = false;
                p.getAbilities().flying = false;
            }
        }
    };

    static final Module SPRINT = new Module("AutoSprint", "Movement", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) {
            if (mc.options.keyUp.isDown() && !mc.player.horizontalCollision && !mc.player.isShiftKeyDown())
                mc.player.setSprinting(true);
        }
    };

    static final Module STEP = new Module("Step", "Movement", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) { setStep(mc, 1.0); }
        @Override public void disable(Minecraft mc) { setStep(mc, 0.6); }
        private void setStep(Minecraft mc, double v) {
            AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
            if (a != null) a.setBaseValue(v);
        }
    };

    static final Module SPIDER = new Module("Spider", "Movement", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) {
            if (!mc.player.horizontalCollision) return;
            Vec3 v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(v.x, 0.2, v.z);
        }
    };

    static final Module GLIDE = new Module("Glide", "Movement", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) {
            LocalPlayer p = mc.player;
            Vec3 v = p.getDeltaMovement();
            if (!p.onGround() && !p.getAbilities().flying && v.y < -0.1)
                p.setDeltaMovement(v.x, -0.1, v.z);
        }
    };

    static final Module NO_FALL = new Module("NoFall", "Player", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) {
            if (mc.player.fallDistance > 2 && !mc.player.isFallFlying())
                mc.player.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, mc.player.horizontalCollision));
        }
    };

    static final Module AUTO_RESPAWN = new Module("AutoRespawn", "Player", GLFW.GLFW_KEY_UNKNOWN) {
        @Override public void tick(Minecraft mc) {
            if (mc.screen instanceof DeathScreen) {
                mc.player.respawn();
                mc.setScreen(null);
            }
        }
    };

    static final Module FULLBRIGHT = new Module("Fullbright", "Render", GLFW.GLFW_KEY_B) {
        @Override public void tick(Minecraft mc) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
        }
        @Override public void disable(Minecraft mc) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    };

    static final Module COORDS = new Module("Coords", "Render", GLFW.GLFW_KEY_UNKNOWN);

    public static final List<Module> ALL = List.of(KILL_AURA, AUTO_TOTEM, FLIGHT, SPRINT, STEP, SPIDER, GLIDE,
            NO_FALL, AUTO_RESPAWN, FULLBRIGHT, Nova.ESP, COORDS);
}
