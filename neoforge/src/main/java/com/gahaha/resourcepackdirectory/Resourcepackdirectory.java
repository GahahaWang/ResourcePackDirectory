package com.gahaha.resourcepackdirectory;


import com.gahaha.resourcepackdirectory.screen.ConfigScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(Constants.MOD_ID)
public class Resourcepackdirectory {

    public Resourcepackdirectory(ModContainer container) {
        // This method is invoked by the NeoForge mod loader when it is ready
        // to load your mod. You can access NeoForge and Common code in this
        // project.

        // Use NeoForge to bootstrap the Common mod.
        container.registerExtensionPoint(IConfigScreenFactory.class, (client, parent) ->
                        new ConfigScreen(parent));
        Constants.LOG.info("Hello NeoForge world!");
        CommonClass.init();
    }
}
