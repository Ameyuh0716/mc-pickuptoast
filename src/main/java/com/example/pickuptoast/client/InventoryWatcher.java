package com.example.pickuptoast.client;

import com.example.pickuptoast.PickupToastMod;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Watches the player's inventory for newly added items.
 *
 * This is a client-only trigger: it also catches items inserted directly into
 * the inventory by a server/plugin, which never fire EntityItemPickupEvent.
 * Quantities are aggregated per item type across all slots, so rearranging
 * the inventory never produces a false toast.
 */
public class InventoryWatcher {
    private Map<String, Integer> previous = null;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null) {
            previous = null;
            return;
        }

        Map<String, Integer> current = new HashMap<String, Integer>();
        Map<String, ItemStack> samples = new HashMap<String, ItemStack>();

        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String key = keyOf(stack);
            Integer old = current.get(key);
            current.put(key, (old == null ? 0 : old) + stack.getCount());
            if (!samples.containsKey(key)) {
                samples.put(key, stack.copy());
            }
        }

        if (previous == null) {
            previous = current;
            return;
        }

        boolean guiOpen = mc.currentScreen != null;
        boolean suppress = guiOpen && PickupToastMod.config != null && PickupToastMod.config.hideInGui;

        for (Map.Entry<String, Integer> entry : current.entrySet()) {
            Integer before = previous.get(entry.getKey());
            int delta = entry.getValue() - (before == null ? 0 : before);
            if (delta > 0 && !suppress) {
                ToastManager.add(samples.get(entry.getKey()), delta);
            }
        }

        previous = current;
    }

    private static String keyOf(ItemStack stack) {
        ResourceLocation name = stack.getItem().getRegistryName();
        String id = name == null ? stack.getItem().getUnlocalizedName() : name.toString();
        int tagHash = stack.getTagCompound() == null ? 0 : stack.getTagCompound().toString().hashCode();
        return id + "|" + stack.getMetadata() + "|" + tagHash;
    }
}
