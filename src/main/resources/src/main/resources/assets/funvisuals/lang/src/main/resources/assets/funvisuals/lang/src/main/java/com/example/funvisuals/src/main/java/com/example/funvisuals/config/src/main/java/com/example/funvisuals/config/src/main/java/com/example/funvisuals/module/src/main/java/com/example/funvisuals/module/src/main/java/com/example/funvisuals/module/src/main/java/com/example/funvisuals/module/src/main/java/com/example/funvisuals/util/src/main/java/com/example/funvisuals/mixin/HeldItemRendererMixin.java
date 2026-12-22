package com.example.funvisuals.mixin;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.config.ModConfig.VisualSettings;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    /** Custom Hand: смещение рук. Инжект в TAIL, чтобы применилось поверх стандартного equip-offset. */
    @Inject(method = "applyEquipOffset", at = @At("TAIL"))
    private void funvisuals$customHand(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        VisualSettings v = ConfigManager.get().visual;
        if (!v.customHand) return;

        float side = arm == Arm.LEFT ? -1f : 1f; // X зеркалим для левой руки
        matrices.translate(v.handOffsetX * side, v.handOffsetY, v.handOffsetZ);
    }

    /** ViewModel: позиция и масштаб предмета (HEAD: push + transform). */
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void funvisuals$viewModelHead(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                                          boolean leftHanded, MatrixStack matrices, CallbackInfo ci) {
        VisualSettings v = ConfigManager.get().visual;
        if (!v.viewModel || !isFirstPerson(mode)) return;

        matrices.push();
        matrices.translate(v.viewModelX, v.viewModelY, v.viewModelZ);
        matrices.scale(v.viewModelScale, v.viewModelScale, v.viewModelScale);
    }

    /** ViewModel: откат матрицы (TAIL: pop). */
    @Inject(method = "renderItem", at = @At("TAIL"))
    private void funvisuals$viewModelTail(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                                          boolean leftHanded, MatrixStack matrices, CallbackInfo ci) {
        VisualSettings v = ConfigManager.get().visual;
        if (!v.viewModel || !isFirstPerson(mode)) return;

        matrices.pop();
    }

    private static boolean isFirstPerson(ModelTransformationMode mode) {
        return mode == ModelTransformationMode.FIRST_PERSON_RIGHT_HAND
                || mode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND;
    }
}
