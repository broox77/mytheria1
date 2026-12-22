package com.example.funvisuals.module;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.config.ModConfig.HudSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Locale;

/** HUD: таймеры кулдаунов над хотбаром и здоровье цели под прицелом. */
public final class HudModule {

    private HudModule() {}

    public static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;

        HudSettings hud = ConfigManager.get().hud;
        if (hud.cooldowns) renderCooldowns(ctx, client, player);
        if (hud.healthIndicator) renderTargetHealth(ctx, client);
    }

    private static void renderCooldowns(DrawContext ctx, MinecraftClient client, ClientPlayerEntity player) {
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int hotbarLeft = screenW / 2 - 91;
        int barY = screenH - 26;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            // Возвращает оставшуюся долю кулдауна: 1.0 → только начался, 0.0 → готово
            float remaining = player.getItemCooldownManager().getCooldownProgress(stack, 0f);
            if (remaining <= 0f) continue;

            int x = hotbarLeft + 3 + i * 20;
            ctx.fill(x, barY, x + 16, barY + 2, 0xAA000000);
            ctx.fill(x, barY, x + Math.round(16 * remaining), barY + 2, 0xFF55FFFF);
            ctx.drawCenteredTextWithShadow(client.textRenderer,
                    Text.literal(Math.round(remaining * 100) + "%"),
                    x + 8, barY - 9, 0xFFFFFF);
        }
    }

    private static void renderTargetHealth(DrawContext ctx, MinecraftClient client) {
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity living)) return;
        if (living == client.player || !living.isAlive()) return;

        float hp = living.getHealth();
        float max = living.getMaxHealth();
        float ratio = max > 0 ? hp / max : 0f;
        int color = ratio > 0.6f ? 0x55FF55 : ratio > 0.3f ? 0xFFFF55 : 0xFF5555;

        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2 + 12;
        String text = String.format(Locale.ROOT, "HP %.1f / %.1f", hp, max);
        ctx.drawCenteredTextWithShadow(client.textRenderer, Text.literal(text), cx, cy, color);
    }
}
