package ru.mycosmetics;

import net.minecraft.util.Identifier;

public class HighResAtlasManager {
    public static Identifier getAtlasFor(String style) {
        if (style == null) return id("metal_steel");
        if (style.contains("ABYSS") || style.contains("VOID") || style.contains("DARK") || style.contains("SHADOW")) return id("feathers_abyss");
        if (style.contains("ROSE") || style.contains("CRIMSON") || style.contains("RUBY") || style.contains("RED") || style.contains("HEART")) return id("feathers_rose");
        if (style.contains("MECHA") || style.contains("CYBER") || style.contains("NEON") || style.contains("VISOR") || style.contains("DRONE") || style.contains("UFO")) return id("mecha_cyber");
        if (style.contains("TOXIC") || style.contains("SLIME") || style.contains("EMERALD") || style.contains("THORN") || style.contains("GREEN") || style.contains("TURTLE")) return id("mecha_toxic");
        if (style.contains("FROST") || style.contains("ICE") || style.contains("SNOW") || style.contains("SAPPHIRE") || style.contains("OCEAN") || style.contains("BLUE") || style.contains("WATER")) return id("crystal_frost");
        if (style.contains("ASTRAL") || style.contains("AMETHYST") || style.contains("PORTAL") || style.contains("WITCH") || style.contains("ENCHANT") || style.contains("PURPLE")) return id("crystal_astral");
        if (style.contains("GOLD") || style.contains("SOLAR") || style.contains("SUN") || style.contains("CROWN") || style.contains("HALO") || style.contains("MINION") || style.contains("STAR") || style.contains("CUBE")) return id("metal_gold");
        if (style.contains("FOX") || style.contains("PHOENIX") || style.contains("FIRE") || style.contains("FLAME") || style.contains("LAVA") || style.contains("AMBER")) return id("fur_fox");
        if (style.contains("WHITE") || style.contains("VALKYRIE") || style.contains("GHOST") || style.contains("CLOUD") || style.contains("OWL")) return id("fur_snow");
        if (style.contains("DRAGON") || style.contains("AXOLOTL") || style.contains("SAKURA") || style.contains("CHERRY") || style.contains("PINK")) return id("scales_dragon");
        if (style.contains("CAPE_") || style.contains("SCARF") || style.contains("BANDANA") || style.contains("ROYAL")) return id("fabric_royal");
        return id("metal_steel");
    }

    private static Identifier id(String name) {
        return Identifier.of("mycosmetics", "textures/hd/" + name + ".png");
    }
}
