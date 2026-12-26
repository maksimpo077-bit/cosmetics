package ru.mycosmetics;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TextureManager {
    public static final Path BASE_DIR = FabricLoader.getInstance().getConfigDir().resolve("mycosmetics");
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    public static void initFolders() {
        try {
            Files.createDirectories(BASE_DIR.resolve("capes"));
            Files.createDirectories(BASE_DIR.resolve("wings"));
            Files.createDirectories(BASE_DIR.resolve("shields"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String> getFiles(String category) {
        initFolders();
        List<String> names = new ArrayList<>();
        File folder = BASE_DIR.resolve(category).toFile();
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (files != null) {
            Arrays.sort(files, Comparator.comparing(File::getName));
            for (File f : files) names.add(f.getName());
        }
        return names;
    }

    public static Identifier getTexture(String category, String fileName) {
        if (fileName == null || fileName.isEmpty()) return null;
        String key = category + "/" + fileName;
        if (CACHE.containsKey(key)) return CACHE.get(key);

        File file = BASE_DIR.resolve(category).resolve(fileName).toFile();
        if (!file.exists()) return null;

        try (FileInputStream stream = new FileInputStream(file)) {
            NativeImage image = NativeImage.read(stream);
            Identifier id = Identifier.of("mycosmetics", "custom_" + category + "_" + fileName.toLowerCase().replaceAll("[^a-z0-9]", "_"));
            NativeImageBackedTexture texture = new NativeImageBackedTexture(id::toString, image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
            CACHE.put(key, id);
            return id;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void reloadAll() {
        CACHE.clear();
        CosmeticConfig.load();
    }
}
