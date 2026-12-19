package com.mypulse;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class MyPulseClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    private static final Set<Integer> triggeredDeaths = new HashSet<>();

    @Override
    public void onInitializeClient() {
        PulseConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mypulsevisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mypulsevisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (openMenuKey.wasPressed()) {
                client.setScreen(new PulseMenuScreen(client.currentScreen));
            }

            if (PulseConfig.INSTANCE.fullbright) {
                client.options.getGamma().setValue(16.0);
            }

            if (PulseConfig.INSTANCE.killEffects) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity instanceof LivingEntity living && entity != client.player) {
                        if (living.deathTime == 1 && !triggeredDeaths.contains(living.getId())) {
                            triggeredDeaths.add(living.getId());
                            spawnKillParticles(client, living);
                        }
                    }
                }
                if (triggeredDeaths.size() > 200) {
                    triggeredDeaths.clear();
                }
            }
        });
    }

    private void spawnKillParticles(net.minecraft.client.MinecraftClient client, LivingEntity target) {
        ParticleEffect type = switch (PulseConfig.INSTANCE.killEffectType) {
            case 1 -> ParticleTypes.HEART;
            case 2 -> ParticleTypes.END_ROD;
            default -> ParticleTypes.CRIT;
        };

        for (int i = 0; i < 35; i++) {
            double ox = (client.world.random.nextDouble() - 0.5) * 1.2;
            double oy = client.world.random.nextDouble() * target.getHeight();
            double oz = (client.world.random.nextDouble() - 0.5) * 1.2;
            double vx = (client.world.random.nextDouble() - 0.5) * 0.35;
            double vy = client.world.random.nextDouble() * 0.35;
            double vz = (client.world.random.nextDouble() - 0.5) * 0.35;
            client.world.addParticle(type, target.getX() + ox, target.getY() + oy, target.getZ() + oz, vx, vy, vz);
        }
    }
}
