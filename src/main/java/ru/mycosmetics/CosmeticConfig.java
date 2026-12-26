package ru.mycosmetics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;

public class CosmeticConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = TextureManager.BASE_DIR.resolve("config.json").toFile();

    public String wingStyle = "ANGEL";
    public String selectedWingFile = "";

    public String headStyle = "CAT_EARS_BLACK";
    public String neckStyle = "GOLD_CHAIN";
    public String backStyle = "KATANAS";
    public String selectedBackFile = "";

    public String waistStyle = "FOX_TAIL";
    public String petStyle = "DRAGON";
    public String trailType = "HEART";

    public static CosmeticConfig INSTANCE = new CosmeticConfig();

    public static void load() {
        if (!FILE.exists()) { save(); return; }
        try (FileReader r = new FileReader(FILE)) {
            CosmeticConfig loaded = GSON.fromJson(r, CosmeticConfig.class);
            if (loaded != null) INSTANCE = loaded;
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try {
            TextureManager.initFolders();
            try (FileWriter w = new FileWriter(FILE)) { GSON.toJson(INSTANCE, w); }
        } catch (Exception e) { e.printStackTrace(); }
    }
}

