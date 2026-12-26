package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import java.util.HashMap;
import java.util.Map;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WHITE = Identifier.ofVanilla("textures/misc/white.png");
    private static final Map<String, Identifier> ICONS = new HashMap<>();

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) { super(context); }

    public static int[] getPalette(String id) {
        return switch (id) {
            case "VALKYRIE" -> new int[]{235,195,85, 250,248,242, 210,228,250};
            case "ABYSS" -> new int[]{18,14,28, 58,22,108, 155,65,225};
            case "ROSE" -> new int[]{245,240,242, 235,110,130, 195,25,55};
            case "PREDATOR" -> new int[]{24,23,28, 95,72,28, 235,180,55};
            case "MECHA" -> new int[]{55,68,78, 110,145,165, 45,210,235};
            case "THORN" -> new int[]{22,65,30, 52,135,58, 140,225,85};
            case "PHOENIX" -> new int[]{120,25,10, 235,95,20, 255,225,60};
            case "FROST" -> new int[]{25,65,115, 95,185,245, 225,248,255};
            case "SHADOW" -> new int[]{12,12,16, 32,34,44, 75,85,110};
            case "SAKURA" -> new int[]{165,65,95, 245,155,185, 255,225,238};
            case "SOLAR" -> new int[]{185,95,15, 250,185,35, 255,250,185};
            case "VOID" -> new int[]{10,5,20, 45,10,85, 195,35,255};
            case "EMERALD" -> new int[]{10,55,35, 25,155,95, 115,245,175};
            case "RUBY" -> new int[]{75,10,20, 175,20,45, 255,95,120};
            case "SAPPHIRE" -> new int[]{15,25,85, 35,85,205, 115,185,255};
            case "AMETHYST" -> new int[]{45,20,75, 125,65,185, 215,165,255};
            case "CYBER_PINK" -> new int[]{35,15,45, 195,35,135, 255,125,215};
            case "TOXIC" -> new int[]{25,45,15, 95,185,25, 195,255,55};
            case "ANGEL_DARK" -> new int[]{20,20,25, 65,65,75, 190,195,210};
            case "ASTRAL" -> new int[]{25,35,75, 85,135,215, 255,215,145};
            case "KATANAS" -> new int[]{165,175,190, 245,55,75, 240,190,45};
            case "KATANAS_ICE" -> new int[]{140,210,245, 40,185,255, 220,250,255};
            case "KATANAS_GOLD" -> new int[]{185,135,25, 250,205,55, 255,245,165};
            case "KATANAS_VOID" -> new int[]{45,20,75, 165,45,245, 225,145,255};
            case "SCYTHE" -> new int[]{55,38,30, 35,35,45, 230,30,55};
            case "SCYTHE_SOUL" -> new int[]{25,45,55, 20,165,185, 95,250,255};
            case "SCYTHE_GOLD" -> new int[]{75,55,25, 215,165,35, 255,235,115};
            case "BACKPACK" -> new int[]{75,98,68, 52,70,48, 95,58,32};
            case "BACKPACK_DESERT" -> new int[]{165,140,95, 130,105,65, 85,60,35};
            case "BACKPACK_SNOW" -> new int[]{210,220,230, 165,180,195, 75,95,125};
            case "BACKPACK_BLACK" -> new int[]{32,34,40, 20,22,26, 185,45,65};
            case "GREATSWORD" -> new int[]{135,145,160, 195,205,220, 240,190,45};
            case "GREATSWORD_FIRE" -> new int[]{85,25,15, 235,85,20, 255,215,55};
            case "GREATSWORD_VOID" -> new int[]{35,15,55, 135,35,215, 215,125,255};
            case "AXE_WAR" -> new int[]{65,45,30, 115,125,135, 215,45,45};
            case "AXE_FROST" -> new int[]{45,65,85, 95,185,235, 215,245,255};
            case "TRIDENT_BACK" -> new int[]{25,115,135, 45,205,215, 165,255,245};
            case "JETPACK" -> new int[]{75,85,95, 185,45,45, 0,225,255};
            case "GUITAR" -> new int[]{145,65,25, 215,125,45, 245,235,215};
            case "QUIVER" -> new int[]{95,58,32, 135,85,45, 235,235,240};
            case "CAPE_ABYSS" -> new int[]{18,14,28, 74,20,140, 170,0,255};
            case "CAPE_ROYAL" -> new int[]{115,15,25, 185,25,45, 245,195,45};
            case "CAPE_FROST" -> new int[]{15,55,105, 45,145,225, 185,240,255};
            case "CAPE_EMERALD" -> new int[]{15,65,35, 35,155,75, 125,245,155};
            case "CAPE_SUN" -> new int[]{165,75,10, 235,155,25, 255,235,95};
            case "CAPE_SHADOW" -> new int[]{15,15,20, 35,35,45, 85,85,105};
            case "CAPE_SAKURA" -> new int[]{155,55,85, 235,135,170, 255,215,230};
            case "CAPE_CYBER" -> new int[]{20,25,35, 0,165,205, 0,245,255};
            case "CAPE_CRIMSON" -> new int[]{55,10,15, 145,15,25, 235,35,55};
            case "CAPE_GOLD" -> new int[]{125,85,15, 215,165,35, 255,235,115};
            case "CAPE_VOID" -> new int[]{10,5,18, 55,15,95, 215,55,255};
            case "CAPE_OCEAN" -> new int[]{10,35,75, 20,95,165, 65,205,235};
            case "CAPE_TOXIC" -> new int[]{20,45,15, 75,165,25, 175,255,45};
            case "CAPE_WHITE" -> new int[]{195,200,210, 235,238,245, 255,215,85};
            case "CAPE_LAVA" -> new int[]{45,15,10, 185,45,15, 255,165,25};
            case "CAPE_MINT" -> new int[]{25,85,75, 65,195,165, 175,255,235};
            case "CAPE_ROSE" -> new int[]{95,15,45, 195,35,95, 255,125,175};
            case "CAPE_STORM" -> new int[]{30,35,55, 65,85,135, 165,205,255};
            case "CAPE_AMBER" -> new int[]{95,45,10, 195,115,20, 255,195,55};
            case "CAPE_NEON" -> new int[]{35,10,55, 185,25,165, 0,235,255};
            case "CAT_EARS_BLACK" -> new int[]{28,28,36, 255,130,175, 45,45,55};
            case "CAT_EARS_WHITE" -> new int[]{245,245,250, 255,130,175, 215,215,225};
            case "CAT_EARS_FOX" -> new int[]{225,105,25, 255,245,235, 45,35,30};
            case "CAT_EARS_PURPLE" -> new int[]{75,25,125, 215,115,255, 35,20,55};
            case "HORNS" -> new int[]{45,15,20, 155,20,35, 240,50,70};
            case "HORNS_GOLD" -> new int[]{135,95,20, 215,165,35, 255,230,95};
            case "HORNS_ICE" -> new int[]{25,75,125, 75,175,235, 205,245,255};
            case "HORNS_VOID" -> new int[]{25,10,45, 95,25,165, 195,75,255};
            case "HALO" -> new int[]{255,210,60, 255,240,120, 255,255,210};
            case "HALO_VOID" -> new int[]{135,25,215, 195,65,255, 240,175,255};
            case "HALO_CRIMSON" -> new int[]{185,15,35, 245,45,65, 255,145,155};
            case "HALO_CYBER" -> new int[]{0,175,215, 0,235,255, 185,255,255};
            case "CROWN" -> new int[]{245,185,30, 255,215,60, 235,25,60};
            case "CROWN_ICE" -> new int[]{75,165,225, 145,225,255, 0,245,255};
            case "CROWN_DARK" -> new int[]{35,35,42, 65,65,78, 175,35,235};
            case "VISOR" -> new int[]{25,28,36, 0,225,255, 220,255,255};
            case "VISOR_RED" -> new int[]{25,28,36, 245,35,55, 255,165,165};
            case "VISOR_GOLD" -> new int[]{35,30,25, 255,195,35, 255,245,165};
            case "HEADPHONES" -> new int[]{30,32,38, 135,45,235, 195,125,255};
            case "TOPHAT" -> new int[]{24,24,30, 195,30,45, 245,195,45};
            case "GOLD_CHAIN" -> new int[]{235,175,35, 255,225,90, 220,30,60};
            case "DIAMOND_CHAIN" -> new int[]{60,210,245, 160,245,255, 0,255,255};
            case "SILVER_CHAIN" -> new int[]{165,175,185, 215,225,235, 95,185,255};
            case "RUBY_CHAIN" -> new int[]{235,175,35, 255,225,90, 245,25,55};
            case "EMERALD_CHAIN" -> new int[]{235,175,35, 255,225,90, 35,225,95};
            case "VOID_CHAIN" -> new int[]{45,35,65, 95,65,135, 195,55,255};
            case "CHOKER" -> new int[]{22,22,28, 200,210,225, 240,245,255};
            case "CHOKER_RED" -> new int[]{22,22,28, 225,35,55, 255,125,135};
            case "CHOKER_GOLD" -> new int[]{22,22,28, 245,195,45, 255,235,125};
            case "CHOKER_NEON" -> new int[]{22,22,28, 0,225,255, 165,255,255};
            case "SCARF" -> new int[]{195,32,42, 175,26,36, 230,230,235};
            case "SCARF_BLUE" -> new int[]{28,85,175, 22,65,145, 220,240,255};
            case "SCARF_GREEN" -> new int[]{32,135,55, 24,105,42, 225,245,225};
            case "SCARF_PURPLE" -> new int[]{95,32,155, 75,22,125, 235,215,255};
            case "SCARF_WHITE" -> new int[]{225,228,235, 195,200,210, 255,195,65};
            case "BANDANA" -> new int[]{28,30,38, 24,26,34, 65,68,82};
            case "BANDANA_RED" -> new int[]{165,24,34, 135,18,26, 235,75,85};
            case "BANDANA_BLUE" -> new int[]{24,65,145, 18,50,115, 75,145,235};
            case "BANDANA_PURPLE" -> new int[]{85,24,135, 65,18,105, 165,75,235};
            case "TIE_RED" -> new int[]{235,235,240, 185,25,35, 235,55,65};
            case "FOX_TAIL" -> new int[]{215,95,20, 245,150,55, 252,248,242};
            case "FOX_TAIL_WHITE" -> new int[]{215,220,230, 238,242,248, 255,255,255};
            case "FOX_TAIL_SHADOW" -> new int[]{25,25,32, 55,35,85, 165,75,235};
            case "FOX_TAIL_GOLD" -> new int[]{215,155,25, 245,205,55, 255,250,205};
            case "DEMON_TAIL" -> new int[]{35,22,32, 220,25,50, 255,60,85};
            case "DEMON_TAIL_VOID" -> new int[]{25,18,38, 145,35,225, 215,115,255};
            case "DEMON_TAIL_ICE" -> new int[]{25,45,65, 45,175,235, 175,245,255};
            case "DEMON_TAIL_GOLD" -> new int[]{45,35,20, 225,175,35, 255,235,115};
            case "BELT_KATANA" -> new int[]{25,25,32, 240,190,40, 230,230,240};
            case "BELT_KATANA_RED" -> new int[]{45,15,20, 240,190,40, 245,45,65};
            case "BELT_KATANA_CYAN" -> new int[]{18,32,42, 240,190,40, 0,235,255};
            case "AURA_RING" -> new int[]{180,60,255, 0,225,255, 235,175,255};
            case "AURA_FIRE" -> new int[]{235,65,15, 255,185,25, 255,240,125};
            case "AURA_FROST" -> new int[]{35,145,235, 125,225,255, 225,250,255};
            case "AURA_TOXIC" -> new int[]{55,185,25, 155,245,45, 225,255,145};
            case "AURA_GOLD" -> new int[]{215,155,25, 255,215,55, 255,250,185};
            case "BELT_POUCHES" -> new int[]{95,58,32, 125,78,42, 225,185,55};
            case "BELT_CHAMPION" -> new int[]{30,30,36, 245,190,35, 235,30,55};
            case "WOLF_TAIL" -> new int[]{75,80,88, 125,130,140, 215,220,228};
            case "CAT_TAIL" -> new int[]{28,28,34, 45,45,55, 255,135,175};
            case "DRAGON" -> new int[]{45,32,65, 150,45,220, 220,60,255};
            case "DRAGON_FIRE" -> new int[]{115,25,15, 235,85,20, 255,215,45};
            case "DRAGON_ICE" -> new int[]{25,75,125, 75,185,245, 215,250,255};
            case "DRAGON_GOLD" -> new int[]{145,105,20, 235,185,45, 255,245,145};
            case "WISP" -> new int[]{180,250,255, 0,210,255, 125,240,255};
            case "WISP_SOUL" -> new int[]{165,255,215, 25,215,135, 115,255,185};
            case "WISP_FIRE" -> new int[]{255,235,145, 255,115,25, 255,185,55};
            case "WISP_VOID" -> new int[]{235,165,255, 155,35,235, 205,95,255};
            case "SLIME" -> new int[]{95,225,95, 40,145,45, 20,40,20};
            case "SLIME_MAGMA" -> new int[]{65,20,15, 235,75,20, 255,205,35};
            case "SLIME_BLUE" -> new int[]{75,175,245, 35,105,185, 15,35,65};
            case "SLIME_PINK" -> new int[]{245,125,175, 195,65,125, 65,20,45};
            case "GHOST" -> new int[]{242,246,255, 230,238,255, 255,140,175};
            case "GHOST_VOID" -> new int[]{45,25,75, 85,45,135, 215,75,255};
            case "GHOST_MINT" -> new int[]{195,255,235, 145,235,205, 45,185,145};
            case "CUBE" -> new int[]{240,185,45, 40,200,255, 255,235,115};
            case "CUBE_RUBY" -> new int[]{45,45,55, 235,30,55, 255,115,135};
            case "CUBE_EMERALD" -> new int[]{45,45,55, 30,215,95, 135,255,175};
            case "MINI_BEE" -> new int[]{245,195,35, 35,30,25, 215,240,255};
            case "MINI_ROBOT" -> new int[]{115,125,138, 65,75,88, 0,230,255};
            default -> new int[]{255,65,125, 255,165,55, 165,75,255};
        };
    }

    private static int blend(int cA, int cB, double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        int r = (int) (((cA >> 16) & 0xFF) * (1.0 - t) + ((cB >> 16) & 0xFF) * t);
        int g = (int) (((cA >> 8) & 0xFF) * (1.0 - t) + ((cB >> 8) & 0xFF) * t);
        int b = (int) ((cA & 0xFF) * (1.0 - t) + (cB & 0xFF) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int withAlpha(int rgb, double alpha) {
        int a = (int) (Math.max(0.0, Math.min(1.0, alpha)) * 255.0);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    public static Identifier getItemIcon(String id) {
        if (ICONS.containsKey(id)) return ICONS.get(id);
        int S = 512;
        NativeImage img = new NativeImage(S, S, true);
        int[] p = getPalette(id);
        int c0 = (p[0] << 16) | (p[1] << 8) | p[2];
        int c1 = (p[3] << 16) | (p[4] << 8) | p[5];
        int c2 = (p[6] << 16) | (p[7] << 8) | p[8];
        double aa = 0.004;

        for (int x = 0; x < S; x++) {
            for (int y = 0; y < S; y++) {
                double u = (x + 0.5) / S, v = (y + 0.5) / S, symU = Math.abs(u - 0.5) * 2.0;
                int col = 0x00000000;

                if (id.startsWith("VALKYRIE") || id.startsWith("ABYSS") || id.startsWith("ROSE") || id.startsWith("PREDATOR") || id.startsWith("MECHA") || id.startsWith("THORN") || id.startsWith("PHOENIX") || id.startsWith("FROST") || id.startsWith("SHADOW") || id.startsWith("SAKURA") || id.startsWith("SOLAR") || id.startsWith("VOID") || id.startsWith("EMERALD") || id.startsWith("RUBY") || id.startsWith("SAPPHIRE") || id.startsWith("AMETHYST") || id.startsWith("CYBER_PINK") || id.startsWith("TOXIC") || id.startsWith("ANGEL_DARK") || id.startsWith("ASTRAL")) {
                    double len = 0.92 - v * 0.45 + Math.sin(v * 24.0) * 0.045;
                    double edge = Math.min(Math.min(symU - 0.12, len - symU), Math.min(v - 0.16, 0.84 - v));
                    if (edge > -aa) {
                        double r = (symU - 0.12) / Math.max(0.01, len - 0.12);
                        int grad = r < 0.55 ? blend(c0, c1, r / 0.55) : blend(c1, c2, (r - 0.55) / 0.45);
                        double feather = 0.85 + 0.15 * Math.sin(v * 48.0);
                        col = withAlpha(blend(0x000000, grad, feather), (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("KATANAS")) {
                    double d1 = 0.048 - Math.abs((u - 0.5) - (v - 0.5));
                    double d2 = 0.048 - Math.abs((u - 0.5) + (v - 0.5));
                    double edge = Math.min(Math.max(d1, d2), Math.min(v - 0.14, 0.86 - v));
                    if (edge > -aa) {
                        int base = v > 0.68 ? 0x263238 : (v > 0.61 ? c2 : blend(c0, c1, v / 0.61));
                        col = withAlpha(base, (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("SCYTHE") || id.startsWith("AXE")) {
                    double eHandle = Math.min(0.032 - Math.abs((u - 0.38) - (v - 0.5) * 0.35), Math.min(v - 0.14, 0.88 - v));
                    double eBlade = Math.min(Math.min(v - 0.14, 0.30 - v), Math.min(u - 0.28, 0.82 - u));
                    double edge = Math.max(eHandle, eBlade);
                    if (edge > -aa) {
                        int base = eBlade > eHandle ? blend(c1, c2, (v - 0.14) / 0.16) : c0;
                        col = withAlpha(base, (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("BACKPACK") || id.startsWith("JETPACK") || id.startsWith("QUIVER")) {
                    double edge = Math.min(Math.min(u - 0.26, 0.74 - u), Math.min(v - 0.20, 0.82 - v));
                    if (edge > -aa) {
                        int base = v < 0.36 ? c1 : (Math.abs(u - 0.5) < 0.05 ? c2 : blend(c0, c1, (v - 0.20) / 0.62));
                        col = withAlpha(base, (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("GREATSWORD") || id.startsWith("TRIDENT") || id.startsWith("GUITAR")) {
                    double edge = Math.min(0.065 - Math.abs(u - 0.5), Math.min(v - 0.14, 0.86 - v));
                    if (edge > -aa) {
                        int base = v > 0.66 ? c2 : blend(c0, c1, 1.0 - Math.abs(u - 0.5) / 0.065);
                        col = withAlpha(base, (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("CAPE_")) {
                    double edge = Math.min(Math.min(u - 0.28, 0.72 - u), Math.min(v - 0.14, 0.88 - v));
                    if (edge > -aa) {
                        double t = (v - 0.14) / 0.74;
                        int base = t < 0.6 ? blend(c0, c1, t / 0.6) : blend(c1, c2, (t - 0.6) / 0.4);
                        col = withAlpha(base, (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("CAT_EARS") || id.startsWith("HORNS")) {
                    double eL = Math.min(Math.min(u - 0.18, 0.40 - u), Math.min(v - 0.22, 0.76 - v));
                    double eR = Math.min(Math.min(u - 0.60, 0.82 - u), Math.min(v - 0.22, 0.76 - v));
                    double edge = Math.max(eL, eR);
                    if (edge > -aa) {
                        int base = blend(c2, c0, (v - 0.22) / 0.54);
                        col = withAlpha(base, (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("HALO")) {
                    double dist = Math.hypot((u - 0.5) * 1.1, (v - 0.5) * 2.2);
                    double edge = 0.14 - Math.abs(dist - 0.60);
                    if (edge > -aa) col = withAlpha(blend(c0, c2, u), (edge + aa) / (2.0 * aa));
                } else if (id.startsWith("CROWN") || id.startsWith("TOPHAT") || id.startsWith("HEADPHONES")) {
                    double edge = Math.min(Math.min(u - 0.20, 0.80 - u), Math.min(v - 0.30, 0.72 - v));
                    if (edge > -aa) col = withAlpha(blend(c1, c0, (v - 0.30) / 0.42), (edge + aa) / (2.0 * aa));
                } else if (id.startsWith("VISOR")) {
                    double edge = Math.min(Math.min(u - 0.16, 0.84 - u), Math.min(v - 0.36, 0.64 - v));
                    if (edge > -aa) {
                        boolean frame = u < 0.22 || u > 0.78 || v < 0.41 || v > 0.59;
                        col = withAlpha(frame ? c0 : blend(c1, c2, u), (edge + aa) / (2.0 * aa));
                    }
                } else if (id.endsWith("CHAIN")) {
                    double dist = Math.hypot(u - 0.5, v - 0.42);
                    double eRing = Math.min(0.055 - Math.abs(dist - 0.27), 0.65 - v);
                    double ePend = Math.min(Math.min(u - 0.42, 0.58 - u), Math.min(v - 0.62, 0.82 - v));
                    double edge = Math.max(eRing, ePend);
                    if (edge > -aa) col = withAlpha(ePend > eRing ? blend(c1, c2, (v - 0.62) / 0.20) : c0, (edge + aa) / (2.0 * aa));
                } else if (id.startsWith("CHOKER")) {
                    double edge = Math.min(Math.min(u - 0.18, 0.82 - u), Math.min(v - 0.42, 0.58 - v));
                    if (edge > -aa) col = withAlpha(Math.abs(u - 0.5) < 0.06 ? c1 : c0, (edge + aa) / (2.0 * aa));
                } else if (id.startsWith("SCARF") || id.startsWith("BANDANA") || id.startsWith("TIE")) {
                    double eTop = Math.min(Math.min(u - 0.22, 0.78 - u), Math.min(v - 0.28, 0.46 - v));
                    double eTail = Math.min(Math.min(u - 0.44, 0.62 - u), Math.min(v - 0.46, 0.80 - v));
                    double edge = Math.max(eTop, eTail);
                    if (edge > -aa) col = withAlpha(eTail > eTop ? blend(c1, c2, (v - 0.46) / 0.34) : c0, (edge + aa) / (2.0 * aa));
                } else if (id.contains("TAIL")) {
                    double wave = 0.5 + Math.sin(v * 6.0) * 0.14;
                    double edge = Math.min(0.13 - Math.abs(u - wave), Math.min(v - 0.18, 0.84 - v));
                    if (edge > -aa) {
                        double t = (v - 0.18) / 0.66;
                        col = withAlpha(t < 0.5 ? blend(c0, c1, t * 2.0) : blend(c1, c2, (t - 0.5) * 2.0), (edge + aa) / (2.0 * aa));
                    }
                } else if (id.startsWith("BELT_")) {
                    double edge = Math.min(Math.min(u - 0.18, 0.82 - u), Math.min(v - 0.42, 0.60 - v));
                    if (edge > -aa) col = withAlpha(Math.abs(u - 0.5) < 0.09 ? c1 : c0, (edge + aa) / (2.0 * aa));
                } else if (id.startsWith("AURA_")) {
                    double dist = Math.hypot((u - 0.5) * 0.9, (v - 0.5) * 1.9);
                    double edge = 0.13 - Math.abs(dist - 0.65);
                    if (edge > -aa) col = withAlpha(blend(c0, c1, u), (edge + aa) / (2.0 * aa));
                } else if (id.startsWith("DRAGON") || id.startsWith("WISP") || id.startsWith("SLIME") || id.startsWith("GHOST") || id.startsWith("CUBE") || id.startsWith("MINI_")) {
                    double dist = Math.hypot(u - 0.5, v - 0.5);
                    double edge = 0.25 - dist;
                    if (edge > -aa) col = withAlpha(blend(c1, c0, dist / 0.25), (edge + aa) / (2.0 * aa));
                } else {
                    double dist = Math.hypot(u - 0.5, v - 0.5);
                    double edge = 0.26 - dist;
                    if (edge > -aa) col = withAlpha(blend(0xFFEA00, 0xFF4081, dist / 0.26), (edge + aa) / (2.0 * aa));
                }
                img.setColorArgb(x, y, col);
            }
        }
        Identifier texId = Identifier.of("mycosmetics", "icon_uhd_" + id.toLowerCase());
        MinecraftClient.getInstance().getTextureManager().registerTexture(texId, new NativeImageBackedTexture(texId::toString, img));
        ICONS.put(id, texId);
        return texId;
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.invisible) return;
        if (state.playerName != null && !state.playerName.getString().equals(client.player.getName().getString())) return;
        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

        if (cfg.wingStyle != null && !"NONE".equals(cfg.wingStyle)) {
            float flap = MathHelper.sin(state.age * 0.20f) * 0.28f + 0.38f;
            if (state.isGliding) flap = MathHelper.sin(state.age * 0.62f) * 0.52f + 0.60f;
            if ("CUSTOM".equals(cfg.wingStyle)) {
                Identifier tex = TextureManager.getTexture("wings", cfg.selectedWingFile);
                if (tex != null) { renderCustomWing(matrices, immediate, tex, light, flap, true); renderCustomWing(matrices, immediate, tex, light, flap, false); }
            } else { renderSculptedWing(matrices, immediate, cfg.wingStyle, light, state.age, flap, true); renderSculptedWing(matrices, immediate, cfg.wingStyle, light, state.age, flap, false); }
        }

        if (cfg.backStyle != null && !"NONE".equals(cfg.backStyle)) {
            int[] p = getPalette(cfg.backStyle);
            if (cfg.backStyle.startsWith("KATANAS")) { renderDetailedKatana(matrices, immediate, light, 36.0f, p); renderDetailedKatana(matrices, immediate, light, -36.0f, p); }
            else if (cfg.backStyle.startsWith("SCYTHE") || cfg.backStyle.startsWith("AXE")) {
                matrices.push(); matrices.translate(0.0f, 0.32f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-32.0f));
                drawBox(matrices, immediate, light, -0.022f, -0.58f, -0.022f, 0.022f, 0.58f, 0.022f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.02f, -0.60f, -0.018f, 0.32f, -0.50f, 0.018f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, 0.05f, -0.50f, -0.012f, 0.44f, -0.45f, 0.012f, p[6], p[7], p[8]);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("GREATSWORD") || cfg.backStyle.startsWith("TRIDENT") || cfg.backStyle.startsWith("GUITAR")) {
                matrices.push(); matrices.translate(0.0f, 0.32f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25.0f));
                drawBox(matrices, immediate, light, -0.045f, -0.48f, -0.015f, 0.045f, 0.42f, 0.015f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, -0.02f, -0.46f, -0.018f, 0.02f, 0.40f, 0.018f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, -0.11f, -0.52f, -0.03f, 0.11f, -0.48f, 0.03f, p[6], p[7], p[8]);
                drawBox(matrices, immediate, light, -0.025f, -0.72f, -0.02f, 0.025f, -0.52f, 0.02f, 35, 30, 28);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("BACKPACK") || cfg.backStyle.startsWith("JETPACK") || cfg.backStyle.startsWith("QUIVER")) {
                matrices.push(); matrices.translate(0.0f, 0.34f, 0.20f);
                drawBox(matrices, immediate, light, -0.19f, -0.22f, -0.06f, 0.19f, 0.22f, 0.11f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.20f, -0.24f, -0.07f, 0.20f, -0.11f, 0.12f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.12f, -0.24f, 0.115f, -0.08f, 0.22f, 0.135f, p[6], p[7], p[8]);
                drawBox(matrices, immediate, 15728880, 0.08f, -0.24f, 0.115f, 0.12f, 0.22f, 0.135f, p[6], p[7], p[8]);
                matrices.pop();
            } else if ("SHIELD".equals(cfg.backStyle)) {
                Identifier shieldTex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (shieldTex == null) shieldTex = getItemIcon("ABYSS");
                matrices.push(); matrices.translate(0.0f, 0.38f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
                drawBox(matrices, immediate, light, -0.30f, -0.36f, -0.015f, 0.30f, 0.36f, 0.005f, 60, 65, 75);
                drawQuad(matrices, immediate, shieldTex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("CAPE")) {
                Identifier capeTex = "CAPE_CUSTOM".equals(cfg.backStyle) ? TextureManager.getTexture("capes", cfg.selectedBackFile) : getItemIcon(cfg.backStyle);
                if (capeTex == null) capeTex = getItemIcon("CAPE_ABYSS");
                matrices.push(); matrices.translate(0.0f, 0.02f, 0.14f);
                float swing = 12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f;
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(swing, 65.0f)));
                drawQuad(matrices, immediate, capeTex, light, -0.28f, 0.0f, 0.28f, 0.92f, 255, 255, 255, 255);
                matrices.pop();
            }
        }

        if (cfg.neckStyle != null && !"NONE".equals(cfg.neckStyle)) {
            int[] p = getPalette(cfg.neckStyle);
            matrices.push(); this.getContextModel().body.applyTransform(matrices);
            if (cfg.neckStyle.endsWith("CHAIN")) {
                drawBox(matrices, immediate, light, -0.16f, 0.00f, -0.14f, 0.16f, 0.035f, 0.14f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.11f, 0.035f, -0.145f, -0.07f, 0.18f, -0.13f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, 0.07f, 0.035f, -0.145f, 0.11f, 0.18f, -0.13f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, -0.055f, 0.18f, -0.155f, 0.055f, 0.29f, -0.13f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, -0.03f, 0.205f, -0.165f, 0.03f, 0.265f, -0.15f, p[6], p[7], p[8]);
            } else if (cfg.neckStyle.startsWith("CHOKER")) {
                drawBox(matrices, immediate, light, -0.18f, -0.02f, -0.15f, 0.18f, 0.045f, 0.15f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, -0.025f, -0.005f, -0.185f, 0.025f, 0.03f, -0.15f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.12f, -0.005f, -0.18f, -0.07f, 0.03f, -0.15f, p[6], p[7], p[8]);
                drawBox(matrices, immediate, 15728880, 0.07f, -0.005f, -0.18f, 0.12f, 0.03f, -0.15f, p[6], p[7], p[8]);
            } else {
                drawBox(matrices, immediate, light, -0.27f, -0.03f, -0.17f, 0.27f, 0.08f, 0.17f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, 0.04f, 0.08f, -0.18f, 0.17f, 0.36f, -0.14f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, 0.04f, 0.36f, -0.18f, 0.17f, 0.41f, -0.14f, p[6], p[7], p[8]);
            }
            matrices.pop();
        }

        if (cfg.headStyle != null && !"NONE".equals(cfg.headStyle)) {
            int[] p = getPalette(cfg.headStyle);
            matrices.push(); this.getContextModel().head.applyTransform(matrices);
            if (cfg.headStyle.startsWith("HALO")) {
                matrices.translate(0.0f, -0.62f + MathHelper.sin(state.age * 0.1f) * 0.03f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.age * 2.5f));
                drawBox(matrices, immediate, 15728880, -0.18f, -0.015f, -0.18f, 0.18f, 0.015f, -0.14f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.18f, -0.015f, 0.14f, 0.18f, 0.015f, 0.18f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.18f, -0.015f, -0.14f, -0.14f, 0.015f, 0.14f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, 0.14f, -0.015f, -0.14f, 0.18f, 0.015f, 0.14f, p[0], p[1], p[2]);
            } else if (cfg.headStyle.startsWith("CROWN") || cfg.headStyle.equals("TOPHAT")) {
                drawBox(matrices, immediate, light, -0.26f, -0.55f, -0.26f, 0.26f, -0.49f, 0.26f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.26f, -0.63f, -0.26f, -0.16f, -0.55f, -0.18f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, -0.05f, -0.65f, -0.26f, 0.05f, -0.55f, -0.18f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, 0.16f, -0.63f, -0.26f, 0.26f, -0.55f, -0.18f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.03f, -0.54f, -0.275f, 0.03f, -0.50f, -0.255f, p[6], p[7], p[8]);
            } else if (cfg.headStyle.startsWith("VISOR") || cfg.headStyle.equals("HEADPHONES")) {
                drawBox(matrices, immediate, light, -0.27f, -0.34f, -0.285f, 0.27f, -0.19f, -0.245f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, -0.24f, -0.31f, -0.295f, 0.24f, -0.22f, -0.275f, p[3], p[4], p[5]);
            } else if (cfg.headStyle.startsWith("CAT_EARS")) {
                drawBox(matrices, immediate, light, -0.26f, -0.51f, -0.03f, 0.26f, -0.48f, 0.03f, 35, 35, 42);
                drawBox(matrices, immediate, light, -0.24f, -0.62f, -0.04f, -0.08f, -0.50f, 0.04f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.20f, -0.60f, -0.048f, -0.12f, -0.51f, -0.035f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, light, 0.08f, -0.62f, -0.04f, 0.24f, -0.50f, 0.04f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, 0.12f, -0.60f, -0.048f, 0.20f, -0.51f, -0.035f, p[3], p[4], p[5]);
            } else {
                drawBox(matrices, immediate, light, -0.25f, -0.56f, -0.07f, -0.15f, -0.49f, 0.03f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.28f, -0.64f, -0.09f, -0.19f, -0.56f, -0.01f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.26f, -0.71f, -0.11f, -0.20f, -0.64f, -0.05f, p[6], p[7], p[8]);
                drawBox(matrices, immediate, light, 0.15f, -0.56f, -0.07f, 0.25f, -0.49f, 0.03f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, 0.19f, -0.64f, -0.09f, 0.28f, -0.56f, -0.01f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, 0.20f, -0.71f, -0.11f, 0.26f, -0.64f, -0.05f, p[6], p[7], p[8]);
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
                    int r = s == 3 ? p[6] : (int)MathHelper.lerp(s/3f, p[0], p[3]);
                    int g = s == 3 ? p[7] : (int)MathHelper.lerp(s/3f, p[1], p[4]);
                    int b = s == 3 ? p[8] : (int)MathHelper.lerp(s/3f, p[2], p[5]);
                    drawBox(matrices, immediate, light, -sizes[s], -sizes[s], 0.0f, sizes[s], sizes[s], 0.16f, r, g, b);
                    matrices.translate(0.0f, -0.02f, 0.15f);
                }
            } else if (cfg.waistStyle.contains("TAIL")) {
                matrices.translate(0.0f, 0.66f, 0.14f); matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f));
                for (int s = 0; s < 4; s++) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.55f));
                    drawBox(matrices, immediate, light, -0.025f, -0.025f, 0.0f, 0.025f, 0.025f, 0.14f, p[0], p[1], p[2]);
                    matrices.translate(0.0f, -0.015f, 0.135f);
                }
                drawBox(matrices, immediate, 15728880, -0.07f, -0.035f, 0.0f, 0.07f, 0.035f, 0.10f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.04f, -0.025f, 0.10f, 0.04f, 0.025f, 0.16f, p[6], p[7], p[8]);
            } else if (cfg.waistStyle.startsWith("AURA_")) {
                matrices.translate(0.0f, 0.65f, 0.0f); matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 4.0f));
                                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, -0.45f, 0.45f, 0.02f, -0.41f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, 0.41f, 0.45f, 0.02f, 0.45f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, -0.45f, -0.41f, 0.02f, 0.45f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, 0.41f, -0.02f, -0.45f, 0.45f, 0.02f, 0.45f, p[3], p[4], p[5]);
            } else {
                matrices.translate(-0.28f, 0.68f, 0.0f); matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
                drawBox(matrices, immediate, light, -0.03f, -0.03f, -0.45f, 0.03f, 0.03f, 0.55f, p[0], p[1], p[2]);
                drawBox(matrices, immediate, light, -0.055f, -0.055f, -0.47f, 0.055f, 0.055f, -0.44f, p[3], p[4], p[5]);
                drawBox(matrices, immediate, 15728880, -0.024f, -0.024f, -0.68f, 0.024f, 0.024f, -0.47f, p[6], p[7], p[8]);
            }
            matrices.pop();
        }

        if (cfg.petStyle != null && !"NONE".equals(cfg.petStyle)) renderDetailedPet(matrices, immediate, cfg.petStyle, light, state.age);
        immediate.draw();
    }

    private void renderSculptedWing(MatrixStack matrices, VertexConsumerProvider provider, String style, int light, float age, float flap, boolean left) {
        int[] p = getPalette(style);
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        boolean spikes = "THORN".equals(style) || "PREDATOR".equals(style) || "MECHA".equals(style) || "VOID".equals(style);
        float dir = left ? -1.0f : 1.0f;
        matrices.push(); matrices.translate(dir * 0.06f, 0.14f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        for (int b = 0; b < 6; b++) {
            float t = b / 5.0f;
            int r = (int) MathHelper.lerp(t, c0[0], c1[0]), g = (int) MathHelper.lerp(t, c0[1], c1[1]), bl = (int) MathHelper.lerp(t, c0[2], c1[2]);
            float xA = b * 0.075f, xB = xA + 0.085f, yOff = -b * 0.008f;
            drawBox(matrices, provider, light, left ? -xB : xA, -0.065f + yOff, -0.028f, left ? -xA : xB, 0.025f + yOff, 0.028f, r, g, bl);
        }
        for (int i = 0; i < 9; i++) {
            matrices.push(); matrices.translate(dir * (0.06f + i * 0.052f), -0.015f, 0.018f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? (-18.0f + i * 7.5f) : (18.0f - i * 7.5f)));
            float sLen = 0.24f + i * 0.022f;
            for (int s = 0; s < 4; s++) {
                float st = s / 3.0f;
                int r = (int) MathHelper.lerp(st, c0[0], c1[0]), g = (int) MathHelper.lerp(st, c0[1], c1[1]), bl = (int) MathHelper.lerp(st, c0[2], c1[2]);
                float pA = sLen * (s / 4.0f), pB = sLen * ((s + 1) / 4.0f), h = 0.026f * (1.0f - st * 0.25f);
                drawBox(matrices, provider, light, left ? -pB : pA, -h, -0.010f, left ? -pA : pB, h, 0.010f, r, g, bl);
            }
            matrices.pop();
        }
        float[] lens = {1.02f, 0.98f, 0.93f, 0.87f, 0.80f, 0.72f, 0.64f, 0.55f, 0.46f, 0.38f, 0.30f};
        float[] angs = {-20.0f, -11.0f, -2.0f, 7.0f, 16.0f, 25.0f, 34.0f, 43.0f, 52.0f, 61.0f, 70.0f};
        for (int i = 0; i < 11; i++) {
            float anchX = 0.46f - i * 0.041f;
            matrices.push(); matrices.translate(dir * anchX, -0.03f, (i % 2 == 0 ? 0.008f : -0.008f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -angs[i] : angs[i]));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 1 : -1) * MathHelper.sin(age * 0.20f - i * 0.28f) * 8.0f));
            float len = lens[i]; int steps = 8;
            for (int s = 0; s < steps; s++) {
                float t = (s + 0.5f) / steps; int r, g, bl;
                if (t < 0.55f) { float k = t / 0.55f; r = (int) MathHelper.lerp(k, c0[0], c1[0]); g = (int) MathHelper.lerp(k, c0[1], c1[1]); bl = (int) MathHelper.lerp(k, c0[2], c1[2]); }
                else { float k = (t - 0.55f) / 0.45f; r = (int) MathHelper.lerp(k, c1[0], c2[0]); g = (int) MathHelper.lerp(k, c1[1], c2[1]); bl = (int) MathHelper.lerp(k, c1[2], c2[2]); }
                float pA = len * (s / (float) steps), pB = len * ((s + 1) / (float) steps), halfH = 0.036f * (1.0f - (s / (float) steps) * 0.48f), halfZ = 0.013f * (1.0f - (s / (float) steps) * 0.40f);
                drawBox(matrices, provider, s >= 6 ? 15728880 : light, left ? -pB : pA, -halfH, -halfZ, left ? -pA : pB, halfH, halfZ, r, g, bl);
            }
            if (spikes && i % 2 == 0) { float sp = len * 0.48f; drawBox(matrices, provider, 15728880, left ? -sp - 0.025f : sp, 0.032f, -0.006f, left ? -sp : sp + 0.025f, 0.075f, 0.006f, c2[0], c2[1], c2[2]); }
            matrices.pop();
        }
        matrices.pop();
    }

    private void renderDetailedKatana(MatrixStack matrices, VertexConsumerProvider provider, int light, float angleZ, int[] p) {
        matrices.push(); matrices.translate(0.0f, 0.32f, 0.15f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angleZ));
        drawBox(matrices, provider, light, -0.024f, -0.45f, -0.012f, 0.012f, 0.36f, 0.012f, p[0], p[1], p[2]);
        drawBox(matrices, provider, 15728880, 0.012f, -0.45f, -0.010f, 0.025f, 0.38f, 0.010f, p[3], p[4], p[5]);
        drawBox(matrices, provider, light, -0.065f, -0.48f, -0.045f, 0.065f, -0.445f, 0.045f, p[6], p[7], p[8]);
        drawBox(matrices, provider, light, -0.022f, -0.68f, -0.018f, 0.022f, -0.48f, 0.018f, 28, 28, 36);
        drawBox(matrices, provider, light, -0.026f, -0.71f, -0.022f, 0.026f, -0.68f, 0.022f, p[6], p[7], p[8]);
        matrices.pop();
    }

    private void renderDetailedPet(MatrixStack matrices, VertexConsumerProvider provider, String style, int light, float age) {
        int[] p = getPalette(style);
        matrices.push(); matrices.translate(0.55f, -0.15f + MathHelper.sin(age * 0.15f) * 0.07f, -0.08f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(age * 0.06f) * 25.0f));
        if (style.startsWith("DRAGON")) {
            drawBox(matrices, provider, light, -0.09f, -0.08f, -0.10f, 0.09f, 0.08f, 0.10f, p[0], p[1], p[2]);
            drawBox(matrices, provider, light, -0.06f, -0.02f, -0.17f, 0.06f, 0.06f, -0.10f, p[0], p[1], p[2]);
            drawBox(matrices, provider, 15728880, -0.07f, -0.05f, -0.11f, -0.03f, -0.01f, -0.10f, p[6], p[7], p[8]);
            drawBox(matrices, provider, 15728880, 0.03f, -0.05f, -0.11f, 0.07f, -0.01f, -0.10f, p[6], p[7], p[8]);
            float wf = MathHelper.sin(age * 0.55f) * 28.0f;
            matrices.push(); matrices.translate(-0.09f, -0.02f, 0.0f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            drawBox(matrices, provider, 15728880, -0.16f, -0.02f, -0.04f, 0.0f, 0.01f, 0.05f, p[3], p[4], p[5]); matrices.pop();
            matrices.push(); matrices.translate(0.09f, -0.02f, 0.0f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            drawBox(matrices, provider, 15728880, 0.0f, -0.02f, -0.04f, 0.16f, 0.01f, 0.05f, p[3], p[4], p[5]); matrices.pop();
        } else if (style.startsWith("WISP")) {
            drawBox(matrices, provider, 15728880, -0.07f, -0.07f, -0.07f, 0.07f, 0.07f, 0.07f, p[0], p[1], p[2]);
            for (int k = 0; k < 3; k++) { matrices.push(); matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 5.0f + k * 120.0f)); drawBox(matrices, provider, 15728880, 0.13f, -0.04f, -0.02f, 0.17f, 0.04f, 0.02f, p[3], p[4], p[5]); matrices.pop(); }
        } else if (style.startsWith("SLIME")) {
            drawBox(matrices, provider, light, -0.11f, -0.11f, -0.11f, 0.11f, 0.11f, 0.11f, p[0], p[1], p[2]);
            drawBox(matrices, provider, light, -0.06f, -0.05f, -0.06f, 0.06f, 0.06f, 0.06f, p[3], p[4], p[5]);
            drawBox(matrices, provider, light, -0.07f, -0.04f, -0.115f, -0.03f, 0.00f, -0.105f, p[6], p[7], p[8]);
            drawBox(matrices, provider, light, 0.03f, -0.04f, -0.115f, 0.07f, 0.00f, -0.105f, p[6], p[7], p[8]);
        } else if (style.startsWith("GHOST")) {
            drawBox(matrices, provider, 15728880, -0.09f, -0.11f, -0.09f, 0.09f, 0.09f, 0.09f, p[0], p[1], p[2]);
            drawBox(matrices, provider, 15728880, -0.14f, -0.02f, -0.03f, -0.09f, 0.03f, 0.03f, p[3], p[4], p[5]);
            drawBox(matrices, provider, 15728880, 0.09f, -0.02f, -0.03f, 0.14f, 0.03f, 0.03f, p[3], p[4], p[5]);
            drawBox(matrices, provider, light, -0.06f, -0.04f, -0.095f, -0.025f, 0.01f, -0.085f, 25, 25, 35);
            drawBox(matrices, provider, light, 0.025f, -0.04f, -0.095f, 0.06f, 0.01f, -0.085f, 25, 25, 35);
        } else {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 3.0f));
            drawBox(matrices, provider, light, -0.10f, -0.10f, -0.10f, 0.10f, 0.10f, 0.10f, p[0], p[1], p[2]);
            drawBox(matrices, provider, 15728880, -0.06f, -0.06f, -0.105f, 0.06f, 0.06f, 0.105f, p[3], p[4], p[5]);
        }
        matrices.pop();
    }

    private void renderCustomWing(MatrixStack matrices, VertexConsumerProvider provider, Identifier tex, int light, float angle, boolean left) {
        matrices.push(); matrices.translate(left ? -0.07f : 0.07f, 0.16f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? angle : -angle));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        if (left) drawQuad(matrices, provider, tex, light, -0.95f, -0.28f, 0.0f, 0.62f, 255, 255, 255, 245);
        else drawQuad(matrices, provider, tex, light, 0.0f, -0.28f, 0.95f, 0.62f, 255, 255, 255, 245);
        matrices.pop();
    }

    private void drawQuad(MatrixStack matrices, VertexConsumerProvider provider, Identifier tex, int light, float x1, float y1, float x2, float y2, int r, int g, int b, int a) {
        VertexConsumer vc = provider.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        vc.vertex(mat, x1, y1, 0).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(mat, x1, y2, 0).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(mat, x2, y2, 0).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(mat, x2, y1, 0).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(mat, x2, y1, 0).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(mat, x2, y2, 0).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(mat, x1, y2, 0).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(mat, x1, y1, 0).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
    }

    private void drawBox(MatrixStack matrices, VertexConsumerProvider provider, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
        VertexConsumer vc = provider.getBuffer(RenderLayers.entityTranslucent(WHITE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        quad(vc, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, (int)(r*0.92f), (int)(g*0.92f), (int)(b*0.92f), 255, light);
        quad(vc, m, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, (int)(r*0.92f), (int)(g*0.92f), (int)(b*0.92f), 255, light);
        quad(vc, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, (int)(r*0.78f), (int)(g*0.78f), (int)(b*0.78f), 255, light);
        quad(vc, m, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, (int)(r*0.78f), (int)(g*0.78f), (int)(b*0.78f), 255, light);
        quad(vc, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, 255, light);
        quad(vc, m, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, (int)(r*0.62f), (int)(g*0.62f), (int)(b*0.62f), 255, light);
    }

    private void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x4, y4, z4).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
    }
}

