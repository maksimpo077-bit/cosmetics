package ru.mycosmetics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class CosmeticConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = TextureManager.BASE_DIR.resolve("config.json").toFile();

    public boolean wingsEnabled = true;
    public String selectedWing = "";

    public boolean capeEnabled = true;
    public String selectedCape = "";

    public boolean shieldEnabled = true;
    public String selectedShield = "";

    public boolean haloEnabled = false;
    public String trailType = "NONE";

    public static CosmeticConfig INSTANCE = new CosmeticConfig();

    public static void load() {
        if (!FILE.exists()) {
            save();
            return;
        }
        try (FileReader reader = new FileReader(FILE)) {
            CosmeticConfig loaded = GSON.fromJson(reader, CosmeticConfig.class);
            if (loaded != null) INSTANCE = loaded;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            TextureManager.initFolders();
            try (FileWriter writer = new FileWriter(FILE)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
