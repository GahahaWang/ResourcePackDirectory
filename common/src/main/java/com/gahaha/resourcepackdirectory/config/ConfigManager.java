package com.gahaha.resourcepackdirectory.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class ConfigManager {
    private static final String CONFIG_FILE_NAME = "resourcepackdirectory.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path configDir = Path.of("./config/");
    private static final File configFile = configDir.resolve(CONFIG_FILE_NAME).toFile();
    private static Config config = new Config();
    public static final String d4 = "./resourcepacks/";
    public record Config() {
        public static String resourcepackdirectory=d4;
    }

    static {
        loadConfig();
    }

    public static String getResourcepackdirectory() {
        return Config.resourcepackdirectory;
    }
    public static boolean setResourcepackdirectory(String s) {
        File f = Path.of(s).toFile();
        if(f.isDirectory() && f.exists()) {
            Config.resourcepackdirectory = s;
            save();
            return true;
        }
        return false;
    }

    public static void reset(){
        Config.resourcepackdirectory = d4;
        save();
    }

    public static void loadConfig() {
        if (configFile.exists()) {
            try (FileReader reader = new FileReader(configFile)) {
                Config loadedConfig = GSON.fromJson(reader, Config.class);
                if (loadedConfig != null) {
                    config = loadedConfig;
                }
            } catch (IOException e) {
                System.err.println("無法載入 ResourcePackFolder 配置: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            // 確保配置目錄存在
            configFile.getParentFile().mkdirs();

            try (FileWriter writer = new FileWriter(configFile)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            System.err.println("無法儲存 ResourcePackFolder 配置: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
