package de.onebacon.dropsintoshulker.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.onebacon.dropsintoshulker.DropsIntoShulker;
import de.onebacon.dropsintoshulker.DropsIntoShulkerConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

public final class DropsIntoShulkerClient implements ClientModInitializer {

    private static final KeyMapping TOGGLE_AUTO_INSERT = KeyMappingHelper.registerKeyMapping(new KeyMapping(
        "key.drops-into-shulker.toggle_auto_insert",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_UNKNOWN,
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath(DropsIntoShulker.MOD_ID, "controls"))
    ));

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_AUTO_INSERT.consumeClick()) {
                boolean enabled = DropsIntoShulkerConfig.toggleAutoInsertEnabled();
                showLocalMessage(
                    client,
                    Component.translatable(enabled
                        ? "message.drops-into-shulker.auto_insert_enabled"
                        : "message.drops-into-shulker.auto_insert_disabled"),
                    true
                );
            }
        });
    }

    public static KeyMapping getToggleAutoInsertKey() {
        return TOGGLE_AUTO_INSERT;
    }

    public static void showLocalMessage(Minecraft minecraft, Component message, boolean playSound) {
        showLocalMessage(
            minecraft,
            message,
            playSound,
            DropsIntoShulkerConfig.getNotificationDisplayMode(),
            DropsIntoShulkerConfig.isSoundEnabled()
        );
    }

    public static void showLocalMessage(
        Minecraft minecraft,
        Component message,
        boolean playSound,
        DropsIntoShulkerConfig.NotificationDisplayMode displayMode,
        boolean soundEnabled
    ) {
        if (minecraft == null || minecraft.player == null) {
            return;
        }

        switch (displayMode) {
            case CHAT -> minecraft.player.sendSystemMessage(message);
            case ACTIONBAR -> minecraft.gui.setOverlayMessage(message, false);
            case BOTH -> {
                minecraft.player.sendSystemMessage(message);
                minecraft.gui.setOverlayMessage(message, false);
            }
            case OFF -> {
            }
        }

        if (playSound && soundEnabled) {
            minecraft.player.playSound(SoundEvents.CHEST_OPEN, 0.35F, 1.0F);
        }
    }
}
