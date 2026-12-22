package com.example.funvisuals.mixin;

import com.example.funvisuals.module.AnimationModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void funvisuals$openHead(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();

        float p = AnimationModule.inventoryProgress();
        if (p < 0.999f) {
            MinecraftClient client = MinecraftClient.getInstance();
            float cx = client.getWindow().getScaledWidth() / 2f;
            float cy = client.getWindow().getScaledHeight() / 2f;
            float s = 0.9f + 0.1f * p;

            matrices.translate(cx, cy, 0f);
            matrices.scale(s, s, 1f);
            matrices.translate(-cx, -cy, 0f);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void funvisuals$openTail(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        context.getMatrices().pop();
    }
}
