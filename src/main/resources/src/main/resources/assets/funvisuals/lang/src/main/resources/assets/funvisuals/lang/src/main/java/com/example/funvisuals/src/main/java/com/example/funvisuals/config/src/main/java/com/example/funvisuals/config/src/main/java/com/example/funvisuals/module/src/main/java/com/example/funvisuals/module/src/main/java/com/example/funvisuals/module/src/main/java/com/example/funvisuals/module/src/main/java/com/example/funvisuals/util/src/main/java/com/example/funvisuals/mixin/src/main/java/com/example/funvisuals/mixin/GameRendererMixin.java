package com.example.funvisuals.mixin;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.config.ModConfig.VisualSettings;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    /**
     * Aspect Ratio: умножаем проекционную матрицу на масштаб по X.
     * Изображение растягивается (>1) или сжимается (<1) по горизонтали.
     */
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void funvisuals$aspectRatio(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        VisualSettings v = ConfigManager.get().visual;
        if (!v.aspectRatio || Math.abs(v.aspectScaleX - 1f) < 1e-3f) return;

        Matrix4f stretched = new Matrix4f(cir.getReturnValue()).scale(v.aspectScaleX, 1f, 1f);
        cir.setReturnValue(stretched);
    }
}
