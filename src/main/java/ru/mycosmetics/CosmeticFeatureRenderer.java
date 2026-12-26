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
    private static final Map<String, Identifier> ICONS = new HashMap<>();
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
        p("CAT_EARS_BLACK",28,28,36,255,130,175,45,45,55); p("CAT_EARS_WHITE",245,245,250,255,130,175,215,215,225);
        p("CAT_EARS_FOX",225,105,25,255,245,235,45,35,30); p("CAT_EARS_PURPLE",75,25,125,215,115,255,35,20,55);
        p("HORNS",45,15,20,155,20,35,240,50,70); p("HORNS_GOLD",135,95,20,215,165,35,255,230,95);
        p("HORNS_ICE",25,75,125,75,175,235,205,245,255); p("HORNS_VOID",25,10,45,95,25,165,195,75,255);
        p("HALO",255,210,60,255,240,120,255,255,210); p("HALO_VOID",135,25,215,195,65,255,240,175,255);
        p("HALO_CRIMSON",185,15,35,245,45,65,255,145,155); p("HALO_CYBER",0,175,215,0,235,255,185,255,255);
        p("CROWN",245,185,30,255,215,60,235,25,60); p("CROWN_ICE",75,165,225,145,225,255,0,245,255);
        p("CROWN_DARK",35,35,42,65,65,78,175,35,235); p("VISOR",25,28,36,0,225,255,220,255,255);
        p("VISOR_RED",25,28,36,245,35,55,255,165,165); p("VISOR_GOLD",35,30,25,255,195,35,255,245,165);
        p("HEADPHONES",30,32,38,135,45,235,195,125,255); p("TOPHAT",24,24,30,195,30,45,245,195,45);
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
        p("MINION",250,215,35,35,95,185,185,195,205); p("MINION_EVIL",145,55,215,35,35,45,235,235,245);
        p("AMONGUS_RED",220,30,40,145,215,245,165,20,30); p("AMONGUS_CYAN",45,225,235,215,250,255,25,155,175);
        p("AMONGUS_PURPLE",135,45,215,185,235,255,85,25,155); p("AMONGUS_GOLD",245,195,35,215,245,255,195,140,20);
        p("DRAGON",45,32,65,150,45,220,220,60,255); p("DRAGON_FIRE",115,25,15,235,85,20,255,215,45);
        p("DRAGON_ICE",25,75,125,75,185,245,215,250,255); p("WISP",180,250,255,0,210,255,125,240,255);
        p("WISP_SOUL",165,255,215,25,215,135,115,255,185); p("SLIME",95,225,95,40,145,45,20,40,20);
        p("SLIME_MAGMA",65,20,15,235,75,20,255,205,35); p("GHOST",242,246,255,230,238,255,255,140,175);
        p("GHOST_VOID",45,25,75,85,45,135,215,75,255); p("CUBE",240,185,45,40,200,255,255,235,115);
        p("CUBE_RUBY",45,45,55,235,30,55,255,115,135); p("CUBE_EMERALD",45,45,55,30,215,95,135,255,175);
        p("MINI_BEE",245,195,35,35,30,25,215,240,255); p("MINI_ROBOT",115,125,138,65,75,88,0,230,255);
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

    private static int blend(int cA, int cB, double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        int r = (int)(((cA>>16)&0xFF)*(1-t)+((cB>>16)&0xFF)*t), g = (int)(((cA>>8)&0xFF)*(1-t)+((cB>>8)&0xFF)*t), b = (int)((cA&0xFF)*(1-t)+(cB&0xFF)*t);
        return (r<<16)|(g<<8)|b;
    }

    private static int withAlpha(int rgb, double a) { return ((int)(Math.max(0.0, Math.min(1.0, a))*255.0)<<24)|(rgb&0xFFFFFF); }

    public static Identifier getItemIcon(String id) {
        if (ICONS.containsKey(id)) return ICONS.get(id);
        int S = 512; NativeImage img = new NativeImage(S, S, true); int[] p = getPalette(id);
        int c0 = (p[0]<<16)|(p[1]<<8)|p[2], c1 = (p[3]<<16)|(p[4]<<8)|p[5], c2 = (p[6]<<16)|(p[7]<<8)|p[8];
        double aa = 0.004;
        for (int x = 0; x < S; x++) {
            for (int y = 0; y < S; y++) {
                double u = (x+0.5)/S, v = (y+0.5)/S, symU = Math.abs(u-0.5)*2.0; int col = 0;
                if (id.equals("VALKYRIE")||id.equals("ABYSS")||id.equals("ROSE")||id.equals("PREDATOR")||id.equals("MECHA")||id.equals("THORN")||id.equals("PHOENIX")||id.equals("FROST")||id.equals("SHADOW")||id.equals("SAKURA")||id.equals("SOLAR")||id.equals("VOID")||id.equals("EMERALD")||id.equals("RUBY")||id.equals("SAPPHIRE")||id.equals("AMETHYST")||id.equals("CYBER_PINK")||id.equals("TOXIC")||id.equals("ANGEL_DARK")||id.equals("ASTRAL")) {
                    double len = 0.92 - v*0.45 + Math.sin(v*24.0)*0.045;
                    double edge = Math.min(Math.min(symU-0.12, len-symU), Math.min(v-0.16, 0.84-v));
                    if (edge > -aa) {
                        double r = (symU-0.12)/Math.max(0.01, len-0.12);
                        int grad = r < 0.55 ? blend(c0, c1, r/0.55) : blend(c1, c2, (r-0.55)/0.45);
                        col = withAlpha(blend(0, grad, 0.85+0.15*Math.sin(v*48.0)), (edge+aa)/(2*aa));
                    }
                } else if (id.startsWith("MINION")) {
                    double edge = Math.min(Math.min(u-0.30, 0.70-u), Math.min(v-0.18, 0.82-v));
                    if (edge > -aa) {
                        int base = v > 0.58 ? c1 : c0;
                        if (Math.hypot(u-0.5, v-0.38) < 0.11) base = Math.hypot(u-0.5, v-0.38) < 0.07 ? 0xFFFFFF : c2;
                        col = withAlpha(base, (edge+aa)/(2*aa));
                    }
                } else if (id.startsWith("AMONGUS")) {
                    double body = Math.min(Math.min(u-0.28, 0.72-u), Math.min(v-0.20, 0.82-v));
                    if (v > 0.68 && Math.abs(u-0.5) < 0.06) body = -1;
                    if (body > -aa) {
                        int base = (u > 0.44 && u < 0.74 && v > 0.30 && v < 0.46) ? c1 : c0;
                        col = withAlpha(base, (body+aa)/(2*aa));
                    }
                } else if (id.startsWith("KATANAS")) {
                    double edge = Math.min(Math.max(0.048-Math.abs((u-0.5)-(v-0.5)), 0.048-Math.abs((u-0.5)+(v-0.5))), Math.min(v-0.14, 0.86-v));
                    if (edge > -aa) col = withAlpha(v>0.68?0x263238:(v>0.61?c2:blend(c0,c1,v/0.61)), (edge+aa)/(2*aa));
                } else if (id.startsWith("SCYTHE") || id.startsWith("AXE")) {
                    double eH = Math.min(0.032-Math.abs((u-0.38)-(v-0.5)*0.35), Math.min(v-0.14, 0.88-v));
                    double eB = Math.min(Math.min(v-0.14, 0.30-v), Math.min(u-0.28, 0.82-u));
                    double edge = Math.max(eH, eB);
                    if (edge > -aa) col = withAlpha(eB>eH?blend(c1,c2,(v-0.14)/0.16):c0, (edge+aa)/(2*aa));
                } else if (id.startsWith("BACKPACK") || id.startsWith("JETPACK") || id.startsWith("QUIVER")) {
                    double edge = Math.min(Math.min(u-0.26, 0.74-u), Math.min(v-0.20, 0.82-v));
                    if (edge > -aa) col = withAlpha(v<0.36?c1:(Math.abs(u-0.5)<0.05?c2:blend(c0,c1,(v-0.20)/0.62)), (edge+aa)/(2*aa));
                } else if (id.startsWith("GREATSWORD") || id.startsWith("TRIDENT") || id.startsWith("GUITAR")) {
                    double edge = Math.min(0.065-Math.abs(u-0.5), Math.min(v-0.14, 0.86-v));
                    if (edge > -aa) col = withAlpha(v>0.66?c2:blend(c0,c1,1.0-Math.abs(u-0.5)/0.065), (edge+aa)/(2*aa));
                } else if (id.startsWith("CAPE_")) {
                    double edge = Math.min(Math.min(u-0.28, 0.72-u), Math.min(v-0.14, 0.88-v));
                    if (edge > -aa) { double t = (v-0.14)/0.74; col = withAlpha(t<0.6?blend(c0,c1,t/0.6):blend(c1,c2,(t-0.6)/0.4), (edge+aa)/(2*aa)); }
                } else if (id.startsWith("CAT_EARS") || id.startsWith("HORNS")) {
                    double edge = Math.max(Math.min(Math.min(u-0.18,0.40-u),Math.min(v-0.22,0.76-v)), Math.min(Math.min(u-0.60,0.82-u),Math.min(v-0.22,0.76-v)));
                    if (edge > -aa) col = withAlpha(blend(c2,c0,(v-0.22)/0.54), (edge+aa)/(2*aa));
                } else if (id.startsWith("HALO") || id.startsWith("AURA_")) {
                    double edge = 0.13 - Math.abs(Math.hypot((u-0.5)*1.0, (v-0.5)*2.0) - 0.62);
                    if (edge > -aa) col = withAlpha(blend(c0,c2,u), (edge+aa)/(2*aa));
                } else if (id.startsWith("CROWN") || id.startsWith("TOPHAT") || id.startsWith("HEADPHONES") || id.startsWith("VISOR") || id.startsWith("CHOKER") || id.startsWith("BELT_")) {
                    double edge = Math.min(Math.min(u-0.18, 0.82-u), Math.min(v-0.34, 0.66-v));
                    if (edge > -aa) col = withAlpha(Math.abs(u-0.5)<0.12?c1:blend(c0,c2,u), (edge+aa)/(2*aa));
                } else if (id.endsWith("CHAIN")) {
                    double eR = Math.min(0.055-Math.abs(Math.hypot(u-0.5,v-0.42)-0.27), 0.65-v);
                    double eP = Math.min(Math.min(u-0.42,0.58-u), Math.min(v-0.62,0.82-v));
                    double edge = Math.max(eR, eP);
                    if (edge > -aa) col = withAlpha(eP>eR?blend(c1,c2,(v-0.62)/0.20):c0, (edge+aa)/(2*aa));
                } else if (id.startsWith("SCARF") || id.startsWith("BANDANA") || id.startsWith("TIE")) {
                    double edge = Math.max(Math.min(Math.min(u-0.22,0.78-u),Math.min(v-0.28,0.46-v)), Math.min(Math.min(u-0.44,0.62-u),Math.min(v-0.46,0.80-v)));
                    if (edge > -aa) col = withAlpha(v>0.46?blend(c1,c2,(v-0.46)/0.34):c0, (edge+aa)/(2*aa));
                } else if (id.contains("TAIL")) {
                    double edge = Math.min(0.13-Math.abs(u-(0.5+Math.sin(v*6.0)*0.14)), Math.min(v-0.18, 0.84-v));
                    if (edge > -aa) { double t = (v-0.18)/0.66; col = withAlpha(t<0.5?blend(c0,c1,t*2):blend(c1,c2,(t-0.5)*2), (edge+aa)/(2*aa)); }
                } else if (id.equals("HEART")) {
                    double dx = Math.abs(u-0.5)*2.4, dy = (0.52-v)*2.4;
                    double edge = 0.55 - (dx*dx + Math.pow(dy - Math.sqrt(Math.max(0, dx))*0.75, 2));
                    if (edge > -aa) col = withAlpha(blend(c0, c1, 1.0-v), (edge+aa)/(2*aa));
                } else if (id.equals("SPARKLE") || id.equals("SNOWFLAKE") || id.equals("ENCHANT") || id.equals("CRIT")) {
                    double dx = Math.abs(u-0.5), dy = Math.abs(v-0.5);
                    double edge = 0.28 - (Math.pow(dx, 0.65) + Math.pow(dy, 0.65));
                    if (edge > -aa) col = withAlpha(blend(c1, c0, (dx+dy)*2.0), (edge+aa)/(2*aa));
                } else {
                    double dist = Math.hypot(u-0.5, v-0.5), edge = 0.26 - dist;
                    if (edge > -aa) col = withAlpha(blend(c1, c0, dist/0.26), (edge+aa)/(2*aa));
                }
                img.setColorArgb(x, y, col);
            }
        }
        Identifier texId = Identifier.of("mycosmetics", "icon_uhd2_" + id.toLowerCase());
        MinecraftClient.getInstance().getTextureManager().registerTexture(texId, new NativeImageBackedTexture(texId::toString, img));
        ICONS.put(id, texId); return texId;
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
            } else { renderSculptedWing(matrices, imm, cfg.wingStyle, light            } else { renderSculptedWing(matrices, imm, cfg.wingStyle, light, state.age, flap, true); renderSculptedWing(matrices, imm, cfg.wingStyle, light, state.age, flap, false); }
        }

        if (cfg.backStyle != null && !"NONE".equals(cfg.backStyle)) {
            int[] p = getPalette(cfg.backStyle);
            if (cfg.backStyle.startsWith("KATANAS")) { renderDetailedKatana(matrices, imm, light, 36.0f, p); renderDetailedKatana(matrices, imm, light, -36.0f, p); }
            else if (cfg.backStyle.startsWith("SCYTHE") || cfg.backStyle.startsWith("AXE")) {
                matrices.push(); matrices.translate(0.0f, 0.32f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-32.0f));
                box(matrices, imm, light, -0.022f,-0.58f,-0.022f, 0.022f,0.58f,0.022f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.02f,-0.60f,-0.018f, 0.32f,-0.50f,0.018f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, 0.05f,-0.50f,-0.012f, 0.44f,-0.45f,0.012f, p[6],p[7],p[8]);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("GREATSWORD") || cfg.backStyle.startsWith("TRIDENT") || cfg.backStyle.startsWith("GUITAR")) {
                matrices.push(); matrices.translate(0.0f, 0.32f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25.0f));
                box(matrices, imm, light, -0.045f,-0.48f,-0.015f, 0.045f,0.42f,0.015f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, -0.02f,-0.46f,-0.018f, 0.02f,0.40f,0.018f, p[3],p[4],p[5]);
                box(matrices, imm, light, -0.11f,-0.52f,-0.03f, 0.11f,-0.48f,0.03f, p[6],p[7],p[8]);
                box(matrices, imm, light, -0.025f,-0.72f,-0.02f, 0.025f,-0.52f,0.02f, 35,30,28);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("BACKPACK") || cfg.backStyle.startsWith("JETPACK") || cfg.backStyle.startsWith("QUIVER")) {
                matrices.push(); matrices.translate(0.0f, 0.34f, 0.20f);
                box(matrices, imm, light, -0.19f,-0.22f,-0.06f, 0.19f,0.22f,0.11f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.20f,-0.24f,-0.07f, 0.20f,-0.11f,0.12f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.12f,-0.24f,0.115f, -0.08f,0.22f,0.135f, p[6],p[7],p[8]);
                box(matrices, imm, 15728880, 0.08f,-0.24f,0.115f, 0.12f,0.22f,0.135f, p[6],p[7],p[8]);
                matrices.pop();
            } else if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex == null) tex = getItemIcon("ABYSS");
                matrices.push(); matrices.translate(0.0f, 0.38f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
                box(matrices, imm, light, -0.30f,-0.36f,-0.015f, 0.30f,0.36f,0.005f, 60,65,75);
                drawQuad(matrices, imm, tex, light, -0.28f,-0.34f, 0.28f,0.34f, 255,255,255,255);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("CAPE")) {
                Identifier tex = "CAPE_CUSTOM".equals(cfg.backStyle) ? TextureManager.getTexture("capes", cfg.selectedBackFile) : getItemIcon(cfg.backStyle);
                if (tex == null) tex = getItemIcon("CAPE_ABYSS");
                matrices.push(); matrices.translate(0.0f, 0.02f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f, 65.0f)));
                drawQuad(matrices, imm, tex, light, -0.28f,0.0f, 0.28f,0.92f, 255,255,255,255);
                matrices.pop();
            }
        }

        if (cfg.neckStyle != null && !"NONE".equals(cfg.neckStyle)) {
            int[] p = getPalette(cfg.neckStyle);
            matrices.push(); this.getContextModel().body.applyTransform(matrices);
            if (cfg.neckStyle.endsWith("CHAIN")) {
                box(matrices, imm, light, -0.16f,0.00f,-0.14f, 0.16f,0.035f,0.14f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.11f,0.035f,-0.145f, -0.07f,0.18f,-0.13f, p[3],p[4],p[5]);
                box(matrices, imm, light, 0.07f,0.035f,-0.145f, 0.11f,0.18f,-0.13f, p[3],p[4],p[5]);
                box(matrices, imm, light, -0.055f,0.18f,-0.155f, 0.055f,0.29f,-0.13f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, -0.03f,0.205f,-0.165f, 0.03f,0.265f,-0.15f, p[6],p[7],p[8]);
            } else if (cfg.neckStyle.startsWith("CHOKER")) {
                box(matrices, imm, light, -0.18f,-0.02f,-0.15f, 0.18f,0.045f,0.15f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, -0.025f,-0.005f,-0.185f, 0.025f,0.03f,-0.15f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.12f,-0.005f,-0.18f, -0.07f,0.03f,-0.15f, p[6],p[7],p[8]);
                box(matrices, imm, 15728880, 0.07f,-0.005f,-0.18f, 0.12f,0.03f,-0.15f, p[6],p[7],p[8]);
            } else {
                box(matrices, imm, light, -0.27f,-0.03f,-0.17f, 0.27f,0.08f,0.17f, p[0],p[1],p[2]);
                box(matrices, imm, light, 0.04f,0.08f,-0.18f, 0.17f,0.36f,-0.14f, p[3],p[4],p[5]);
                box(matrices, imm, light, 0.04f,0.36f,-0.18f, 0.17f,0.41f,-0.14f, p[6],p[7],p[8]);
            }
            matrices.pop();
        }

        if (cfg.headStyle != null && !"NONE".equals(cfg.headStyle)) {
            int[] p = getPalette(cfg.headStyle);
            matrices.push(); this.getContextModel().head.applyTransform(matrices);
            if (cfg.headStyle.startsWith("HALO")) {
                matrices.translate(0.0f, -0.62f + MathHelper.sin(state.age * 0.1f) * 0.03f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.age * 2.5f));
                box(matrices, imm, 15728880, -0.18f,-0.015f,-0.18f, 0.18f,0.015f,-0.14f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.18f,-0.015f,0.14f, 0.18f,0.015f,0.18f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.18f,-0.015f,-0.14f, -0.14f,0.015f,0.14f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, 0.14f,-0.015f,-0.14f, 0.18f,0.015f,0.14f, p[0],p[1],p[2]);
            } else if (cfg.headStyle.startsWith("CROWN") || cfg.headStyle.equals("TOPHAT")) {
                box(matrices, imm, light, -0.26f,-0.55f,-0.26f, 0.26f,-0.49f,0.26f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.26f,-0.63f,-0.26f, -0.16f,-0.55f,-0.18f, p[3],p[4],p[5]);
                box(matrices, imm, light, -0.05f,-0.65f,-0.26f, 0.05f,-0.55f,-0.18f, p[3],p[4],p[5]);
                box(matrices, imm, light, 0.16f,-0.63f,-0.26f, 0.26f,-0.55f,-0.18f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.03f,-0.54f,-0.275f, 0.03f,-0.50f,-0.255f, p[6],p[7],p[8]);
            } else if (cfg.headStyle.startsWith("VISOR") || cfg.headStyle.equals("HEADPHONES")) {
                box(matrices, imm, light, -0.27f,-0.34f,-0.285f, 0.27f,-0.19f,-0.245f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, -0.24f,-0.31f,-0.295f, 0.24f,-0.22f,-0.275f, p[3],p[4],p[5]);
            } else if (cfg.headStyle.startsWith("CAT_EARS")) {
                box(matrices, imm, light, -0.26f,-0.51f,-0.03f, 0.26f,-0.48f,0.03f, 35,35,42);
                box(matrices, imm, light, -0.24f,-0.62f,-0.04f, -0.08f,-0.50f,0.04f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.20f,-0.60f,-0.048f, -0.12f,-0.51f,-0.035f, p[3],p[4],p[5]);
                box(matrices, imm, light, 0.08f,-0.62f,-0.04f, 0.24f,-0.50f,0.04f, p[0],p[1],p[2]);
                box(matrices, imm, light, 0.12f,-0.60f,-0.048f, 0.20f,-0.51f,-0.035f, p[3],p[4],p[5]);
            } else {
                box(matrices, imm, light, -0.25f,-0.56f,-0.07f, -0.15f,-0.49f,0.03f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.28f,-0.64f,-0.09f, -0.19f,-0.56f,-0.01f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.26f,-0.71f,-0.11f, -0.20f,-0.64f,-0.05f, p[6],p[7],p[8]);
                box(matrices, imm, light, 0.15f,-0.56f,-0.07f, 0.25f,-0.49f,0.03f, p[0],p[1],p[2]);
                box(matrices, imm, light, 0.19f,-0.64f,-0.09f, 0.28f,-0.56f,-0.01f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, 0.20f,-0.71f,-0.11f, 0.26f,-0.64f,-0.05f, p[6],p[7],p[8]);
            }
            matrices.pop();
        }

        if (cfg.waistStyle != null && !"NONE".equals(cfg.waistStyle)) {
            int[] p = getPalette(cfg.waistStyle);
            matrices.push(); this.getContextModel().body.applyTransform(matrices);
            float wag = MathHelper.sin(state.age * 0.18f) * 14.0f;
            if (cfg.waistStyle.contains("FOX") || cfg.waistStyle.contains("WOLF")) {
                matrices.translate(0.0f, 0.65f, 0.14f); matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32.0f));
                float[] sizes = {0.08f, 0.11f, 0.12f, 0.09f};
                for (int s = 0; s < 4; s++) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.45f));
                    int r = s==3?p[6]:(int)MathHelper.lerp(s/3f,p[0],p[3]), g = s==3?p[7]:(int)MathHelper.lerp(s/3f,p[1],p[4]), b = s==3?p[8]:(int)MathHelper.lerp(s/3f,p[2],p[5]);
                    box(matrices, imm, light, -sizes[s],-sizes[s],0.0f, sizes[s],sizes[s],0.16f, r,g,b);
                    matrices.translate(0.0f, -0.02f, 0.15f);
                }
            } else if (cfg.waistStyle.contains("TAIL")) {
                matrices.translate(0.0f, 0.66f, 0.14f); matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f));
                for (int s = 0; s < 4; s++) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.55f));
                    box(matrices, imm, light, -0.025f,-0.025f,0.0f, 0.025f,0.025f,0.14f, p[0],p[1],p[2]);
                    matrices.translate(0.0f, -0.015f, 0.135f);
                }
                box(matrices, imm, 15728880, -0.07f,-0.035f,0.0f, 0.07f,0.035f,0.10f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.04f,-0.025f,0.10f, 0.04f,0.025f,0.16f, p[6],p[7],p[8]);
            } else if (cfg.waistStyle.startsWith("AURA_")) {
                matrices.translate(0.0f, 0.65f, 0.0f); matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 4.0f));
                box(matrices, imm, 15728880, -0.45f,-0.02f,-0.45f, 0.45f,0.02f,-0.41f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, -0.45f,-0.02f,0.41f, 0.45f,0.02f,0.45f, p[0],p[1],p[2]);
                box(matrices, imm, 15728880, -0.45f,-0.02f,-0.45f, -0.41f,0.02f,0.45f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, 0.41f,-0.02f,-0.45f, 0.45f,0.02f,0.45f, p[3],p[4],p[5]);
            } else {
                matrices.translate(-0.28f, 0.68f, 0.0f); matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
                box(matrices, imm, light, -0.03f,-0.03f,-0.45f, 0.03f,0.03f,0.55f, p[0],p[1],p[2]);
                box(matrices, imm, light, -0.055f,-0.055f,-0.47f, 0.055f,0.055f,-0.44f, p[3],p[4],p[5]);
                box(matrices, imm, 15728880, -0.024f,-0.024f,-0.68f, 0.024f,0.024f,-0.47f, p[6],p[7],p[8]);
            }
            matrices.pop();
        }

        if (cfg.petStyle != null && !"NONE".equals(cfg.petStyle)) renderDetailedPet(matrices, imm, cfg.petStyle, light, state.age, state.handSwinging, limbDistance);
        imm.draw();
    }

    private void renderDetailedPet(MatrixStack matrices, VertexConsumerProvider pr, String style, int light, float age, boolean attacking, float walkSpeed) {
        int[] p = getPalette(style);
        matrices.push();
        if (attacking) {
            float orbit = age * 0.45f;
            matrices.translate(MathHelper.sin(orbit) * 0.65f, 0.25f + MathHelper.sin(age * 0.5f) * 0.15f, -1.85f + MathHelper.cos(orbit) * 0.65f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 16.0f));
        } else {
            float bob = MathHelper.abs(MathHelper.sin(age * 0.25f)) * (0.04f + walkSpeed * 0.18f);
            matrices.translate(0.58f + MathHelper.sin(age * 0.08f) * 0.08f, 0.85f - bob, 0.35f + MathHelper.cos(age * 0.08f) * 0.08f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(age * 0.12f) * 18.0f));
        }
        if (style.startsWith("MINION")) {
            box(matrices, pr, light, -0.11f,-0.22f,-0.09f, 0.11f,0.08f,0.09f, p[0],p[1],p[2]);
            box(matrices, pr, light, -0.115f,0.04f,-0.095f, 0.115f,0.22f,0.095f, p[3],p[4],p[5]);
            box(matrices, pr, light, -0.12f,-0.12f,-0.098f, 0.12f,-0.07f,0.098f, 25,25,30);
            box(matrices, pr, 15728880, -0.055f,-0.14f,-0.115f, 0.055f,-0.04f,-0.09f, p[6],p[7],p[8]);
            box(matrices, pr, 15728880, -0.035f,-0.12f,-0.12f, 0.035f,-0.06f,-0.11f, 255,255,255);
            box(matrices, pr, light, -0.015f,-0.105f,-0.125f, 0.015f,-0.075f,-0.118f, 35,25,20);
        } else if (style.startsWith("AMONGUS")) {
            box(matrices, pr, light, -0.12f,-0.22f,-0.09f, 0.12f,0.14f,0.09f, p[0],p[1],p[2]);
            box(matrices, pr, light, -0.09f,-0.14f,0.09f, 0.09f,0.10f,0.16f, p[6],p[7],p[8]);
            box(matrices, pr, 15728880, -0.08f,-0.14f,-0.115f, 0.08f,-0.03f,-0.085f, p[3],p[4],p[5]);
            float step = MathHelper.sin(age * 0.35f) * 0.06f;
            box(matrices, pr, light, -0.10f,0.14f,-0.06f+step, -0.02f,0.24f,0.06f+step, p[0],p[1],p[2]);
            box(matrices, pr, light, 0.02f,0.14f,-0.06f-step, 0.10f,0.24f,0.06f-step, p[0],p[1],p[2]);
        } else if (style.startsWith("DRAGON")) {
            box(matrices, pr, light, -0.09f,-0.08f,-0.10f, 0.09f,0.08f,0.10f, p[0],p[1],p[2]);
            box(matrices, pr, light, -0.06f,-0.02f,-0.17f, 0.06f,0.06f,-0.10f, p[0],p[1],p[2]);
            float wf = MathHelper.sin(age * 0.55f) * 28.0f;
            matrices.push(); matrices.translate(-0.09f,-0.02f,0.0f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf)); box(matrices, pr, 15728880, -0.16f,-0.02f,-0.04f, 0.0f,0.01f,0.05f, p[3],p[4],p[5]); matrices.pop();
            matrices.push(); matrices.translate(0.09f,-0.02f,0.0f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf)); box(matrices, pr, 15728880, 0.0f,-0.02f,-0.04f, 0.16f,0.01f,0.05f, p[3],p[4],p[5]); matrices.pop();
        } else {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 3.0f));
            box(matrices, pr, light, -0.10f,-0.10f,-0.10f, 0.10f,0.10f,0.10f, p[0],p[1],p[2]);
            box(matrices, pr, 15728880, -0.06f,-0.06f,-0.105f, 0.06f,0.06f,0.105f, p[3],p[4],p[5]);
        }
        matrices.pop();
    }

    private void renderSculptedWing(MatrixStack matrices, VertexConsumerProvider pr, String style, int light, float age, float flap, boolean left) {
        int[] p = getPalette(style); int[] c0 = {p[0],p[1],p[2]}, c1 = {p[3],p[4],p[5]}, c2 = {p[6],p[7],p[8]};
        boolean spikes = "THORN".equals(style) || "PREDATOR".equals(style) || "MECHA".equals(style) || "VOID".equals(style);
        float dir = left ? -1.0f : 1.0f;
        matrices.push(); matrices.translate(dir * 0.06f, 0.14f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        for (int b = 0; b < 6; b++) {
            float t = b / 5.0f, xA = b * 0.075f, xB = xA + 0.085f, yOff = -b * 0.008f;
            box(matrices, pr, light, left?-xB:xA, -0.065f+yOff, -0.028f, left?-xA:xB, 0.025f+yOff, 0.028f, (int)MathHelper.lerp(t,c0[0],c1[0]), (int)MathHelper.lerp(t,c0[1],c1[1]), (int)MathHelper.lerp(t,c0[2],c1[2]));
        }
        float[] lens = {1.02f,0.98f,0.93f,0.87f,0.80f,0.72f,0.64f,0.55f,0.46f,0.38f,0.30f}, angs = {-20,-11,-2,7,16,25,34,43,52,61,70};
        for (int i = 0; i < 11; i++) {
            matrices.push(); matrices.translate(dir * (0.46f - i * 0.041f), -0.03f, i % 2 == 0 ? 0.008f : -0.008f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -angs[i] : angs[i]));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 1 : -1) * MathHelper.sin(age * 0.20f - i * 0.28f) * 8.0f));
            float len = lens[i];
            for (int s = 0; s < 8; s++) {
                float t = (s + 0.5f) / 8f, k = t < 0.55f ? t / 0.55f : (t - 0.55f) / 0.45f;
                int[] a = t < 0.55f ? c0 : c1, b = t < 0.55f ? c1 : c2;
                float pA = len * (s / 8f), pB = len * ((s + 1) / 8f), hH = 0.036f * (1 - (s / 8f) * 0.48f), hZ = 0.013f * (1 - (s / 8f) * 0.40f);
                box(matrices, pr, s >= 6 ? 15728880 : light, left?-pB:pA, -hH, -hZ, left?-pA:pB, hH, hZ, (int)MathHelper.lerp(k,a[0],b[0]), (int)MathHelper.lerp(k,a[1],b[1]), (int)MathHelper.lerp(k,a[2],b[2]));
            }
            if (spikes && i % 2 == 0) { float sp = len * 0.48f; box(matrices, pr, 15728880, left?-sp-0.025f:sp, 0.032f, -0.006f, left?-sp:sp+0.025f, 0.075f, 0.006f, c2[0],c2[1],c2[2]); }
            matrices.pop();
        }
        matrices.pop();
    }

    private void renderDetailedKatana(MatrixStack matrices, VertexConsumerProvider pr, int light, float angleZ, int[] p) {
        matrices.push(); matrices.translate(0.0f, 0.32f, 0.15f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angleZ));
        box(matrices, pr, light, -0.024f,-0.45f,-0.012f, 0.012f,0.36f,0.012f, p[0],p[1],p[2]);
        box(matrices, pr, 15728880, 0.012f,-0.45f,-0.010f, 0.025f,0.38f,0.010f, p[3],p[4],p[5]);
        box(matrices, pr, light, -0.065f,-0.48f,-0.045f, 0.065f,-0.445f,0.045f, p[6],p[7],p[8]);
        box(matrices, pr, light, -0.022f,-0.68f,-0.018f, 0.022f,-0.48f,0.018f, 28,28,36);
        box(matrices, pr, light, -0.026f,-0.71f,-0.022f, 0.026f,-0.68f,0.022f, p[6],p[7],p[8]);
        matrices.pop();
    }

    private void renderCustomWing(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float angle, boolean left) {
        matrices.push(); matrices.translate(left ? -0.07f : 0.07f, 0.16f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? angle : -angle));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        if (left) drawQuad(matrices, pr, tex, light, -0.95f,-0.28f, 0.0f,0.62f, 255,255,255,245);
        else drawQuad(matrices, pr, tex, light, 0.0f,-0.28f, 0.95f,0.62f, 255,255,255,245);
        matrices.pop();
    }

    private void drawQuad(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float x2, float y2, int r, int g, int b, int a) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f m = matrices.peek().getPositionMatrix();
        vc.vertex(m,x1,y1,0).color(r,g,b,a).texture(0,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,1);
        vc.vertex(m,x1,y2,0).color(r,g,b,a).texture(0,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,1);
        vc.vertex(m,x2,y2,0).color(r,g,b,a).texture(1,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,1);
        vc.vertex(m,x2,y1,0).color(r,g,b,a).texture(1,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,1);
        vc.vertex(m,x2,y1,0).color(r,g,b,a).texture(1,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,-1);
        vc.vertex(m,x2,y2,0).color(r,g,b,a).texture(1,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,-1);
        vc.vertex(m,x1,y2,0).color(r,g,b,a).texture(0,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,-1);
        vc.vertex(m,x1,y1,0).color(r,g,b,a).texture(0,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,0,-1);
    }

    private void box(MatrixStack matrices, VertexConsumerProvider pr, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(getWhite()));
        Matrix4f m = matrices.peek().getPositionMatrix();
        quad(vc,m, x1,y1,z2, x2,y1,z2, x2,y2,z2, x1,y2,z2, (int)(r*0.92f),(int)(g*0.92f),(int)(b*0.92f),255,light);
        quad(vc,m, x2,y1,z1, x1,y1,z1, x1,y2,z1, x2,y2,z1, (int)(r*0.92f),(int)(g*0.92f),(int)(b*0.92f),255,light);
        quad(vc,m, x1,y1,z1, x1,y1,z2, x1,y2,z2, x1,y2,z1, (int)(r*0.78f),(int)(g*0.78f),(int)(b*0.78f),255,light);
        quad(vc,m, x2,y1,z2, x2,y1,z1, x2,y2,z1, x2,y2,z2, (int)(r*0.78f),(int)(g*0.78f),(int)(b*0.78f),255,light);
        quad(vc,m, x1,y1,z1, x2,y1,z1, x2,y1,z2, x1,y1,z2, r,g,b,255,light);
        quad(vc,m, x1,y2,z2, x2,y2,z2, x2,y2,z1, x1,y2,z1, (int)(r*0.62f),(int)(g*0.62f),(int)(b*0.62f),255,light);
    }

    private void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a, int light) {
        vc.vertex(m,x1,y1,z1).color(r,g,b,a).texture(0,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
        vc.vertex(m,x2,y2,z2).color(r,g,b,a).texture(1,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
        vc.vertex(m,x3,y3,z3).color(r,g,b,a).texture(1,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
        vc.vertex(m,x4,y4,z4).color(r,g,b,a).texture(0,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
    }
}

