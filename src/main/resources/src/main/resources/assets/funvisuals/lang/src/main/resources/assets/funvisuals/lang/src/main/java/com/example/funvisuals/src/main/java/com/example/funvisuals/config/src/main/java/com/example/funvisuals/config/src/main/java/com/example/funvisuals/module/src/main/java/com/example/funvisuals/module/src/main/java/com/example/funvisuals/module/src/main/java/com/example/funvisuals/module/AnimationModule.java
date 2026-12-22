package com.example.funvisuals.module;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.config.ModConfig.VisualSettings;
import com.example.funvisuals.util.SmoothValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

/**
 * Хранит прогресс анимаций (0..1).
 * update() вызывается каждый кадр из InGameHud.render, поэтому работает и при открытом GUI.
 */
public final class AnimationModule {

    private static final SmoothValue INVENTORY = new SmoothValue();
    private static final SmoothValue CHAT = new SmoothValue();
    private static final SmoothValue HOTBAR = new SmoothValue();

    private AnimationModule() {}

    public static void update(MinecraftClient client) {
        VisualSettings visual = ConfigManager.get().visual;
        float speed = visual.animations ? visual.animationSpeed : 10_000f; // мгновенно при выключении

        Screen screen = client.currentScreen;
        INVENTORY.update(screen instanceof HandledScreen<?> ? 1f : 0f, speed);
        CHAT.update(screen instanceof ChatScreen ? 1f : 0f, speed);
        HOTBAR.update(screen != null ? 1f : 0f, speed);
    }

    /** Открытие инвентаря: масштаб 0.9 → 1.0. */
    public static float inventoryProgress() {
        return INVENTORY.get();
    }

    /** Открытие чата: лог чата поднимается. */
    public static float chatProgress() {
        return CHAT.get();
    }

    /** Хотбар уезжает вниз при открытом GUI. */
    public static float hotbarProgress() {
        return HOTBAR.get();
    }
}
