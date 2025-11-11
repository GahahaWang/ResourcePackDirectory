package com.gahaha.resourcepackdirectory;

import com.gahaha.resourcepackdirectory.config.ConfigManager;

public class CommonClass {
    public static void init() {
        ConfigManager.loadConfig();
    }
}
