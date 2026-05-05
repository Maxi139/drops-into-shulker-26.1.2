package de.onebacon.dropsintoshulker;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public final class ShulkerBoxHelper {

    private ShulkerBoxHelper() {
    }

    public static ShulkerBoxBlock getShulkerBoxBlock(ItemStack stack) {
        Block block = Block.byItem(stack.getItem());
        return block instanceof ShulkerBoxBlock shulkerBoxBlock ? shulkerBoxBlock : null;
    }

    public static ShulkerBoxBlockEntity createBlockEntity(ItemStack stack) {
        ShulkerBoxBlock shulkerBoxBlock = getShulkerBoxBlock(stack);
        if (shulkerBoxBlock == null) {
            return null;
        }

        ShulkerBoxBlockEntity shulkerBox = (ShulkerBoxBlockEntity) shulkerBoxBlock.newBlockEntity(
            BlockPos.ZERO,
            shulkerBoxBlock.defaultBlockState()
        );
        shulkerBox.applyComponentsFromItemStack(stack);
        return shulkerBox;
    }

    public static String getShulkerColorName(ItemStack stack) {
        ShulkerBoxBlock shulkerBoxBlock = getShulkerBoxBlock(stack);
        if (shulkerBoxBlock == null) {
            return null;
        }

        DyeColor color = shulkerBoxBlock.getColor();
        return color == null ? "uncolored" : color.getSerializedName();
    }

    public static boolean isFull(ShulkerBoxBlockEntity shulkerBox) {
        for (int i = 0; i < shulkerBox.getContainerSize(); i++) {
            ItemStack slotStack = shulkerBox.getItem(i);
            if (slotStack.isEmpty()) {
                return false;
            }

            int slotLimit = Math.min(shulkerBox.getMaxStackSize(), slotStack.getMaxStackSize());
            if (slotStack.getCount() < slotLimit) {
                return false;
            }
        }

        return true;
    }

    public static double getFillPercentage(ShulkerBoxBlockEntity shulkerBox) {
        if (shulkerBox.getContainerSize() == 0) {
            return 0.0D;
        }

        double filledSlots = 0.0D;
        for (int i = 0; i < shulkerBox.getContainerSize(); i++) {
            ItemStack slotStack = shulkerBox.getItem(i);
            if (slotStack.isEmpty()) {
                continue;
            }

            int slotLimit = Math.min(shulkerBox.getMaxStackSize(), slotStack.getMaxStackSize());
            if (slotLimit > 0) {
                filledSlots += (double) slotStack.getCount() / (double) slotLimit;
            }
        }

        return filledSlots / (double) shulkerBox.getContainerSize() * 100.0D;
    }

    public static ItemContainerContents getContainerContents(ShulkerBoxBlockEntity shulkerBox) {
        List<ItemStack> items = new ArrayList<>(shulkerBox.getContainerSize());
        for (int i = 0; i < shulkerBox.getContainerSize(); i++) {
            items.add(shulkerBox.getItem(i).copy());
        }
        return ItemContainerContents.fromItems(items);
    }
}
