package ru.mycosmetics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class CosmeticConfig {
    public static CosmeticConfig INSTANCE = new CosmeticConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mycosmetics.json");

    public String wingStyle = "NONE";
    public String selectedWingFile = "";
    public String backStyle = "NONE";
    public String selectedBackFile = "";
    public String headStyle = "NONE";
    public String neckStyle = "NONE";
    public String waistStyle = "NONE";
    public String petStyle = "NONE";
    public String trailType = "NONE";

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                INSTANCE = GSON.fromJson(Files.readString(FILE), CosmeticConfig.class);
                if (INSTANCE == null) INSTANCE = new CosmeticConfig();
            } else {
                save();
            }
        } catch (Exception ignored) {
            INSTANCE = new CosmeticConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (Exception ignored) {}
    }
}

