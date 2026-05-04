package de.onebacon.dropsintoshulker;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/**
 * Minimal helper around a shulker block entity to merge picked-up stacks into its contents.
 */
public final class ShulkerInventoryWrapper {

    private final ShulkerBoxBlockEntity parent;

    public ShulkerInventoryWrapper(ShulkerBoxBlockEntity parent) {
        this.parent = parent;
    }

    public ItemStack addStack(ItemStack stack) {
        ItemStack itemStack = stack.copy();
        // Prevent shulker stacking
        if (!parent.canPlaceItemThroughFace(0, stack, null)) {
            return itemStack;
        }

        this.addToExistingSlot(itemStack);
        this.addToNewSlot(itemStack);

        return itemStack.isEmpty() ? ItemStack.EMPTY : itemStack;
    }

    private void addToExistingSlot(ItemStack stack) {
        for (int i = 0; i < parent.getContainerSize(); ++i) {
            ItemStack itemStack = parent.getItem(i);
            if (ItemStack.isSameItemSameComponents(itemStack, stack)) {
                this.transfer(stack, itemStack);
                if (stack.isEmpty()) {
                    return;
                }
            }
        }

    }

    private void addToNewSlot(ItemStack stack) {
        for (int i = 0; i < parent.getContainerSize(); ++i) {
            ItemStack itemStack = parent.getItem(i);
            if (itemStack.isEmpty()) {
                parent.setItem(i, stack.copy());
                stack.setCount(0);
                return;
            }
        }

    }

    private void transfer(ItemStack source, ItemStack target) {
        int i = Math.min(parent.getMaxStackSize(), target.getMaxStackSize());
        int j = Math.min(source.getCount(), i - target.getCount());
        if (j > 0) {
            target.grow(j);
            source.shrink(j);
        }
    }

}
