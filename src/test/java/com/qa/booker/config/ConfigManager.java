package com.qa.booker.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * config.properties dosyasini yukler ve komut satiri (-Dkey=value) ile
 * calisma zamaninda yapilandirma parametrelerinin ezilmesini (override) destekler.
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Yapilandirma dosyasi bulunamadi: " + CONFIG_FILE);
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Yapilandirma dosyasi okunamadi: " + CONFIG_FILE, e);
        }
    }

    private ConfigManager() {
    }

    public static String get(String key) {
        String systemOverride = System.getProperty(key);
        if (systemOverride != null && !systemOverride.isBlank() && !systemOverride.startsWith("${")) {
            return systemOverride.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Eksik yapilandirma anahtari: " + key);
        }
        return value.trim();
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static String getAuthUsername() {
        return get("auth.username");
    }

    public static String getAuthPassword() {
        return get("auth.password");
    }

    public static long getMaxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }
}
