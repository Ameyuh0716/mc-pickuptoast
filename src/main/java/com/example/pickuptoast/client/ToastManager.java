package com.example.pickuptoast.client;

import com.example.pickuptoast.PickupToastMod;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ToastManager {
    private static final List<PickupToast> TOASTS = new ArrayList<PickupToast>();

    private ToastManager() {
    }

    public static void add(ItemStack stack, int count) {
        if (PickupToastMod.config == null || !PickupToastMod.config.enabled) {
            return;
        }

        long now = System.currentTimeMillis();
        TOASTS.add(new PickupToast(stack, count, now));

        int visible = 0;
        for (PickupToast toast : TOASTS) {
            if (toast.forceFadeAt < 0L) {
                visible++;
            }
        }

        for (PickupToast toast : TOASTS) {
            if (visible <= PickupToastMod.config.maxCards) {
                break;
            }
            if (toast.forceFadeAt < 0L) {
                toast.forceFadeAt = now;
                visible--;
            }
        }
    }

    public static List<PickupToast> getToasts() {
        return TOASTS;
    }

    public static void removeExpired(long now) {
        if (PickupToastMod.config == null) {
            TOASTS.clear();
            return;
        }
        Iterator<PickupToast> iterator = TOASTS.iterator();
        while (iterator.hasNext()) {
            PickupToast toast = iterator.next();
            float alpha = toast.alpha(
                    now,
                    PickupToastMod.config.lifeMs,
                    PickupToastMod.config.fadeMs,
                    PickupToastMod.config.forceFadeMs
            );
            if (alpha <= 0f) {
                iterator.remove();
            }
        }
    }

    public static void clear() {
        TOASTS.clear();
    }
}
