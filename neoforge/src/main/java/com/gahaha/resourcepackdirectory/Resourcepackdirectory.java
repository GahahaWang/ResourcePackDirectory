package com.gahaha.resourcepackdirectory;


import com.gahaha.resourcepackdirectory.screen.ConfigScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(Constants.MOD_ID)
public class Resourcepackdirectory {

    public Resourcepackdirectory(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (client, parent) ->
                        new ConfigScreen(parent));
        CommonClass.init();
    }
}
