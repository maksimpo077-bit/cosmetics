package ru.mycosmetics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class CosmeticConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("mycosmetics.json");

    public static final class State {
        public Map<CosmeticPalettes.Slot, String> equipped = new EnumMap<>(CosmeticPalettes.Slot.class);
        public boolean animationsEnabled = true;
    }

    private static State current = new State();

    public static State get() {
        return current;
    }

    public static void load() {
        if (!Files.exists(PATH)) {
            current.equipped.put(CosmeticPalettes.Slot.WINGS, "seraphim");
            save();
            return;
        }
        try (Reader r = Files.newBufferedReader(PATH)) {
            State loaded = GSON.fromJson(r, State.class);
            if (loaded != null) {
                if (loaded.equipped == null) loaded.equipped = new EnumMap<>(CosmeticPalettes.Slot.class);
                current = loaded;
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer w = Files.newBufferedWriter(PATH)) {
                GSON.toJson(current, w);
            }
        } catch (Exception ignored) {
        }
    }
}
