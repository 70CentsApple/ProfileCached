package one.tranic.pfc.config;

import net.fabricmc.loader.api.FabricLoader;
import one.tranic.pfc.config.mods.CachedMain;
import one.tranic.pfc.config.mods.ProfileCache;
import org.simpleyaml.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public final class Config {
    private static volatile CachedMain current;

    public static Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static synchronized void reload() {
        try {
            var path = getConfigDirectory().resolve("ProfileCached.yml");
            Files.createDirectories(path.getParent());
            if (Files.notExists(path)) Files.createFile(path);
            var configuration = YamlConfiguration.loadConfiguration(path.toFile());
            configuration.addDefault("enabled", true);
            configuration.addDefault("debug", false);
            configuration.addDefault("result-timeout", 1440);
            configuration.addDefault("verify-last-ip", false);
            configuration.options().copyDefaults(true);
            configuration.save(path.toFile());

            var lifetime = Duration.ofMinutes(Math.max(10, configuration.getInt("result-timeout")));
            var cache = configuration.getBoolean("enabled") ? new ProfileCache(lifetime) : null;
            current = new CachedMain(configuration.getBoolean("debug"),
                    configuration.getBoolean("verify-last-ip"), cache);
        } catch (IOException e) {
            throw new RuntimeException("Unable to load ProfileCached.yml", e);
        }
    }

    public static CachedMain getCachedMain() {
        return current;
    }
}
