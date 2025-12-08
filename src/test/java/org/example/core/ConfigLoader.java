package org.example.core;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public final class ConfigLoader {

    private final Properties properties;
    private static volatile ConfigLoader configLoader;
    private static final String CONFIG_FILE_PATH = System.getProperty("user.dir") + "/src/test/resources/config.properties";

    private ConfigLoader() {
        properties = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE_PATH)) {
            properties.load(fis);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration file: " + CONFIG_FILE_PATH, e);
        }
    }

    public static ConfigLoader getInstance() {
        if (configLoader == null) {
            synchronized (ConfigLoader.class) {
                if (configLoader == null) {
                    configLoader = new ConfigLoader();
                }
            }
        }
        return configLoader;
    }

    public String getBaseUrl() {
        String baseUrl = properties.getProperty("baseUrl");
        if (baseUrl == null) {
            throw new IllegalStateException("baseUrl is not specified in the configuration file");
        }
        return baseUrl;
    }
}
