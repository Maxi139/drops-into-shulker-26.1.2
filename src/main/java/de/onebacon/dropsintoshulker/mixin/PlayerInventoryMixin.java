package de.onebacon.dropsintoshulker.mixin;

import de.onebacon.dropsintoshulker.ShulkerBoxHelper;
import de.onebacon.dropsintoshulker.ShulkerInventoryWrapper;
import de.onebacon.dropsintoshulker.ShulkerInsertRules;
import de.onebacon.dropsintoshulker.ShulkerNotificationManager;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class PlayerInventoryMixin {
    @Shadow
    @Final
    public Player player;

    @Inject(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void dropsIntoShulker$add(ItemStack collected, CallbackInfoReturnable<Boolean> cir) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            // Not on the Server, this only happens when picking up lava for the first time in a singleplayer world ...
            return;
        }

        ItemStack offhandItem = player.getOffhandItem();
        ShulkerBoxBlockEntity shulkerBox = ShulkerBoxHelper.createBlockEntity(offhandItem);
        if (shulkerBox == null) {
            return; // Offhand is not a Shulker
        }

        // Fix for a dupe using carpet stackableShulkerBoxes
        if (offhandItem.getCount() > 1) {
            serverPlayer.sendSystemMessage(
                Component.translatable("message.drops-into-shulker.stacked_shulker")
                    .withStyle(ChatFormatting.RED),
                false
            );
            return;
        }

        ShulkerInsertRules.InsertDecision insertDecision = ShulkerInsertRules.evaluate(serverPlayer, offhandItem, collected);
        if (!insertDecision.allow()) {
            ShulkerNotificationManager.notifyRuleBlocked(serverPlayer, insertDecision.failureReason(), collected);
            return;
        }

        ShulkerInventoryWrapper wrapper = new ShulkerInventoryWrapper(shulkerBox);
        ShulkerInventoryWrapper.InsertResult insertResult = wrapper.addStack(collected);
        ItemStack remainder = insertResult.remainder();

        // Only update on change, to not trigger repeated writes for players trying to pick up an ItemStack with a full inventory
        if (insertResult.insertedCount() > 0) {
            ItemStack insertedStack = collected.copyWithCount(insertResult.insertedCount());
            offhandItem.set(DataComponents.CONTAINER, ShulkerBoxHelper.getContainerContents(shulkerBox));
            //Award Advancements if something got picked up.
            CriteriaTriggers.INVENTORY_CHANGED.trigger(serverPlayer, player.getInventory(), collected);
            collected.setCount(remainder.getCount());
            ShulkerNotificationManager.notifyInserted(serverPlayer, offhandItem, insertedStack);
            ShulkerNotificationManager.handleOffhandCheck(serverPlayer);
        } else if (insertResult.failureReason() != null) {
            ShulkerNotificationManager.notifyInsertFailure(serverPlayer, insertResult.failureReason(), collected);
        }

        // Returns true to play animation, increase stats, etc ...
        // Yes, this will not play an animation or increase stats when the stack is not picked up entirely,
        // this is consistent with a vanilla bug. (MC-120643)
        if (remainder.isEmpty()) {
            cir.setReturnValue(true);
        }
    }
}
