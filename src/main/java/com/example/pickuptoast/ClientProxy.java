package com.example.pickuptoast;

import com.example.pickuptoast.client.InventoryWatcher;
import com.example.pickuptoast.client.ToastKeyHandler;
import com.example.pickuptoast.client.ToastRenderer;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(new ToastRenderer());
        MinecraftForge.EVENT_BUS.register(new InventoryWatcher());
        ToastKeyHandler keyHandler = new ToastKeyHandler();
        MinecraftForge.EVENT_BUS.register(keyHandler);
        keyHandler.register();
    }
}
