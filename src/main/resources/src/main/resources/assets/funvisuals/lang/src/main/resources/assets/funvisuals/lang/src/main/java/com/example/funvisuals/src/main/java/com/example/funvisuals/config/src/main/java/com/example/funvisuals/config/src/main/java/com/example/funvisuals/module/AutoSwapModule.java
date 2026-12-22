package com.example.funvisuals.module;

import com.example.funvisuals.config.ConfigManager;
import com.example.funvisuals.config.ModConfig.AutoSwapSettings;
import com.example.funvisuals.config.ModConfig.SwapMode;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * AutoSwap: по нажатию клавиши переключает целевой слот на следующий предмет из цикла.
 * Пример: тотем в оффхенде → нажали → элитры → нажали → тотем.
 *
 * Слоты PlayerScreenHandler: 5–8 броня, 9–35 инвентарь, 36–44 хотбар, 45 оффхенд.
 * Свап выполняется теми же пакетами, что и обычные действия игрока (клик по слоту).
 */
public final class AutoSwapModule {

    private static final int OFFHAND_BUTTON = 40; // кнопка SWAP для оффхенда
    private static final int CHEST_SLOT = 6;
    private static final int OFFHAND_SLOT = 45;
    private static final int HOTBAR_FIRST_SLOT = 36;
    private static final int MAIN_FIRST_SLOT = 9;
    private static final int MAIN_LAST_SLOT = 45;

    private static KeyBinding swapKey;

    private AutoSwapModule() {}

    public static void init() {
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.funvisuals.autoswap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.funvisuals"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(AutoSwapModule::onTick);
    }

    private static void onTick(MinecraftClient client) {
        boolean pressed = false;
        while (swapKey.wasPressed()) pressed = true;

        if (pressed && ConfigManager.get().autoSwap.enabled) {
            performSwap(client);
        }
    }

    private static void performSwap(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientPlayerInteractionManager im = client.interactionManager;
        // Не свапаем, когда открыт любой GUI, чтобы не конфликтовать с ним
        if (player == null || im == null || client.currentScreen != null) return;

        AutoSwapSettings settings = ConfigManager.get().autoSwap;
        List<Item> cycle = resolveItems(settings.items);
        if (cycle.size() < 2) return;

        ScreenHandler handler = player.playerScreenHandler;
        int targetId = targetSlotId(settings.mode, player);
        Slot target = handler.getSlot(targetId);

        Item current = target.getStack().getItem();
        int currentIndex = cycle.indexOf(current); // -1, если текущего предмета нет в цикле

        // Ищем следующий предмет в цикле, который реально есть в инвентаре и подходит слоту
        for (int step = 1; step <= cycle.size(); step++) {
            Item wanted = cycle.get(Math.floorMod(currentIndex + step, cycle.size()));
            if (wanted == current) continue;

            int source = findSource(handler, target, targetId, wanted);
            if (source != -1) {
                doSwap(im, handler, player, settings.mode, source, targetId);
                return;
            }
        }
    }

    private static int targetSlotId(SwapMode mode, PlayerEntity player) {
        return switch (mode) {
            case OFFHAND -> OFFHAND_SLOT;
            case SELECTED_HOTBAR -> HOTBAR_FIRST_SLOT + player.getInventory().selectedSlot;
            case ARMOR_CHEST -> CHEST_SLOT;
        };
    }

    private static int findSource(ScreenHandler handler, Slot target, int targetId, Item wanted) {
        for (int id = MAIN_FIRST_SLOT; id <= MAIN_LAST_SLOT; id++) {
            if (id == targetId) continue;
            ItemStack stack = handler.getSlot(id).getStack();
            if (stack.isOf(wanted) && target.canInsert(stack)) {
                return id;
            }
        }
        return -1;
    }

    private static void doSwap(ClientPlayerInteractionManager im, ScreenHandler handler,
                               PlayerEntity player, SwapMode mode, int source, int target) {
        int syncId = handler.syncId;
        switch (mode) {
            case OFFHAND -> im.clickSlot(syncId, source, OFFHAND_BUTTON, SlotActionType.SWAP, player);
            case SELECTED_HOTBAR -> im.clickSlot(syncId, source,
                    player.getInventory().selectedSlot, SlotActionType.SWAP, player);
            case ARMOR_CHEST -> {
                // Нет прямого SWAP для брони: переносим через курсор (3 клика, курсор пуст до и после)
                im.clickSlot(syncId, source, 0, SlotActionType.PICKUP, player);
                im.clickSlot(syncId, target, 0, SlotActionType.PICKUP, player);
                im.clickSlot(syncId, source, 0, SlotActionType.PICKUP, player);
            }
        }
    }

    private static List<Item> resolveItems(List<String> ids) {
        List<Item> result = new ArrayList<>();
        for (String id : ids) {
            Identifier identifier = Identifier.tryParse(id);
            if (identifier == null) continue;
            Item item = Registries.ITEM.get(identifier);
            if (item != Items.AIR && !result.contains(item)) {
                result.add(item);
            }
        }
        return result;
    }
}
