package com.example.funvisuals.mixin;

import com.example.funvisuals.module.AnimationModule;
import com.example.funvisuals.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    /** Один раз за кадр обновляем все анимации. */
    @Inject(method = "render", at = @At("HEAD"))
    private void funvisuals$animationTick(DrawContext context, CallbackInfo ci) {
        AnimationModule.update(MinecraftClient.getInstance());
    }

    /** Кастомный HUD рисуем поверх остальных элементов. */
    @Inject(method = "render", at = @At("TAIL"))
    private void funvisuals$hudTail(DrawContext context, CallbackInfo ci) {
        HudModule.render(context);
    }

    /** Хотбар уезжает вниз при открытом GUI. */
    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void funvisuals$hotbarHead(DrawContext context, CallbackInfo ci) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        float p = AnimationModule.hotbarProgress();
        if (p > 0.001f) {
            matrices.translate(0f, p * 40f, 0f);
        }
    }

    @Inject(method = "renderHotbar", at = @At("TAIL"))
    private void funvisuals$hotbarTail(DrawContext context, CallbackInfo ci) {
        context.getMatrices().pop();
    }
}
