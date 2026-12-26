package ru.mycosmetics;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;

public class TextureManager {
    public static final Path BASE_DIR = FabricLoader.getInstance().getConfigDir().resolve("mycosmetics");
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    public static void init() {
        try {
            Files.createDirectories(BASE_DIR.resolve("wings"));
            Files.createDirectories(BASE_DIR.resolve("capes"));
            Files.createDirectories(BASE_DIR.resolve("shields"));
        } catch (Exception ignored) {}
    }

    public static void reloadAll() {
        CACHE.clear();
        init();
    }

    public static List<String> getFiles(String folder) {
        List<String> list = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(BASE_DIR.resolve(folder), "*.png")) {
            for (Path entry : stream) list.add(entry.getFileName().toString());
        } catch (Exception ignored) {}
        Collections.sort(list);
        return list;
    }

    public static Identifier getTexture(String folder, String fileName) {
        if (fileName == null || fileName.isEmpty()) return null;
        String key = folder + "/" + fileName;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        Path path = BASE_DIR.resolve(folder).resolve(fileName);
        if (!Files.exists(path)) return null;
        try (InputStream in = Files.newInputStream(path)) {
            NativeImage img = NativeImage.read(in);
            Identifier id = Identifier.of("mycosmetics", "custom_" + folder + "_" + fileName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_"));
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, img));
            CACHE.put(key, id);
            return id;
        } catch (Exception e) {
            return null;
        }
    }
}
