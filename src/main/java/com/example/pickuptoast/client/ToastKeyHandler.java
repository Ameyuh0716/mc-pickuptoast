package com.example.pickuptoast.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

/**
 * Registers the config hotkey (default: P) and opens the config GUI.
 */
public final class ToastKeyHandler {
    public static final KeyBinding CONFIG_KEY = new KeyBinding(
            "key.pickuptoast.config", Keyboard.KEY_P, "key.categories.pickuptoast");

    public void register() {
        ClientRegistry.registerKeyBinding(CONFIG_KEY);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (!CONFIG_KEY.isPressed()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen instanceof GuiPickupToastConfig) {
            mc.displayGuiScreen(null);
        } else if (mc.currentScreen == null) {
            mc.displayGuiScreen(new GuiPickupToastConfig());
        }
    }
}
