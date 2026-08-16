package com.mirai.qa.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class EnvConfig {

    private static final Properties props = load();

    private static Properties load() {
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(".env")) {
            p.load(fis);
        } catch (IOException e) {
            throw new RuntimeException(".env file not found — copy .env.example to .env", e);
        }
        return p;
    }

    public static String get(String key) {
        String value = props.getProperty(key);
        if (value == null) throw new RuntimeException("Missing .env key: " + key);
        return value;
    }
}
