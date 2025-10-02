package com.gahaha.resourcepackdirectory.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;

import java.io.*;
import java.nio.file.Path;

public class ConfigManager {
    private static final String CONFIG_FILE_NAME = "resourcepackdirectory.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = Minecraft.getInstance().gameDirectory.toPath().resolve("config");
    private static final File CONFIG_FILE = CONFIG_DIR.resolve(CONFIG_FILE_NAME).toFile();

    public static final String DEFAULT_PATH = Minecraft.getInstance().gameDirectory.toPath().resolve("resourcepacks").toString();
    private static Config config = new Config(DEFAULT_PATH);

    public static class Config {
        private String resourcepackdirectory;

        public Config(String resourcepackdirectory) {
            this.resourcepackdirectory = resourcepackdirectory;
        }

        public String getResourcepackdirectory() {
            return resourcepackdirectory;
        }

        public void setResourcepackdirectory(String resourcepackdirectory) {
            this.resourcepackdirectory = resourcepackdirectory;
        }
    }

    static {
        loadConfig();
    }

    public static String getResourcepackdirectory() {
        return config.getResourcepackdirectory();
    }

    public static boolean setResourcepackdirectory(String path) {
        File dir = Path.of(path).toFile();
        if (dir.exists() && dir.isDirectory()) {
            config.setResourcepackdirectory(dir.getAbsolutePath());
            save();
            return true;
        }
        return false;
    }

    public static void reset() {
        config.setResourcepackdirectory(DEFAULT_PATH);
        save();
    }

    public static void loadConfig() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                Config loadedConfig = GSON.fromJson(reader, Config.class);
                if (loadedConfig != null && isValidDirectory(loadedConfig.getResourcepackdirectory())) {
                    config = loadedConfig;
                } else {
                    reset();
                }
            } catch (IOException e) {
                System.err.println("無法載入 ResourcePackFolder 配置: " + e.getMessage());
                e.printStackTrace();
                reset();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            CONFIG_FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            System.err.println("無法儲存 ResourcePackFolder 配置: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean isValidDirectory(String path) {
        if (path == null || path.isBlank()) return false;
        File dir = Path.of(path).toFile();
        return dir.exists() && dir.isDirectory();
    }
}
