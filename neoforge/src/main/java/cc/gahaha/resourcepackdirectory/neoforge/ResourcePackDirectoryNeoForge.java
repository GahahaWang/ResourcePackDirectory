package cc.gahaha.resourcepackdirectory.neoforge;

import cc.gahaha.resourcepackdirectory.ResourcePackDirectory;
import cc.gahaha.resourcepackdirectory.screen.ConfigScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(ResourcePackDirectory.MOD_ID)
public final class ResourcePackDirectoryNeoForge {
    public ResourcePackDirectoryNeoForge(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (client, parent) ->
                new ConfigScreen(parent));

        // Run our common setup.
        ResourcePackDirectory.init();
    }
}
