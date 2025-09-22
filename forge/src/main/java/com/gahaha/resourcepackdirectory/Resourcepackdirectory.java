package com.gahaha.resourcepackdirectory;

import com.gahaha.resourcepackdirectory.screen.ConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class Resourcepackdirectory {

    public Resourcepackdirectory() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);
        Constants.LOG.info("Hello Forge world!");
        CommonClass.init();
    }

    public void clientSetup(FMLCommonSetupEvent event) {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((client, parent) ->
            new ConfigScreen(parent)
        ));
    }
}
