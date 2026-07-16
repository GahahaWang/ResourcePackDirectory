package cc.gahaha.resourcepackdirectory.fabric.client;

import cc.gahaha.resourcepackdirectory.ResourcePackDirectory;
import net.fabricmc.api.ClientModInitializer;

public final class ResourcePackDirectoryFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourcePackDirectory.init();
    }
}
