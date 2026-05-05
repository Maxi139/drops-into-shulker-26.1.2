package de.onebacon.dropsintoshulker;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ShulkerInsertRules {

    private ShulkerInsertRules() {
    }

    public static InsertDecision evaluate(ServerPlayer player, ItemStack offhandItem, ItemStack collected) {
        if (!DropsIntoShulkerConfig.isAutoInsertEnabled()) {
            return InsertDecision.rejected(FailureReason.AUTO_INSERT_DISABLED);
        }

        if (DropsIntoShulkerConfig.isOnlyWhenInventoryFull() && inventoryHasRoom(player.getInventory(), collected)) {
            return InsertDecision.rejected(FailureReason.INVENTORY_HAS_SPACE);
        }

        if (DropsIntoShulkerConfig.isOnlyNamedShulkers() && offhandItem.getCustomName() == null) {
            return InsertDecision.rejected(FailureReason.NAMED_SHULKER_REQUIRED);
        }

        List<String> allowedColors = DropsIntoShulkerConfig.getAllowedShulkerColors();
        if (!allowedColors.isEmpty()) {
            String shulkerColor = ShulkerBoxHelper.getShulkerColorName(offhandItem);
            if (shulkerColor == null || !allowedColors.contains(shulkerColor)) {
                return InsertDecision.rejected(FailureReason.SHULKER_COLOR_BLOCKED);
            }
        }

        DropsIntoShulkerConfig.ItemFilterMode filterMode = DropsIntoShulkerConfig.getFilterMode();
        if (filterMode == DropsIntoShulkerConfig.ItemFilterMode.OFF) {
            return InsertDecision.permitted();
        }

        boolean matchesFilter = matchesConfiguredFilter(collected, DropsIntoShulkerConfig.getFilterEntries());
        return switch (filterMode) {
            case WHITELIST -> matchesFilter ? InsertDecision.permitted() : InsertDecision.rejected(FailureReason.FILTER_BLOCKED);
            case BLACKLIST -> matchesFilter ? InsertDecision.rejected(FailureReason.FILTER_BLOCKED) : InsertDecision.permitted();
            case OFF -> InsertDecision.permitted();
        };
    }

    private static boolean inventoryHasRoom(Inventory inventory, ItemStack stack) {
        return inventory.getFreeSlot() != -1 || inventory.getSlotWithRemainingSpace(stack) != -1;
    }

    private static boolean matchesConfiguredFilter(ItemStack stack, List<String> entries) {
        if (entries.isEmpty()) {
            return false;
        }

        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (entries.contains(itemId)) {
            return true;
        }

        for (String entry : entries) {
            if (!entry.startsWith("#")) {
                continue;
            }

            Identifier identifier = Identifier.tryParse(entry.substring(1));
            if (identifier == null) {
                continue;
            }

            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, identifier);
            if (stack.getItem().builtInRegistryHolder().is(tagKey)) {
                return true;
            }
        }

        return false;
    }

    public record InsertDecision(boolean allow, FailureReason failureReason) {

        public static InsertDecision permitted() {
            return new InsertDecision(true, null);
        }

        public static InsertDecision rejected(FailureReason failureReason) {
            return new InsertDecision(false, failureReason);
        }
    }

    public enum FailureReason {
        AUTO_INSERT_DISABLED,
        INVENTORY_HAS_SPACE,
        FILTER_BLOCKED,
        NAMED_SHULKER_REQUIRED,
        SHULKER_COLOR_BLOCKED,
        SHULKER_INCOMPATIBLE,
        SHULKER_FULL
    }
}
