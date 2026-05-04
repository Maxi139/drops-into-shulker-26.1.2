package de.onebacon.dropsintoshulker.mixin;


import de.onebacon.dropsintoshulker.ShulkerInventoryWrapper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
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
        Block offhandBlock = Block.byItem(offhandItem.getItem());

        if (!(offhandBlock instanceof ShulkerBoxBlock shulkerBoxBlock)) {
            return; // Offhand is not a Shulker
        }

        // Fix for a dupe using carpet stackableShulkerBoxes
        if (offhandItem.getCount() > 1) {
            serverPlayer.sendSystemMessage(
                Component.literal("Drops-Into-Shulker only works with non-stacked shulker boxes.")
                    .withStyle(ChatFormatting.RED),
                true
            );
            return;
        }

        ShulkerBoxBlockEntity shulkerBox = (ShulkerBoxBlockEntity) shulkerBoxBlock.newBlockEntity(
            BlockPos.ZERO,
            offhandBlock.defaultBlockState()
        );
        // Unfortunately the components do not survive (ItemStack -> Block -> BlockEntity). Read them in again.
        shulkerBox.applyComponentsFromItemStack(offhandItem);

        ShulkerInventoryWrapper wrapper = new ShulkerInventoryWrapper(shulkerBox);
        ItemStack remainder = wrapper.addStack(collected);

        // Only update on change, to not trigger repeated writes for players trying to pick up an ItemStack with a full inventory
        if (remainder.getCount() != collected.getCount()) {
            offhandItem.set(DataComponents.CONTAINER, getContainerContents(shulkerBox));
            //Award Advancements if something got picked up.
            CriteriaTriggers.INVENTORY_CHANGED.trigger(serverPlayer, player.getInventory(), collected);
            collected.setCount(remainder.getCount());
        }

        // Returns true to play animation, increase stats, etc ...
        // Yes, this will not play an animation or increase stats when the stack is not picked up entirely,
        // this is consistent with a vanilla bug. (MC-120643)
        if (remainder.isEmpty()) {
            cir.setReturnValue(true);
        }
    }

    private static ItemContainerContents getContainerContents(ShulkerBoxBlockEntity shulkerBox) {
        List<ItemStack> items = new ArrayList<>(shulkerBox.getContainerSize());
        for (int i = 0; i < shulkerBox.getContainerSize(); i++) {
            items.add(shulkerBox.getItem(i).copy());
        }
        return ItemContainerContents.fromItems(items);
    }
}
