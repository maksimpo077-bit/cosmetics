package ru.mycosmetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class CosmeticPalettes {
    public enum Slot {
        WINGS("wings", "Крылья"),
        BACK("back", "Спина"),
        CAPE("cape", "Плащи"),
        HEAD("head", "Голова"),
        NECK("neck", "Шея"),
        BELT("belt", "Пояс"),
        PETS("pets", "Питомцы"),
        EFFECTS("effects", "Эффекты");

        public final String folder;
        public final String label;

        Slot(String folder, String label) {
            this.folder = folder;
            this.label = label;
        }
    }

    public record ItemDef(
        Slot slot,
        String id,
        String name,
        int primaryColor,
        int secondaryColor,
        int glowColor,
        int shapeVariant,
        boolean emissive
    ) {}

    private static final Map<Slot, List<ItemDef>> ITEMS = new EnumMap<>(Slot.class);

    public static void init() {
        if (!ITEMS.isEmpty()) return;

        register(Slot.WINGS, new String[][]{
            {"seraphim", "Крылья Серафима", "FFF7D6", "FFD25A", "FFF2A6", "0", "1"},
            {"abyss_dragon", "Крылья Бездны", "1D1033", "7B2CBF", "C77DFF", "1", "1"},
            {"cyber_mecha", "Кибер-крылья V2", "1E293B", "00F5D4", "00F5D4", "2", "1"},
            {"phoenix_flame", "Крылья Феникса", "FF4D00", "FFB703", "FF9E00", "0", "1"},
            {"void_butterfly", "Крылья Пустоты", "240046", "9D4EDD", "E0AAFF", "3", "1"},
            {"frost_valkyrie", "Крылья Валькирии", "CAF0F8", "48CAE4", "90E0EF", "0", "1"},
            {"shadow_raven", "Крылья Ворона", "141419", "3A3A4A", "6C6C80", "1", "0"},
            {"emerald_fae", "Крылья Лесной Феи", "2D6A4F", "74C69D", "B7E4C7", "3", "1"},
            {"blood_demon", "Крылья Демона", "4A0404", "D00000", "FF4D6D", "1", "1"},
            {"celestial_star", "Звёздные Крылья", "0B132B", "3A86FF", "8ECAE6", "0", "1"},
            {"steampunk_brass", "Механические Крылья", "6F4E37", "D4A373", "FAEDCD", "2", "0"},
            {"sakura_spirit", "Крылья Сакуры", "FFB3C6", "FF477E", "FFC2D1", "3", "1"},
            {"solar_archon", "Крылья Архонта", "FF8800", "FFE169", "FFF3B0", "0", "1"},
            {"toxic_wasp", "Кислотные Крылья", "1B4332", "80ED99", "C7F9CC", "2", "1"},
            {"crystal_prism", "Кристальные Крылья", "A2D2FF", "FFAFCC", "BDE0FE", "3", "1"},
            {"obsidian_blade", "Обсидиановые Клинки", "10002B", "5A189A", "9D4EDD", "2", "1"},
            {"cloud_angel", "Облачные Крылья", "FFFFFF", "D8E2DC", "FFFFFF", "0", "0"},
            {"storm_thunder", "Грозовые Крылья", "1D3557", "4CC9F0", "F72585", "1", "1"},
            {"golden_griffin", "Крылья Грифона", "99582A", "FFE6A7", "FFD166", "0", "0"},
            {"neon_glitch", "Глитч-крылья 404", "0F0F1A", "FF007F", "00F0FF", "2", "1"}
        });

        register(Slot.BACK, new String[][]{
            {"katana_dual", "Парные Катаны", "1F2421", "D90429", "EF233C", "0", "1"},
            {"cyber_jetpack", "Реактивный Ранец", "2B2D42", "00BBF9", "00F5D4", "1", "1"},
            {"demon_halo_wheel", "Колесо Грехов", "240046", "FF9E00", "FFD166", "2", "1"},
            {"adventure_pack", "Рюкзак Странника", "6F4E37", "A98467", "DDE5B6", "3", "0"},
            {"greatsword_runic", "Рунный Двуручник", "33415C", "38B000", "70E000", "0", "1"},
            {"crystal_cluster", "Кристаллы Спины", "3C096C", "9D4EDD", "E0AAFF", "2", "1"},
            {"tesla_coil", "Катушка Теслы", "495057", "4CC9F0", "90E0EF", "1", "1"},
            {"samurai_banner", "Знамя Самурая", "9B2226", "E9D8A6", "EE9B00", "3", "0"},
            {"mech_arms", "Меха-манипуляторы", "343A40", "F77F00", "FCBF49", "1", "1"},
            {"ice_spikes", "Ледяные Шипы", "0077B6", "90E0EF", "CAF0F8", "2", "1"},
            {"guitar_rock", "Электрогитара", "D90429", "EDF2F4", "8D99AE", "0", "0"},
            {"scythe_reaper", "Коса Жнеца", "10002B", "7209B7", "F72585", "0", "1"},
            {"alchemist_bag", "Сумка Алхимика", "582F0E", "52B788", "95D5B2", "3", "1"},
            {"solar_disc", "Солнечный Диск", "E85D04", "FFBA08", "FFF3B0", "2", "1"},
            {"void_ring", "Кольцо Пустоты", "0B090A", "660708", "E5383B", "2", "1"},
            {"turtle_shell", "Панцирь Стража", "2D6A4F", "95D5B2", "D8F3DC", "3", "0"},
            {"plasma_tank", "Плазменный Баллон", "1B263B", "00F5D4", "00BBF9", "1", "1"},
            {"crossbow_heavy", "Тяжёлый Арбалет", "5C4033", "ADB5BD", "E9ECEF", "0", "0"},
            {"lantern_spirit", "Фонарь Душ", "2B2D42", "48CAE4", "ADE8F4", "3", "1"},
            {"chrono_gear", "Шестерня Времени", "7F4F24", "DDB892", "FFE8D6", "2", "1"}
        });

        register(Slot.CAPE, new String[][]{
            {"royal_crimson", "Королевский Багрянец", "800F2F", "FFCCD5", "FFB3C1", "0", "0"},
            {"starlight_nebula", "Туманность Андромеды", "10002B", "3A0CA3", "4CC9F0", "1", "1"},
            {"dragon_scale", "Чешуя Дракона", "1B4332", "40916C", "74C69D", "2", "0"},
            {"cyber_grid", "Неоновая Сетка", "0D1B2A", "00F5D4", "FF007F", "1", "1"},
            {"sun_emperor", "Плащ Императора", "CA6702", "EE9B00", "E9D8A6", "0", "1"},
            {"phantom_tattered", "Рваный Плащ Фантома", "212529", "6C757D", "ADB5BD", "2", "0"},
            {"sakura_wave", "Волна Сакуры", "FF758F", "FFF0F3", "FFB3C1", "0", "0"},
            {"void_rift", "Разлом Бездны", "09090B", "7209B7", "B5179E", "1", "1"},
            {"arctic_fur", "Северный Мех", "E5E5E5", "A2D2FF", "FFFFFF", "0", "0"},
            {"magma_flow", "Поток Лавы", "370617", "DC2F02", "FFBA08", "2", "1"},
            {"emerald_cloak", "Изумрудный Плащ", "081C15", "2D6A4F", "52B788", "0", "0"},
            {"golden_circuit", "Золотая Микросхема", "1D1E2C", "FFD166", "FFE8A3", "1", "1"},
            {"blood_moon", "Кровавая Луна", "2B0504", "9B2226", "AE2012", "1", "1"},
            {"ocean_tide", "Морской Прилив", "03045E", "0077B6", "00B4D8", "0", "0"},
            {"paladin_white", "Плащ Паладина", "F8F9FA", "FFD166", "FFF3B0", "0", "1"},
            {"toxic_hazard", "Био-угроза", "14213D", "FCA311", "E5E5E5", "2", "1"},
            {"amethyst_veil", "Аметистовая Вуаль", "3C096C", "7B2CBF", "C77DFF", "0", "1"},
            {"shadow_assassin", "Плащ Ассасина", "111111", "2B2B2B", "D90429", "2", "0"},
            {"sunset_gradient", "Закатный Горизонт", "590D22", "FF4D6D", "FFCCD5", "0", "0"},
            {"hologram_prism", "Голограмма Призмы", "1A1A2E", "00F0FF", "FF00E5", "1", "1"}
        });

        register(Slot.HEAD, new String[][]{
            {"crown_gold", "Корона Монарха", "FFB703", "FB8500", "FFF3B0", "0", "1"},
            {"halo_angel", "Небесный Нимб", "FFF3B0", "FFD166", "FFFFFF", "1", "1"},
            {"horns_oni", "Рога Они", "9B2226", "E63946", "FF758F", "2", "1"},
            {"visor_cyber", "Кибер-визор", "1E293B", "00F5D4", "00BBF9", "3", "1"},
            {"witch_hat", "Шляпа Архимага", "240046", "7B2CBF", "FF9E00", "0", "1"},
            {"ears_cat_neon", "Неоновые Ушки", "1A1A2E", "FF007F", "00F0FF", "2", "1"},
            {"samurai_kabuto", "Шлем Кабуто", "2B2D42", "D90429", "FFD166", "0", "0"},
            {"laurel_wreath", "Лавровый Венок", "2D6A4F", "74C69D", "D8F3DC", "1", "0"},
            {"dragon_horns", "Рога Дракона", "10002B", "5A189A", "C77DFF", "2", "1"},
            {"top_hat_gent", "Цилиндр Джентльмена", "141414", "D90429", "FFFFFF", "0", "0"},
            {"ice_tiara", "Ледяная Тиара", "90E0EF", "00B4D8", "CAF0F8", "1", "1"},
            {"goggles_pilot", "Очки Пилота", "6F4E37", "4CC9F0", "90E0EF", "3", "0"},
            {"flame_crest", "Огненный Гребень", "D00000", "FFBA08", "FFF3B0", "2", "1"},
            {"cowboy_hat", "Шляпа Ковбоя", "7F4F24", "B08968", "EDE0D4", "0", "0"},
            {"headphones_rgb", "RGB-наушники", "212529", "00F5D4", "F72585", "3", "1"},
            {"valkyrie_wings", "Крылатый Обод", "E9ECEF", "FFD166", "FFFFFF", "1", "1"},
            {"mushroom_cap", "Шляпка Мухомора", "D00000", "FFFFFF", "FFE5EC", "0", "0"},
            {"void_eye", "Око Бездны", "0B090A", "9D4EDD", "E0AAFF", "1", "1"},
            {"bunny_ears", "Кроличьи Уши", "FFFFFF", "FFAFCC", "FFC8DD", "2", "0"},
            {"steampunk_top", "Стимпанк-цилиндр", "582F0E", "DDA15E", "FEFAE0", "0", "0"}
        });

        register(Slot.NECK, new String[][]{
            {"scarf_red", "Алый Шарф", "9B2226", "E63946", "FFCCD5", "0", "0"},
            {"amulet_sun", "Амулет Солнца", "CA6702", "FFD166", "FFF3B0", "1", "1"},
            {"choker_cyber", "Неоновый Чокер", "141414", "00F5D4", "00F5D4", "2", "1"},
            {"collar_fur", "Королевский Мех", "F8F9FA", "ADB5BD", "FFFFFF", "0", "0"},
            {"pendant_heart", "Кулон Сердца", "800F2F", "FF4D6D", "FF8FA3", "1", "1"},
            {"chain_gold", "Золотая Цепь", "E09F3E", "FFF3B0", "FFD166", "2", "1"},
            {"scarf_winter", "Зимний Шарф", "0077B6", "90E0EF", "FFFFFF", "0", "0"},
            {"crystal_core", "Кристалл Души", "3C096C", "9D4EDD", "E0AAFF", "1", "1"},
            {"tie_classic", "Строгий Галстук", "1D1E2C", "D90429", "EDF2F4", "3", "0"},
            {"fang_necklace", "Ожерелье Клыков", "EDE0D4", "7F4F24", "DDB892", "2", "0"},
            {"emerald_brooch", "Изумрудная Брошь", "1B4332", "52B788", "B7E4C7", "1", "1"},
            {"scarf_ninja", "Повязка Ниндзя", "1B1B1E", "373F51", "D8DBE2", "0", "0"},
            {"void_collar", "Ошейник Пустоты", "10002B", "7209B7", "F72585", "2", "1"},
            {"bell_cat", "Золотой Бубенчик", "FFB703", "FB8500", "FFE8A3", "1", "1"},
            {"bowtie_velvet", "Бархатная Бабочка", "590D22", "A4133C", "FF758F", "3", "0"},
            {"rune_torc", "Рунная Гривна", "495057", "4CC9F0", "90E0EF", "2", "1"},
            {"sakura_garland", "Венок Сакуры", "FF8FA3", "FFF0F3", "FFB3C1", "0", "0"},
            {"plasma_ring", "Плазменный Обод", "0D1B2A", "00BBF9", "00F5D4", "2", "1"},
            {"compass_neck", "Компас Морехода", "7F4F24", "E9C46A", "F4A261", "1", "0"},
            {"dragon_tooth", "Зуб Древнего Дракона", "2B2D42", "FF9E00", "FFD166", "1", "1"}
        });

        register(Slot.BELT, new String[][]{
            {"champion_gold", "Пояс Чемпиона", "CA6702", "FFD166", "FFF3B0", "0", "1"},
            {"katana_sheath", "Ножны на Поясе", "141414", "D90429", "EF233C", "1", "1"},
            {"potion_belt", "Пояс с Зельями", "582F0E", "FF006E", "3A86FF", "2", "1"},
            {"cyber_holster", "Кибер-кобура", "1E293B", "00F5D4", "00BBF9", "1", "1"},
            {"pouch_rogue", "Подсумок Вора", "432818", "99582A", "FFE6A7", "2", "0"},
            {"chain_waist", "Цепи Судьбы", "343A40", "ADB5BD", "E9ECEF", "0", "0"},
            {"rune_sash", "Рунный Кушак", "240046", "9D4EDD", "E0AAFF", "0", "1"},
            {"skull_buckle", "Пряжка Черепа", "212529", "E5E5E5", "FF4D6D", "0", "1"},
            {"grimoire_hip", "Гримуар на Поясе", "3C096C", "FF9E00", "FFD166", "2", "1"},
            {"kunai_pack", "Набор Кунаев", "2B2D42", "8D99AE", "EDF2F4", "1", "0"},
            {"dragon_belt", "Драконий Ремень", "6A040F", "DC2F02", "FFBA08", "0", "1"},
            {"ice_shards_belt", "Осколки Льда", "0077B6", "90E0EF", "CAF0F8", "2", "1"},
            {"compass_hip", "Хронометр Пояса", "7F4F24", "DDA15E", "FEFAE0", "2", "0"},
            {"neon_strip", "Неоновая Лента", "0B132B", "FF007F", "00F0FF", "0", "1"},
            {"paladin_girdle", "Ремень Паладина", "E9ECEF", "FFD166", "FFFFFF", "0", "1"},
            {"bomb_bandolier", "Пояс Подрывника", "3D405B", "E07A5F", "F2CC8F", "2", "0"},
            {"emerald_sash", "Изумрудный Кушак", "1B4332", "40916C", "95D5B2", "0", "0"},
            {"dagger_twin", "Парные Кинжалы", "1F2421", "4CC9F0", "90E0EF", "1", "1"},
            {"lantern_hip", "Походный Светильник", "5C4033", "FFB703", "FFF3B0", "2", "1"},
            {"void_core_belt", "Ядро Разлома", "10002B", "7209B7", "F72585", "0", "1"}
        });

        register(Slot.PETS, new String[][]{
            {"mini_dragon", "Мини-Дракон", "9B2226", "FF9E00", "FFD166", "0", "1"},
            {"spirit_wisp", "Блуждающий Огонёк", "0077B6", "00F5D4", "CAF0F8", "1", "1"},
            {"cyber_drone", "Дрон-Разведчик", "2B2D42", "00BBF9", "FF007F", "2", "1"},
            {"baby_phoenix", "Птенец Феникса", "D00000", "FFBA08", "FFF3B0", "0", "1"},
            {"void_cube", "Куб Пустоты", "10002B", "9D4EDD", "E0AAFF", "3", "1"},
            {"slime_king", "Королевский Слизень", "2D6A4F", "80ED99", "FFD166", "1", "0"},
            {"ghost_kitty", "Призрачный Котёнок", "E0AAFF", "FFFFFF", "FFAFCC", "0", "1"},
            {"mini_golem", "Мини-Голем", "6C757D", "52B788", "95D5B2", "3", "1"},
            {"star_fairy", "Звёздная Фея", "FFB703", "FFF3B0", "FFFFFF", "1", "1"},
            {"robo_owl", "Меха-Сова", "6F4E37", "4CC9F0", "90E0EF", "2", "1"},
            {"skull_flame", "Пылающий Череп", "212529", "F77F00", "FCBF49", "1", "1"},
            {"crystal_butterfly", "Кристальная Бабочка", "48CAE4", "FFAFCC", "BDE0FE", "0", "1"},
            {"axolotl_fly", "Летающий Аксолотль", "FF8FA3", "FFCCD5", "FFF0F3", "0", "0"},
            {"dark_imp", "Теневой Бесёнок", "240046", "E63946", "FF758F", "0", "1"},
            {"golden_snitch", "Крылатый Сфера-Шар", "FFB703", "FFFFFF", "FFF3B0", "1", "1"},
            {"ice_elemental", "Ледяной Элементаль", "0096C7", "90E0EF", "CAF0F8", "3", "1"},
            {"mushroom_buddy", "Грибной Дружок", "D00000", "FFE5EC", "FFFFFF", "1", "0"},
            {"holo_cat", "Голограмма Кота", "0D1B2A", "00F0FF", "FF00E5", "2", "1"},
            {"bee_royal", "Королевская Пчела", "FFB703", "141414", "FFF3B0", "0", "0"},
            {"eye_watcher", "Око Наблюдателя", "3C096C", "70E000", "CCFF33", "1", "1"}
        });

        register(Slot.EFFECTS, new String[][]{
            {"hearts_orbit", "Орбита Сердец", "D00000", "FF4D6D", "FF8FA3", "0", "1"},
            {"lightning_aura", "Аура Молний", "0077B6", "4CC9F0", "90E0EF", "1", "1"},
            {"sakura_petals", "Вихрь Сакуры", "FF758F", "FFB3C1", "FFF0F3", "0", "1"},
            {"void_runes", "Руны Бездны", "240046", "9D4EDD", "E0AAFF", "2", "1"},
            {"flame_spiral", "Огненная Спираль", "DC2F02", "FFBA08", "FFF3B0", "1", "1"},
            {"emerald_notes", "Изумрудные Ноты", "2D6A4F", "52B788", "95D5B2", "0", "1"},
            {"cyber_rings", "Кибер-Кольца", "0D1B2A", "00F5D4", "FF007F", "2", "1"},
            {"snow_flurry", "Снежный Буран", "90E0EF", "CAF0F8", "FFFFFF", "0", "1"},
            {"golden_sparks", "Золотые Искры", "CA6702", "FFD166", "FFF3B0", "1", "1"},
            {"shadow_smoke", "Теневой Дым", "141414", "495057", "9D4EDD", "2", "0"},
            {"prism_shards", "Осколки Призмы", "FF007F", "00F0FF", "FFD166", "0", "1"},
            {"blood_orbit", "Кровавые Сферы", "590D22", "D90429", "FF4D6D", "1", "1"},
            {"star_dust", "Звёздная Пыль", "1D3557", "FFE66D", "FFFFFF", "0", "1"},
            {"toxic_bubbles", "Кислотные Пузыри", "1B4332", "70E000", "CCFF33", "1", "1"},
            {"angel_feathers", "Перья Ангела", "E9ECEF", "FFD166", "FFFFFF", "0", "1"},
            {"matrix_code", "Цифровой Поток", "081C15", "00FF41", "80ED99", "2", "1"},
            {"galaxy_swirl", "Галактический Вихрь", "10002B", "3A86FF", "FF006E", "2", "1"},
            {"frost_nova", "Ледяная Нова", "03045E", "00B4D8", "CAF0F8", "1", "1"},
            {"solar_flares", "Солнечные Вспышки", "E85D04", "FAA307", "FFF3B0", "1", "1"},
            {"glitch_cubes", "Глитч-Кубики", "1A1A2E", "FF0055", "00F5D4", "2", "1"}
        });
    }

    private static void register(Slot slot, String[][] rows) {
        List<ItemDef> list = new ArrayList<>(rows.length);
        for (String[] r : rows) {
            list.add(new ItemDef(
                slot,
                r[0],
                r[1],
                Integer.parseInt(r[2], 16),
                Integer.parseInt(r[3], 16),
                Integer.parseInt(r[4], 16),
                Integer.parseInt(r[5]),
                "1".equals(r[6])
            ));
        }
        ITEMS.put(slot, Collections.unmodifiableList(list));
    }

    public static List<ItemDef> list(Slot slot) {
        return ITEMS.getOrDefault(slot, List.of());
    }

    public static ItemDef find(Slot slot, String id) {
        if (id == null || id.isBlank() || "none".equals(id)) return null;
        for (ItemDef def : list(slot)) {
            if (def.id().equalsIgnoreCase(id)) return def;
        }
        return null;
    }
}
