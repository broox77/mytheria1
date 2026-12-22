package com.example.funvisuals.config;

import java.util.ArrayList;
import java.util.List;

/** Структура config/funvisuals.json. Все поля public — Gson заполняет их сам. */
public final class ModConfig {

    public AutoSwapSettings autoSwap = new AutoSwapSettings();
    public VisualSettings visual = new VisualSettings();
    public HudSettings hud = new HudSettings();

    public enum SwapMode {
        /** Свап предмета в оффхенде (F-слот). */
        OFFHAND,
        /** Свап предмета в выбранный слот хотбара. */
        SELECTED_HOTBAR,
        /** Свап предмета в слот нагрудника (например, элитры ↔ нагрудник). */
        ARMOR_CHEST
    }

    public static final class AutoSwapSettings {
        public boolean enabled = true;
        public SwapMode mode = SwapMode.OFFHAND;
        /** Циклический список. По нажатию переходим к следующему предмету, который есть в инвентаре. */
        public List<String> items = new ArrayList<>(List.of(
                "minecraft:totem_of_undying",
                "minecraft:elytra"
        ));
    }

    public static final class VisualSettings {
        // Custom Hand: смещение рук от первого лица
        public boolean customHand = true;
        public float handOffsetX = 0f;
        public float handOffsetY = 0f;
        public float handOffsetZ = 0f;

        // ViewModel: положение и масштаб предмета в руке
        public boolean viewModel = true;
        public float viewModelX = 0f;
        public float viewModelY = 0f;
        public float viewModelZ = 0f;
        public float viewModelScale = 1f;

        // Hit Color: цвет частиц удара (hex)
        public boolean hitColor = true;
        public String hitColorHex = "#FF3333";

        // Fullbright
        public boolean fullbright = false;

        // Aspect Ratio: <1 сжимает по горизонтали, >1 растягивает
        public boolean aspectRatio = false;
        public float aspectScaleX = 1f;

        // Animations
        public boolean animations = true;
        public float animationSpeed = 10f;
    }

    public static final class HudSettings {
        public boolean cooldowns = true;
        public boolean healthIndicator = true;
    }
}
