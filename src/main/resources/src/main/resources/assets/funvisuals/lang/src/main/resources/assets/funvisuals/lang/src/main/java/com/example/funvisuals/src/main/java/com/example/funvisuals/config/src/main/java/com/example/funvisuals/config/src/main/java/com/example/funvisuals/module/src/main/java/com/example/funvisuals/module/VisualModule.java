package com.example.funvisuals.module;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.config.ModConfig.VisualSettings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Fullbright и Hit Color.
 * Custom Hand, ViewModel и Aspect Ratio реализованы миксинами.
 */
public final class VisualModule {

    private static boolean fullbrightActive = false;

    private VisualModule() {}

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(VisualModule::onTick);
        AttackEntityCallback.EVENT.register(VisualModule::onAttack);
    }

    private static void onTick(MinecraftClient client) {
        tickFullbright(client);
    }

    /**
     * Fullbright через клиентский эффект Ночного зрения: без иконки и частиц,
     * продлевается каждый тик. Реальный эффект с иконкой не перезаписывается.
     */
    private static void tickFullbright(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        boolean enabled = ConfigManager.get().visual.fullbright;
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);

        if (enabled) {
            if (current == null || (!current.shouldShowIcon() && current.getDuration() < 200)) {
                player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            }
            fullbrightActive = true;
        } else if (fullbrightActive) {
            if (current != null && !current.shouldShowIcon()) {
                player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
            fullbrightActive = false;
        }
    }

    /** Hit Color: при ударе спавним частицы выбранного цвета на теле цели. */
    private static ActionResult onAttack(PlayerEntity player, net.minecraft.world.World world,
                                         Hand hand, Entity entity, EntityHitResult hitResult) {
        MinecraftClient client = MinecraftClient.getInstance();
        VisualSettings visual = ConfigManager.get().visual;
        if (!visual.hitColor || player != client.player || client.particleManager == null) {
            return ActionResult.PASS;
        }

        int rgb = parseColor(visual.hitColorHex, 0xFF3333);
        DustParticleEffect effect = new DustParticleEffect(rgb, 1.0f);

        Box box = entity.getBoundingBox();
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < 12; i++) {
            double x = box.minX + rnd.nextDouble() * (box.maxX - box.minX);
            double y = box.minY + rnd.nextDouble() * (box.maxY - box.minY);
            double z = box.minZ + rnd.nextDouble() * (box.maxZ - box.minZ);
            client.particleManager.addParticle(effect, x, y, z, 0.0, 0.03, 0.0);
        }
        return ActionResult.PASS;
    }

    private static int parseColor(String hex, int fallback) {
        try {
            return Integer.parseInt(hex.replace("#", ""), 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
