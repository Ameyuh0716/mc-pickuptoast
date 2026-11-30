package com.example.pickuptoast;

import com.example.pickuptoast.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(
        modid = PickupToastMod.MODID,
        name = PickupToastMod.NAME,
        version = PickupToastMod.VERSION,
        acceptedMinecraftVersions = "[1.12.2]"
)
public class PickupToastMod {
    public static final String MODID = "pickuptoast";
    public static final String NAME = "Pickup Toast";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static PickupToastMod instance;

    @SidedProxy(
            clientSide = "com.example.pickuptoast.ClientProxy",
            serverSide = "com.example.pickuptoast.ServerProxy"
    )
    public static CommonProxy proxy;

    public static ModConfig config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new ModConfig(event.getSuggestedConfigurationFile());
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
