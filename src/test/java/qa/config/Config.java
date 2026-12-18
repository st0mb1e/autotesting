package qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = load();

    private Config() {}

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream input = Config.class.getResourceAsStream("/config.properties")) {
            properties.load(Objects.requireNonNull(input, "config.properties not found"));
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String get(String key) {
        String value = System.getProperty(key, DEFAULTS.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }
        return value.trim();
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("ui.timeoutSeconds")));
    }
}
