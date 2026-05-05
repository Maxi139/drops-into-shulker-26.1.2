package de.onebacon.dropsintoshulker;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public final class ShulkerNotificationManager {

    private static final double EPSILON = 1.0E-6D;
    private static final double FULL_THRESHOLD = 100.0D;
    private static final long MESSAGE_COOLDOWN_TICKS = 20L;

    private static final Map<UUID, OffhandState> LAST_OBSERVED_OFFHAND = new HashMap<>();
    private static final Map<UUID, StatusMessage> LAST_STATUS_MESSAGE = new HashMap<>();
    private static final Map<UUID, PickupHintState> PICKUP_HINT_STATES = new HashMap<>();

    private ShulkerNotificationManager() {
    }

    public static void handleOffhandCheck(ServerPlayer player) {
        ItemStack offhandItem = player.getOffhandItem();
        if (offhandItem.isEmpty() || offhandItem.getCount() > 1) {
            clearState(player);
            return;
        }

        ShulkerBoxBlockEntity shulkerBox = ShulkerBoxHelper.createBlockEntity(offhandItem);
        if (shulkerBox == null) {
            clearState(player);
            return;
        }

        resetPickupHintStateIfNeeded(player, offhandItem);

        double fillPercentage = ShulkerBoxHelper.getFillPercentage(shulkerBox);
        double reachedThreshold = getHighestReachedThreshold(fillPercentage, DropsIntoShulkerConfig.getNotificationThresholds());
        OffhandState previousState = LAST_OBSERVED_OFFHAND.get(player.getUUID());
        boolean snapshotChanged = previousState == null || !isSameStackSnapshot(offhandItem, previousState.snapshot());
        double previousThreshold = previousState == null ? 0.0D : previousState.reachedThreshold();

        if (shouldNotifyThreshold(snapshotChanged, previousThreshold, reachedThreshold)) {
            sendConfiguredMessage(
                player,
                Component.translatable(
                    "message.drops-into-shulker.threshold_reached",
                    DropsIntoShulkerConfig.formatThreshold(reachedThreshold)
                ),
                true,
                "threshold:" + DropsIntoShulkerConfig.formatThreshold(reachedThreshold)
            );
        }

        LAST_OBSERVED_OFFHAND.put(player.getUUID(), new OffhandState(offhandItem.copy(), reachedThreshold));
    }

    public static void notifyInserted(ServerPlayer player, ItemStack offhandItem, ItemStack insertedStack) {
        DropsIntoShulkerConfig.PickupHintMode pickupHintMode = DropsIntoShulkerConfig.getPickupHintMode();
        if (pickupHintMode == DropsIntoShulkerConfig.PickupHintMode.OFF) {
            return;
        }

        resetPickupHintStateIfNeeded(player, offhandItem);
        PickupHintState state = PICKUP_HINT_STATES.computeIfAbsent(player.getUUID(), ignored -> new PickupHintState(offhandItem.copy()));
        String itemKey = BuiltInRegistries.ITEM.getKey(insertedStack.getItem()).toString();
        int previousCount = state.insertedCounts().getOrDefault(itemKey, 0);
        int newCount = previousCount + insertedStack.getCount();
        state.insertedCounts().put(itemKey, newCount);

        int step = pickupHintMode.step();
        if (step <= 0 || newCount / step == previousCount / step) {
            return;
        }

        sendConfiguredMessage(
            player,
            Component.translatable(
                "message.drops-into-shulker.item_inserted_summary",
                (newCount / step) * step,
                insertedStack.getHoverName()
            ),
            false,
            null
        );
    }

    public static void notifyRuleBlocked(ServerPlayer player, ShulkerInsertRules.FailureReason failureReason, ItemStack collected) {
        if (!DropsIntoShulkerConfig.isBlockedHintEnabled()) {
            return;
        }

        switch (failureReason) {
            case FILTER_BLOCKED -> sendConfiguredMessage(
                player,
                Component.translatable("message.drops-into-shulker.filter_blocked", collected.getHoverName()),
                true,
                "filter:" + BuiltInRegistries.ITEM.getKey(collected.getItem())
            );
            case NAMED_SHULKER_REQUIRED -> sendConfiguredMessage(
                player,
                Component.translatable("message.drops-into-shulker.named_shulker_required"),
                true,
                "named-shulker-required"
            );
            case SHULKER_COLOR_BLOCKED -> sendConfiguredMessage(
                player,
                Component.translatable("message.drops-into-shulker.color_blocked"),
                true,
                "color-blocked"
            );
            default -> {
            }
        }
    }

    public static void notifyInsertFailure(ServerPlayer player, ShulkerInsertRules.FailureReason failureReason, ItemStack collected) {
        if (!DropsIntoShulkerConfig.isBlockedHintEnabled()) {
            return;
        }

        switch (failureReason) {
            case SHULKER_FULL -> sendConfiguredMessage(
                player,
                Component.translatable("message.drops-into-shulker.shulker_full"),
                true,
                "shulker-full:" + BuiltInRegistries.ITEM.getKey(collected.getItem())
            );
            case SHULKER_INCOMPATIBLE -> sendConfiguredMessage(
                player,
                Component.translatable("message.drops-into-shulker.item_incompatible", collected.getHoverName()),
                true,
                "shulker-incompatible:" + BuiltInRegistries.ITEM.getKey(collected.getItem())
            );
            default -> {
            }
        }
    }

    private static boolean shouldNotifyThreshold(boolean snapshotChanged, double previousThreshold, double reachedThreshold) {
        if (reachedThreshold <= EPSILON) {
            return false;
        }

        if (reachedThreshold + EPSILON < FULL_THRESHOLD) {
            return reachedThreshold > previousThreshold + EPSILON;
        }

        return snapshotChanged || reachedThreshold > previousThreshold + EPSILON;
    }

    private static void sendConfiguredMessage(ServerPlayer player, Component message, boolean playSound, String throttleKey) {
        if (throttleKey != null && isThrottled(player, throttleKey)) {
            return;
        }

        switch (DropsIntoShulkerConfig.getNotificationDisplayMode()) {
            case CHAT -> player.sendSystemMessage(message, false);
            case ACTIONBAR -> player.sendOverlayMessage(message);
            case BOTH -> {
                player.sendSystemMessage(message, false);
                player.sendOverlayMessage(message);
            }
            case OFF -> {
            }
        }

        if (playSound && DropsIntoShulkerConfig.isSoundEnabled()) {
            player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.CHEST_OPEN),
                SoundSource.PLAYERS,
                player.getX(),
                player.getY(),
                player.getZ(),
                0.35F,
                1.0F,
                player.getRandom().nextLong()
            ));
        }

        if (throttleKey != null) {
            LAST_STATUS_MESSAGE.put(player.getUUID(), new StatusMessage(throttleKey, player.level().getGameTime()));
        }
    }

    private static boolean isThrottled(ServerPlayer player, String throttleKey) {
        StatusMessage lastMessage = LAST_STATUS_MESSAGE.get(player.getUUID());
        if (lastMessage == null) {
            return false;
        }

        long currentTime = player.level().getGameTime();
        return lastMessage.key().equals(throttleKey) && currentTime - lastMessage.gameTime() < MESSAGE_COOLDOWN_TICKS;
    }

    private static void clearState(ServerPlayer player) {
        LAST_OBSERVED_OFFHAND.remove(player.getUUID());
        PICKUP_HINT_STATES.remove(player.getUUID());
    }

    private static boolean isSameStackSnapshot(ItemStack first, ItemStack second) {
        if (first == null || second == null) {
            return first == second;
        }

        return first.getCount() == second.getCount() && ItemStack.isSameItemSameComponents(first, second);
    }

    private static double getHighestReachedThreshold(double fillPercentage, List<Double> thresholds) {
        double highestReached = 0.0D;
        for (double threshold : thresholds) {
            if (fillPercentage + EPSILON >= threshold) {
                highestReached = threshold;
            } else {
                break;
            }
        }
        return highestReached;
    }

    private static void resetPickupHintStateIfNeeded(ServerPlayer player, ItemStack offhandItem) {
        PickupHintState state = PICKUP_HINT_STATES.get(player.getUUID());
        if (state == null) {
            PICKUP_HINT_STATES.put(player.getUUID(), new PickupHintState(offhandItem.copy()));
            return;
        }

        if (!isSameStackSnapshot(offhandItem, state.shulkerSnapshot())) {
            PICKUP_HINT_STATES.put(player.getUUID(), new PickupHintState(offhandItem.copy()));
        }
    }

    private record OffhandState(ItemStack snapshot, double reachedThreshold) {
    }

    private record StatusMessage(String key, long gameTime) {
    }

    private static final class PickupHintState {
        private final ItemStack shulkerSnapshot;
        private final Map<String, Integer> insertedCounts = new LinkedHashMap<>();

        private PickupHintState(ItemStack shulkerSnapshot) {
            this.shulkerSnapshot = shulkerSnapshot;
        }

        public ItemStack shulkerSnapshot() {
            return this.shulkerSnapshot;
        }

        public Map<String, Integer> insertedCounts() {
            return this.insertedCounts;
        }
    }
}
