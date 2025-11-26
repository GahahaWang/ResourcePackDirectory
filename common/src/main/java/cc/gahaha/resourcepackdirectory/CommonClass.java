package cc.gahaha.resourcepackdirectory;

import cc.gahaha.resourcepackdirectory.config.ConfigManager;

public class CommonClass {
    public static void init() {
        ConfigManager.loadConfig();
    }
}
