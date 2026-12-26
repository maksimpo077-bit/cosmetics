package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;
import java.util.*;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static Identifier whiteTex = null;
    private static final Map<String, int[]> PAL = new HashMap<>();

    static {
        p("VALKYRIE",235,195,85,250,248,242,210,228,250); p("ABYSS",18,14,28,58,22,108,155,65,225);
        p("ROSE",245,240,242,235,110,130,195,25,55); p("PREDATOR",24,23,28,95,72,28,235,180,55);
        p("MECHA",55,68,78,110,145,165,45,210,235); p("THORN",22,65,30,52,135,58,140,225,85);
        p("PHOENIX",120,25,10,235,95,20,255,225,60); p("FROST",25,65,115,95,185,245,225,248,255);
        p("SHADOW",12,12,16,32,34,44,75,85,110); p("SAKURA",165,65,95,245,155,185,255,225,238);
        p("SOLAR",185,95,15,250,185,35,255,250,185); p("VOID",10,5,20,45,10,85,195,35,255);
        p("EMERALD",10,55,35,25,155,95,115,245,175); p("RUBY",75,10,20,175,20,45,255,95,120);
        p("SAPPHIRE",15,25,85,35,85,205,115,185,255); p("AMETHYST",45,20,75,125,65,185,215,165,255);
        p("CYBER_PINK",35,15,45,195,35,135,255,125,215); p("TOXIC",25,45,15,95,185,25,195,255,55);
        p("ANGEL_DARK",20,20,25,65,65,75,190,195,210); p("ASTRAL",25,35,75,85,135,215,255,215,145);
        p("KATANAS",165,175,190,245,55,75,240,190,45); p("KATANAS_ICE",140,210,245,40,185,255,220,250,255);
        p("KATANAS_GOLD",185,135,25,250,205,55,255,245,165); p("KATANAS_VOID",45,20,75,165,45,245,225,145,255);
        p("SCYTHE",55,38,30,35,35,45,230,30,55); p("SCYTHE_SOUL",25,45,55,20,165,185,95,250,255);
        p("SCYTHE_GOLD",75,55,25,215,165,35,255,235,115); p("BACKPACK",75,98,68,52,70,48,95,58,32);
        p("BACKPACK_DESERT",165,140,95,130,105,65,85,60,35); p("BACKPACK_SNOW",210,220,230,165,180,195,75,95,125);
        p("BACKPACK_BLACK",32,34,40,20,22,26,185,45,65); p("GREATSWORD",135,145,160,195,205,220,240,190,45);
        p("GREATSWORD_FIRE",85,25,15,235,85,20,255,215,55); p("GREATSWORD_VOID",35,15,55,135,35,215,215,125,255);
        p("AXE_WAR",65,45,30,115,125,135,215,45,45); p("AXE_FROST",45,65,85,95,185,235,215,245,255);
        p("TRIDENT_BACK",25,115,135,45,205,215,165,255,245); p("JETPACK",75,85,95,185,45,45,0,225,255);
        p("GUITAR",145,65,25,215,125,45,245,235,215); p("QUIVER",95,58,32,135,85,45,235,235,240);
        p("CAPE_ABYSS",18,14,28,74,20,140,170,0,255); p("CAPE_ROYAL",115,15,25,185,25,45,245,195,45);
        p("CAPE_FROST",15,55,105,45,145,225,185,240,255); p("CAPE_EMERALD",15,65,35,35,155,75,125,245,155);
        p("CAPE_SUN",165,75,10,235,155,25,255,235,95); p("CAPE_SHADOW",15,15,20,35,35,45,85,85,105);
        p("CAPE_SAKURA",155,55,85,235,135,170,255,215,230); p("CAPE_CYBER",20,25,35,0,165,205,0,245,255);
        p("CAPE_CRIMSON",55,10,15,145,15,25,235,35,55); p("CAPE_GOLD",125,85,15,215,165,35,255,235,115);
        p("CAPE_VOID",10,5,18,55,15,95,215,55,255); p("CAPE_OCEAN",10,35,75,20,95,165,65,205,235);
        p("CAPE_TOXIC",20,45,15,75,165,25,175,255,45); p("CAPE_WHITE",195,200,210,235,238,245,255,215,85);
        p("CAPE_LAVA",45,15,10,185,45,15,255,165,25); p("CAPE_MINT",25,85,75,65,195,165,175,255,235);
        p("CAPE_ROSE",95,15,45,195,35,95,255,125,175); p("CAPE_STORM",30,35,55,65,85,135,165,205,255);
        p("CAPE_AMBER",95,45,10,195,115,20,255,195,55); p("CAPE_NEON",35,10,55,185,25,165,0,235,255);
        p("CAP_RED",215,30,45,175,20,30,255,255,255); p("CAP_BLACK",28,30,36,18,20,24,245,195,45);
        p("CAP_NEON",30,20,55,0,225,255,215,55,255); p("HAT_WITCH",55,25,85,35,15,55,245,185,35);
        p("HAT_COWBOY",145,95,50,115,70,35,235,185,45); p("SAMURAI_HELM",165,25,35,35,35,42,245,195,45);
        p("AVIATORS",240,185,45,25,30,38,95,205,245); p("NINJA_BAND",28,30,36,185,205,220,225,35,55);
        p("CAT_EARS_BLACK",28,28,36,255,130,175,45,45,55); p("CAT_EARS_WHITE",245,245,250,255,130,175,215,215,225);
        p("CAT_EARS_FOX",225,105,25,255,245,235,45,35,30); p("CAT_EARS_PURPLE",75,25,125,215,115,255,35,20,55);
        p("HORNS",45,15,20,155,20,35,240,50,70); p("HORNS_GOLD",135,95,20,215,165,35,255,230,95);
        p("HORNS_VOID",25,10,45,95,25,165,195,75,255); p("HALO",255,210,60,255,240,120,255,255,210);
        p("HALO_VOID",135,25,215,195,65,255,240,175,255); p("HALO_CYBER",0,175,215,0,235,255,185,255,255);
        p("CROWN",245,185,30,255,215,60,235,25,60); p("CROWN_ICE",75,165,225,145,225,255,0,245,255);
        p("CROWN_DARK",35,35,42,65,65,78,175,35,235); p("VISOR",25,28,36,0,225,255,220,255,255);
        p("VISOR_RED",25,28,36,245,35,55,255,165,165); p("HEADPHONES",30,32,38,135,45,235,195,125,255);
        p("TOPHAT",24,24,30,195,30,45,245,195,45);
        p("GOLD_CHAIN",235,175,35,255,225,90,220,30,60); p("DIAMOND_CHAIN",60,210,245,160,245,255,0,255,255);
        p("SILVER_CHAIN",165,175,185,215,225,235,95,185,255); p("RUBY_CHAIN",235,175,35,255,225,90,245,25,55);
        p("EMERALD_CHAIN",235,175,35,255,225,90,35,225,95); p("VOID_CHAIN",45,35,65,95,65,135,195,55,255);
        p("CHOKER",22,22,28,200,210,225,240,245,255); p("CHOKER_RED",22,22,28,225,35,55,255,125,135);
        p("CHOKER_GOLD",22,22,28,245,195,45,255,235,125); p("CHOKER_NEON",22,22,28,0,225,255,165,255,255);
        p("SCARF",195,32,42,175,26,36,230,230,235); p("SCARF_BLUE",28,85,175,22,65,145,220,240,255);
        p("SCARF_GREEN",32,135,55,24,105,42,225,245,225); p("SCARF_PURPLE",95,32,155,75,22,125,235,215,255);
        p("SCARF_WHITE",225,228,235,195,200,210,255,195,65); p("BANDANA",28,30,38,24,26,34,65,68,82);
        p("BANDANA_RED",165,24,34,135,18,26,235,75,85); p("BANDANA_BLUE",24,65,145,18,50,115,75,145,235);
        p("BANDANA_PURPLE",85,24,135,65,18,105,165,75,235); p("TIE_RED",235,235,240,185,25,35,235,55,65);
        p("FOX_TAIL",215,95,20,245,150,55,252,248,242); p("FOX_TAIL_WHITE",215,220,230,238,242,248,255,255,255);
        p("FOX_TAIL_SHADOW",25,25,32,55,35,85,165,75,235); p("FOX_TAIL_GOLD",215,155,25,245,205,55,255,250,205);
        p("DEMON_TAIL",35,22,32,220,25,50,255,60,85); p("DEMON_TAIL_VOID",25,18,38,145,35,225,215,115,255);
        p("DEMON_TAIL_ICE",25,45,65,45,175,235,175,245,255); p("DEMON_TAIL_GOLD",45,35,20,225,175,35,255,235,115);
        p("BELT_KATANA",25,25,32,240,190,40,230,230,240); p("BELT_KATANA_RED",45,15,20,240,190,40,245,45,65);
        p("BELT_KATANA_CYAN",18,32,42,240,190,40,0,235,255); p("AURA_RING",180,60,255,0,225,255,235,175,255);
        p("AURA_FIRE",235,65,15,255,185,25,255,240,125); p("AURA_FROST",35,145,235,125,225,255,225,250,255);
        p("AURA_TOXIC",55,185,25,155,245,45,225,255,145); p("AURA_GOLD",215,155,25,255,215,55,255,250,185);
        p("BELT_POUCHES",95,58,32,125,78,42,225,185,55); p("BELT_CHAMPION",30,30,36,245,190,35,235,30,55);
        p("WOLF_TAIL",75,80,88,125,130,140,215,220,228); p("CAT_TAIL",28,28,34,45,45,55,255,135,175);
        p("MINION",250,215,35,35,95,185,185,195,205); p("AMONGUS",220,30,40,145,215,245,165,20,30);
        p("DRAGON",45,32,65,150,45,220,220,60,255); p("WISP",180,250,255,0,210,255,125,240,255);
        p("SLIME",95,225,95,40,145,45,20,40,20); p("GHOST",242,246,255,230,238,255,255,140,175);
        p("CUBE",240,185,45,40,200,255,255,235,115); p("MINI_BEE",245,195,35,35,30,25,215,240,255);
        p("MINI_ROBOT",115,125,138,65,75,88,0,230,255); p("CYBER_DRONE",35,40,52,0,225,255,255,45,115);
        p("KITTY_PET",245,235,225,255,155,185,95,185,255); p("FOX_PET",230,105,25,255,248,240,45,35,30);
        p("OWL_PET",125,85,55,215,195,165,255,205,45); p("TURTLE_PET",45,135,65,165,135,75,95,215,115);
        p("AXOLOTL_PET",255,155,195,225,55,115,255,215,230); p("PHOENIX_PET",235,85,20,255,195,35,255,245,135);
        p("MINI_GOLEM",175,180,185,85,165,75,235,75,95); p("BAT_PET",42,35,55,85,45,125,235,45,75);
        p("UFO",135,150,165,0,245,175,185,255,235); p("STAR_PET",255,215,45,255,245,135,255,145,35);
        p("HEART",245,35,75,255,125,165,255,205,220); p("FLAME",235,75,15,255,185,35,255,245,135);
        p("SNOWFLAKE",85,185,255,185,235,255,255,255,255); p("PORTAL",135,25,225,205,75,255,45,15,85);
        p("SPARKLE",255,225,55,255,255,185,245,165,25); p("SMOKE",75,78,85,125,130,140,175,180,190);
        p("NOTES",35,215,135,0,235,255,195,65,255); p("TOTEM",245,195,35,55,215,85,255,245,135);
        p("SOUL",35,185,205,95,245,255,195,255,255); p("WATER",25,115,235,75,185,255,185,235,255);
        p("LAVA",215,55,15,255,135,20,255,215,55); p("SLIME_PART",65,195,55,125,245,95,195,255,165);
        p("CHERRY",245,135,175,255,195,215,255,235,245); p("END_ROD",235,235,245,255,245,195,195,175,235);
        p("DRAGON_BREATH",175,35,215,235,95,255,95,15,135); p("ENCHANT",65,215,235,165,245,255,135,85,235);
        p("CRIT",235,175,55,255,225,115,185,115,35); p("HAPPY",35,205,75,95,255,135,195,255,215);
        p("WITCH",115,25,185,55,195,75,185,85,245); p("CLOUD",215,225,235,240,245,252,255,255,255);
    }

    private static void p(String k, int... v) { PAL.put(k, v); }
    public static int[] getPalette(String id) { return PAL.getOrDefault(id, new int[]{255,65,125,255,165,55,165,75,255}); }
    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) { super(ctx); }

    private static Identifier getWhite() {
        if (whiteTex == null) {
            NativeImage img = new NativeImage(2, 2, true);
            for (int x = 0; x < 2; x++) for (int y = 0; y < 2; y++) img.setColorArgb(x, y, 0xFFFFFFFF);
            whiteTex = Identifier.of("mycosmetics", "solid_white_1x1");
            MinecraftClient.getInstance().getTextureManager().registerTexture(whiteTex, new NativeImageBackedTexture(whiteTex::toString, img));
        }
        return whiteTex;
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.invisible) return;
        if (state.playerName != null && !state.playerName.getString().equals(client.player.getName().getString())) return;
        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        VertexConsumerProvider.Immediate imm = client.getBufferBuilders().getEntityVertexConsumers();

        if (cfg.wingStyle != null && !"NONE".equals(cfg.wingStyle)) {
            float flap = MathHelper.sin(state.age * 0.20f) * 0.28f + 0.38f;
            if (state.isGliding) flap = MathHelper.sin(state.age * 0.62f) * 0.52f + 0.60f;
            if ("CUSTOM".equals(cfg.wingStyle)) {
                Identifier tex = TextureManager.getTexture("wings", cfg.selectedWingFile);
                if (tex != null) { renderCustomWing(matrices, imm, tex, light, flap, true); renderCustomWing(matrices, imm, tex, light, flap, false); }
            
