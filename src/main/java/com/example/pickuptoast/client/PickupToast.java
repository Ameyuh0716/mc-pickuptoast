package com.example.pickuptoast.client;

import net.minecraft.item.ItemStack;

public class PickupToast {
    private static final int[] RARITY_COLORS = {
            0xFFFFFF, // common
            0x55FF55, // uncommon
            0x5555FF, // rare
            0xAA00AA, // epic
            0xFFAA00  // legendary
    };

    public final ItemStack stack;
    public final int count;
    public final String name;
    public final int rarityColor;
    public final long born;

    public long forceFadeAt = -1L;
    public float renderY = Float.NaN;

    public PickupToast(ItemStack stack, int count, long born) {
        this.stack = stack.copy();
        this.count = count;
        this.born = born;
        this.name = stack.getDisplayName();

        int rarity = stack.getRarity().ordinal();
        if (rarity < 0 || rarity >= RARITY_COLORS.length) {
            rarity = 0;
        }
        this.rarityColor = RARITY_COLORS[rarity];
    }

    public float alpha(long now, int lifeMs, int fadeMs, int forceFadeMs) {
        if (forceFadeAt >= 0L) {
            float t = (now - forceFadeAt) / (float) Math.max(1, forceFadeMs);
            return Math.max(0f, 1f - t);
        }
        long age = now - born;
        if (age < lifeMs) {
            return 1f;
        }
        float t = (age - lifeMs) / (float) Math.max(1, fadeMs);
        return Math.max(0f, 1f - t);
    }
}
