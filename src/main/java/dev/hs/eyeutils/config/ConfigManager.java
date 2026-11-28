package dev.hs.eyeutils.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("hs-eye-utils.json");
    private static EyeConfig config = new EyeConfig();

    private ConfigManager() { }

    public static EyeConfig get() { return config; }
    public static Path path() { return PATH; }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                    EyeConfig loaded = GSON.fromJson(reader, EyeConfig.class);
                    if (loaded != null) config = loaded;
                }
            }
        } catch (Exception e) {
            // Keep the broken file for inspection instead of overwriting it.
            try {
                Files.copy(PATH, PATH.resolveSibling("hs-eye-utils.invalid.json"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) { }
            System.err.println("[HS Eye Utils] Configuração inválida: " + e.getMessage());
            config = new EyeConfig();
        }
        config.normalize();
        save();
    }

    public static void save() {
        config.normalize();
        try {
            Files.createDirectories(PATH.getParent());
            Path temporary = PATH.resolveSibling("hs-eye-utils.tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
            try {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("[HS Eye Utils] Falha ao salvar configurações: " + e.getMessage());
        }
    }
}
