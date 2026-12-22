package com.example.funvisuals.mixin;

import com.example.funvisuals.module.AnimationModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void funvisuals$chatHead(DrawContext context, CallbackInfo ci) {
        context.getMatrices().push();
        float p = AnimationModule.chatProgress();
        if (p > 0.001f) {
            // При открытии чата лог плавно поднимается над строкой ввода
            context.getMatrices().translate(0f, -p * 20f, 0f);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void funvisuals$chatTail(DrawContext context, CallbackInfo ci) {
        context.getMatrices().pop();
    }
}
