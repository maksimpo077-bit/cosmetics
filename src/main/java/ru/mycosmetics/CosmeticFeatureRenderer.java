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

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    public static Identifier getItemIcon(String id) {
        if (ICONS.containsKey(id)) return ICONS.get(id);
        NativeImage img = new NativeImage(64, 64, true);

        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                double u = x / 64.0;
                double v = y / 64.0;
                double symU = Math.abs(u - 0.5) * 2.0;
                int col = 0x00000000;

                switch (id) {
                    case "VALKYRIE" -> {
                        double len = 0.92 - v * 0.45 + Math.sin(v * 22.0) * 0.06;
                        if (symU > 0.12 && symU < len && v > 0.16 && v < 0.84)
                            col = (v < 0.28 || symU > len - 0.14) ? 0xFFFFCA28 : 0xFFFFFFFF;
                    }
                    case "ABYSS" -> {
                        double len = 0.94 - v * 0.48 + Math.sin(v * 26.0) * 0.08;
                        if (symU > 0.10 && symU < len && v > 0.15 && v < 0.85)
                            col = (symU > len - 0.22) ? 0xFFAA00FF : (symU > len - 0.38 ? 0xFF4A148C : 0xFF181424);
                    }
                    case "TENTACLES" -> {
                        for (int t = 0; t < 3; t++) {
                            double ty = 0.26 + t * 0.22 + Math.sin(symU * 5.0 + t) * 0.08;
                            if (symU > 0.08 && symU < 0.92 && Math.abs(v - ty) < 0.06 * (1.0 - symU * 0.5))
                                col = Math.abs(v - ty) < 0.025 ? 0xFFFF5252 : 0xFFB71C1C;
                        }
                    }
                    case "WYVERN" -> {
                        double wave = 0.5 + Math.sin(v * 9.0) * 0.16;
                        if (Math.abs(u - wave) < 0.09 && v > 0.12 && v < 0.88)
                            col = Math.abs(u - wave) < 0.035 ? 0xFF80D8FF : 0xFF1565C0;
                        else if (symU > 0.18 && symU < 0.85 && v > 0.24 && v < 0.56)
                            col = 0xFF1E88E5;
                    }
                    case "ROSE" -> {
                        double len = 0.90 - Math.abs(v - 0.45) * 0.65 + Math.sin(v * 24.0) * 0.06;
                        if (symU > 0.12 && symU < len && v > 0.18 && v < 0.82)
                            col = (symU > len - 0.16 || v > 0.72) ? 0xFFE53935 : 0xFFFFFFFF;
                    }
                    case "PREDATOR" -> {
                        double len = 0.92 - v * 0.5 + Math.sin(v * 20.0) * 0.08;
                        if (symU > 0.12 && symU < len && v > 0.16 && v < 0.84)
                            col = (symU > len - 0.18 || ((x / 5 + y / 5) % 3 == 0)) ? 0xFFFFB300 : 0xFF212126;
                    }
                    case "MECHA" -> {
                        if (symU > 0.14 && symU < 0.88 && (Math.abs(v - (0.28 + symU * 0.25)) < 0.08 || Math.abs(v - (0.58 - symU * 0.1)) < 0.07))
                            col = (symU > 0.72) ? 0xFF00E5FF : 0xFF90A4AE;
                    }
                    case "THORN" -> {
                        double len = 0.88 - v * 0.45 + Math.sin(v * 24.0) * 0.07;
                        if (symU > 0.12 && symU < len && v > 0.16 && v < 0.84)
                            col = (symU > len - 0.15) ? 0xFF76FF03 : 0xFF2E7D32;
                    }
                    case "KATANAS" -> {
                        double d1 = Math.abs((u - 0.5) - (v - 0.5));
                        double d2 = Math.abs((u - 0.5) + (v - 0.5));
                        if ((d1 < 0.055 || d2 < 0.055) && v > 0.14 && v < 0.86)
                            col = v > 0.68 ? 0xFF263238 : (v > 0.62 ? 0xFFFFCA28 : 0xFFECEFF1);
                    }
                    case "SCYTHE" -> {
                        if (Math.abs((u - 0.35) - (v - 0.5) * 0.4) < 0.04 && v > 0.14 && v < 0.88) col = 0xFF5D4037;
                        if (v > 0.14 && v < 0.28 && u > 0.28 && u < 0.82) col = v > 0.23 ? 0xFFFF1744 : 0xFF37474F;
                    }
                    case "BACKPACK" -> {
                        if (u > 0.26 && u < 0.74 && v > 0.20 && v < 0.82)
                            col = (v < 0.36) ? 0xFF33691E : ((Math.abs(u - 0.38) < 0.04 || Math.abs(u - 0.62) < 0.04) ? 0xFF6D4C41 : 0xFF558B2F);
                    }
                    case "BUILTIN_CAPE" -> {
                        if (u > 0.28 && u < 0.72 && v > 0.14 && v < 0.88)
                            col = (v > 0.70) ? 0xFFAA00FF : (v > 0.45 ? 0xFF4A148C : 0xFF1A1626);
                    }
                    case "CAT_EARS_BLACK", "CAT_EARS_WHITE" -> {
                        int mainC = "CAT_EARS_WHITE".equals(id) ? 0xFFF5F5FA : 0xFF262630;
                        if (v > 0.24 && v < 0.74 && ((u > 0.18 && u < 0.42 && v > 0.74 - (u - 0.18) * 2.0) || (u > 0.58 && u < 0.82 && v > 0.74 - (0.82 - u) * 2.0))) {
                            boolean inner = (u > 0.24 && u < 0.38 && v > 0.42 && v < 0.68) || (u > 0.62 && u < 0.76 && v > 0.42 && v < 0.68);
                            col = inner ? 0xFFFF80AB : mainC;
                        }
                    }
                    case "HORNS" -> {
                        if (v > 0.20 && v < 0.76 && ((u > 0.18 && u < 0.36) || (u > 0.64 && u < 0.82)))
                            col = v < 0.38 ? 0xFFFF1744 : (v < 0.56 ? 0xFFB71C1C : 0xFF3E0A12);
                    }
                    case "HALO" -> {
                        double dist = Math.hypot((u - 0.5) * 1.1, (v - 0.5) * 2.2);
                        if (dist > 0.45 && dist < 0.75) col = 0xFFFFD54F;
                    }
                    case "CROWN" -> {
                        if (u > 0.20 && u < 0.80 && v > 0.32 && v < 0.72) {
                            if (v > 0.52 || u < 0.32 || u > 0.68 || (u > 0.44 && u < 0.56))
                                col = (Math.abs(u - 0.5) < 0.05 && v > 0.56 && v < 0.66) ? 0xFFE53935 : 0xFFFFCA28;
                        }
                    }
                    case "VISOR" -> {
                        if (u > 0.16 && u < 0.84 && v > 0.36 && v < 0.64)
                            col = (u < 0.22 || u > 0.78 || v < 0.41 || v > 0.59) ? 0xFF263238 : 0xFF00E5FF;
                    }
                    case "GOLD_CHAIN", "DIAMOND_CHAIN" -> {
                        int c = "DIAMOND_CHAIN".equals(id) ? 0xFF00E5FF : 0xFFFFCA28;
                        double dist = Math.hypot(u - 0.5, v - 0.42);
                        if (dist > 0.22 && dist < 0.32 && v < 0.65) col = c;
                        if (u > 0.42 && u < 0.58 && v >= 0.62 && v < 0.82) col = (u > 0.46 && u < 0.54 && v > 0.66 && v < 0.78) ? 0xFFFF1744 : c;
                    }
                    case "CHOKER" -> {
                        if (u > 0.18 && u < 0.82 && v > 0.42 && v < 0.58) col = 0xFF212128;
                        if (v > 0.32 && v <= 0.42 && (Math.abs(u - 0.30) < 0.04 || Math.abs(u - 0.50) < 0.04 || Math.abs(u - 0.70) < 0.04)) col = 0xFFE0E0E0;
                    }
                    case "SCARF" -> {
                        if (u > 0.22 && u < 0.78 && v > 0.28 && v < 0.46) col = 0xFFD32F2F;
                        if (u > 0.52 && u < 0.68 && v >= 0.46 && v < 0.80) col = (v > 0.72) ? 0xFFFFFFFF : 0xFFB71C1C;
                    }
                    case "BANDANA" -> {
                        if (u > 0.22 && u < 0.78 && v > 0.30 && v < 0.44) col = 0xFF263238;
                        if (v >= 0.44 && v < 0.74 && Math.abs(u - 0.5) < (0.74 - v) * 0.85) col = 0xFF1C242B;
                    }
                    case "FOX_TAIL" -> {
                        double wave = 0.5 + Math.sin(v * 6.0) * 0.14;
                        if (Math.abs(u - wave) < 0.16 && v > 0.18 && v < 0.84)
                            col = v > 0.66 ? 0xFFFFFFFF : 0xFFEF6C00;
                    }
                    case "DEMON_TAIL" -> {
                        double wave = 0.5 + Math.sin(v * 7.0) * 0.16;
                        if (Math.abs(u - wave) < 0.045 && v > 0.18 && v < 0.72) col = 0xFF261C2C;
                        if (v >= 0.68 && v < 0.86 && Math.abs(u - (wave - 0.05)) < (0.86 - v) * 0.7) col = 0xFFD50000;
                    }
                    case "BELT_KATANA" -> {
                        if (Math.abs((u - 0.5) - (v - 0.5) * 0.5) < 0.05 && v > 0.16 && v < 0.84)
                            col = v < 0.34 ? 0xFFFFCA28 : 0xFF263238;
                    }
                    case "AURA_RING" -> {
                        double dist = Math.hypot((u - 0.5) * 0.9, (v - 0.5) * 1.9);
                        if (dist > 0.52 && dist < 0.78) col = u < 0.5 ? 0xFFAA00FF : 0xFF00E5FF;
                    }
                    case "DRAGON" -> {
                        if (u > 0.32 && u < 0.68 && v > 0.30 && v < 0.74) col = 0xFF4A148C;
                        if (v > 0.20 && v <= 0.32 && ((u > 0.34 && u < 0.42) || (u > 0.58 && u < 0.66))) col = 0xFFCE93D8;
                        if (v > 0.44 && v < 0.54 && ((u > 0.36 && u < 0.44) || (u > 0.56 && u < 0.64))) col = 0xFFE040FB;
                    }
                    case "WISP" -> {
                        double dist = Math.hypot(u - 0.5, v - 0.5);
                        if (dist < 0.22) col = 0xFFE0F7FA;
                        else if (dist < 0.36) col = 0xFF00E5FF;
                    }
                    case "SLIME" -> {
                        if (u > 0.26 && u < 0.74 && v > 0.26 && v < 0.74) {
                            boolean eye = v > 0.42 && v < 0.52 && ((u > 0.34 && u < 0.42) || (u > 0.58 && u < 0.66));
                            col = eye ? 0xFF1B5E20 : (u > 0.36 && u < 0.64 && v > 0.36 && v < 0.64 ? 0xFF43A047 : 0xFF81C784);
                        }
                    }
                    case "GHOST" -> {
                        if (u > 0.28 && u < 0.72 && v > 0.22 && v < 0.78) {
                            boolean eye = v > 0.40 && v < 0.50 && ((u > 0.35 && u < 0.43) || (u > 0.57 && u < 0.65));
                            col = eye ? 0xFF212121 : 0xFFF5F7FF;
                        }
                    }
                    case "CUBE" -> {
                        if (u > 0.28 && u < 0.72 && v > 0.28 && v < 0.72)
                            col = (u > 0.38 && u < 0.62 && v > 0.38 && v < 0.62) ? 0xFF00E5FF : 0xFFFFCA28;
                    }
                    case "HEART" -> {
                        double dx = (u - 0.5) * 2.4;
                        double dy = (0.52 - v) * 2.4;
                        double eq = Math.pow(dx * dx + dy * dy - 0.35, 3) - dx * dx * Math.pow(dy, 3);
                        if (eq < 0) col = 0xFFFF1744;
                    }
                    case "FLAME" -> {
                        if (v > 0.20 && v < 0.82 && Math.abs(u - 0.5) < (0.82 - v) * 0.55)
                            col = v > 0.55 ? 0xFFFFEA00 : 0xFFFF5722;
                    }
                    case "SNOWFLAKE" -> {
                        if ((Math.abs(u - 0.5) < 0.05 || Math.abs(v - 0.5) < 0.05 || Math.abs((u - 0.5) - (v - 0.5)) < 0.04 || Math.abs((u - 0.5) + (v - 0.5)) < 0.04) && Math.hypot(u - 0.5, v - 0.5) < 0.38)
                            col = 0xFF80D8FF;
                    }
                    case "PORTAL" -> {
                        double dist = Math.hypot(u - 0.5, v - 0.5);
                        if (dist < 0.35 && dist > 0.12) col = 0xFFD500F9;
                    }
                }
                img.setColorArgb(x, y, col);
            }
        }
        Identifier texId = Identifier.of("mycosmetics", "icon_v4_" + id.toLowerCase());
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
                if (tex != null) {
                    renderCustomWing(matrices, immediate, tex, light, flap, true);
                    renderCustomWing(matrices, immediate, tex, light, flap, false);
                }
            } else if ("TENTACLES".equals(cfg.wingStyle)) {
                renderTentacles(matrices, immediate, light, state.age);
            } else if ("WYVERN".equals(cfg.wingStyle)) {
                renderWyvernDragon(matrices, immediate, light, state.age, flap);
            } else {
                renderSculptedWing(matrices, immediate, cfg.wingStyle, light, state.age, flap, true);
                renderSculptedWing(matrices, immediate, cfg.wingStyle, light, state.age, flap, false);
            }
        }

        if ("KATANAS".equals(cfg.backStyle)) {
            renderDetailedKatana(matrices, immediate, light, 36.0f, true);
            renderDetailedKatana(matrices, immediate, light, -36.0f, false);
        } else if ("SCYTHE".equals(cfg.backStyle)) {
            matrices.push();
            matrices.translate(0.0f, 0.32f, 0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-32.0f));
            drawBox(matrices, immediate, light, -0.022f, -0.58f, -0.022f, 0.022f, 0.58f, 0.022f, 55, 38, 30);
            drawBox(matrices, immediate, light, -0.028f, -0.35f, -0.028f, 0.028f, -0.30f, 0.028f, 180, 150, 50);
            drawBox(matrices, immediate, light, -0.02f, -0.60f, -0.018f, 0.32f, -0.52f, 0.018f, 35, 35, 45);
            drawBox(matrices, immediate, 15728880, 0.05f, -0.52f, -0.012f, 0.44f, -0.47f, 0.012f, 230, 30, 55);
            matrices.pop();
        } else if ("BACKPACK".equals(cfg.backStyle)) {
            matrices.push();
            matrices.translate(0.0f, 0.34f, 0.20f);
            drawBox(matrices, immediate, light, -0.19f, -0.22f, -0.06f, 0.19f, 0.22f, 0.11f, 75, 98, 68);
            drawBox(matrices, immediate, light, -0.20f, -0.24f, -0.07f, 0.20f, -0.11f, 0.12f, 52, 70, 48);
            drawBox(matrices, immediate, light, -0.14f, 0.00f, 0.11f, 0.14f, 0.18f, 0.16f, 62, 82, 56);
            drawBox(matrices, immediate, light, -0.12f, -0.24f, 0.115f, -0.08f, 0.22f, 0.135f, 95, 58, 32);
            drawBox(matrices, immediate, light, 0.08f, -0.24f, 0.115f, 0.12f, 0.22f, 0.135f, 95, 58, 32);
            matrices.pop();
        } else if ("SHIELD".equals(cfg.backStyle)) {
            Identifier shieldTex = TextureManager.getTexture("shields", cfg.selectedBackFile);
            if (shieldTex == null) shieldTex = getItemIcon("ABYSS");
            matrices.push();
            matrices.translate(0.0f, 0.38f, 0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
            drawBox(matrices, immediate, light, -0.30f, -0.36f, -0.015f, 0.30f, 0.36f, 0.005f, 60, 65, 75);
            drawQuad(matrices, immediate, shieldTex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
            matrices.pop();
        } else if ("CAPE".equals(cfg.backStyle)) {
            Identifier capeTex = TextureManager.getTexture("capes", cfg.selectedBackFile);
            if (capeTex == null) capeTex = getItemIcon("BUILTIN_CAPE");
            matrices.push();
            matrices.translate(0.0f, 0.02f, 0.14f);
            float swing = 12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(swing, 65.0f)));
            drawQuad(matrices, immediate, capeTex, light, -0.28f, 0.0f, 0.28f, 0.92f, 255, 255, 255, 255);
            matrices.pop();
        }

        if (cfg.neckStyle != null && !"NONE".equals(cfg.neckStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            if ("GOLD_CHAIN".equals(cfg.neckStyle) || "DIAMOND_CHAIN".equals(cfg.neckStyle)) {
                boolean dia = "DIAMOND_CHAIN".equals(cfg.neckStyle);
                int r1 = dia ? 60 : 235, g1 = dia ? 210 : 175, b1 = dia ? 245 : 35;
                int r2 = dia ? 160 : 255, g2 = dia ? 245 : 225, b2 = dia ? 255 : 90;
                drawBox(matrices, immediate, light, -0.16f, 0.00f, -0.14f, 0.16f, 0.035f, 0.14f, r1, g1, b1);
                drawBox(matrices, immediate, light, -0.12f, 0.035f, -0.145f, -0.08f, 0.10f, -0.13f, r2, g2, b2);
                drawBox(matrices, immediate, light, 0.08f, 0.035f, -0.145f, 0.12f, 0.10f, -0.13f, r2, g2, b2);
                drawBox(matrices, immediate, light, -0.10f, 0.10f, -0.145f, -0.06f, 0.17f, -0.13f, r1, g1, b1);
                drawBox(matrices, immediate, light, 0.06f, 0.10f, -0.145f, 0.10f, 0.17f, -0.13f, r1, g1, b1);
                drawBox(matrices, immediate, light, -0.07f, 0.17f, -0.145f, 0.07f, 0.20f, -0.13f, r2, g2, b2);
                drawBox(matrices, immediate, light, -0.055f, 0.19f, -0.155f, 0.055f, 0.30f, -0.13f, r1, g1, b1);
                drawBox(matrices, immediate, 15728880, -0.03f, 0.215f, -0.165f, 0.03f, 0.275f, -0.15f, dia ? 0 : 220, dia ? 255 : 30, dia ? 255 : 60);
            } else if ("CHOKER".equals(cfg.neckStyle)) {
                drawBox(matrices, immediate, light, -0.18f, -0.02f, -0.15f, 0.18f, 0.045f, 0.15f, 22, 22, 28);
                drawBox(matrices, immediate, light, -0.025f, -0.005f, -0.185f, 0.025f, 0.03f, -0.15f, 220, 230, 240);
                drawBox(matrices, immediate, light, -0.12f, -0.005f, -0.18f, -0.07f, 0.03f, -0.15f, 200, 210, 225);
                drawBox(matrices, immediate, light, 0.07f, -0.005f, -0.18f, 0.12f, 0.03f, -0.15f, 200, 210, 225);
            } else if ("SCARF".equals(cfg.neckStyle) || "BANDANA".equals(cfg.neckStyle)) {
                boolean ban = "BANDANA".equals(cfg.neckStyle);
                drawBox(matrices, immediate, light, -0.27f, -0.03f, -0.17f, 0.27f, 0.08f, 0.17f, ban ? 28 : 195, ban ? 30 : 32, ban ? 38 : 42);
                if (!ban) {
                    drawBox(matrices, immediate, light, 0.05f, 0.08f, -0.18f, 0.18f, 0.36f, -0.14f, 175, 26, 36);
                    drawBox(matrices, immediate, light, 0.05f, 0.36f, -0.18f, 0.18f, 0.41f, -0.14f, 230, 230, 235);
                } else {
                    drawBox(matrices, immediate, light, -0.14f, 0.075f, -0.175f, 0.14f, 0.16f, -0.145f, 24, 26, 34);
                    drawBox(matrices, immediate, light, -0.08f, 0.16f, -0.17f, 0.08f, 0.23f, -0.145f, 20, 22, 28);
                }
            }
            matrices.pop();
        }

        if (cfg.headStyle != null && !"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            if ("HALO".equals(cfg.headStyle)) {
                matrices.translate(0.0f, -0.62f + MathHelper.sin(state.age * 0.1f) * 0.03f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.age * 2.5f));
                drawBox(matrices, immediate, 15728880, -0.18f, -0.015f, -0.18f, 0.18f, 0.015f, -0.14f, 255, 240, 120);
                drawBox(matrices, immediate, 15728880, -0.18f, -0.015f, 0.14f, 0.18f, 0.015f, 0.18f, 255, 240, 120);
                drawBox(matrices, immediate, 15728880, -0.18f, -0.015f, -0.14f, -0.14f, 0.015f, 0.14f, 255, 210, 60);
                drawBox(matrices, immediate, 15728880, 0.14f, -0.015f, -0.14f, 0.18f, 0.015f, 0.14f, 255, 210, 60);
            } else if ("CROWN".equals(cfg.headStyle)) {
                drawBox(matrices, immediate, light, -0.26f, -0.55f, -0.26f, 0.26f, -0.49f, 0.26f, 245, 185, 30);
                drawBox(matrices, immediate, light, -0.26f, -0.62f, -0.26f, -0.16f, -0.55f, -0.18f, 255, 215, 60);
                drawBox(matrices, immediate, light, -0.05f, -0.64f, -0.26f, 0.05f, -0.55f, -0.18f, 255, 215, 60);
                drawBox(matrices, immediate, light, 0.16f, -0.62f, -0.26f, 0.26f, -0.55f, -0.18f, 255, 215, 60);
                drawBox(matrices, immediate, 15728880, -0.03f, -0.54f, -0.275f, 0.03f, -0.50f, -0.255f, 235, 25, 60);
            } else if ("VISOR".equals(cfg.headStyle)) {
                drawBox(matrices, immediate, light, -0.27f, -0.34f, -0.285f, 0.27f, -0.19f, -0.245f, 25, 28, 36);
                drawBox(matrices, immediate, 15728880, -0.24f, -0.31f, -0.295f, 0.24f, -0.22f, -0.275f, 0, 225, 255);
                drawBox(matrices, immediate, 15728880, -0.20f, -0.29f, -0.30f, -0.06f, -0.26f, -0.29f, 220, 255, 255);
            } else if ("CAT_EARS_BLACK".equals(cfg.headStyle) || "CAT_EARS_WHITE".equals(cfg.headStyle)) {
                int r = "CAT_EARS_WHITE".equals(cfg.headStyle) ? 245 : 28;
                int g = "CAT_EARS_WHITE".equals(cfg.headStyle) ? 245 : 28;
                int b = "CAT_EARS_WHITE".equals(cfg.headStyle) ? 250 : 36;
                drawBox(matrices, immediate, light, -0.26f, -0.51f, -0.03f, 0.26f, -0.48f, 0.03f, 35, 35, 42);
                drawBox(matrices, immediate, light, -0.24f, -0.59f, -0.04f, -0.08f, -0.50f, 0.04f, r, g, b);
                drawBox(matrices, immediate, light, -0.21f, -0.65f, -0.03f, -0.11f, -0.59f, 0.03f, r, g, b);
                drawBox(matrices, immediate, light, -0.20f, -0.61f, -0.048f, -0.12f, -0.51f, -0.035f, 255, 130, 175);
                drawBox(matrices, immediate, light, 0.08f, -0.59f, -0.04f, 0.24f, -0.50f, 0.04f, r, g, b);
                drawBox(matrices, immediate, light, 0.11f, -0.65f, -0.03f, 0.21f, -0.59f, 0.03f, r, g, b);
                drawBox(matrices, immediate, light, 0.12f, -0.61f, -0.048f, 0.20f, -0.51f, -0.035f, 255, 130, 175);
            } else if ("HORNS".equals(cfg.headStyle)) {
                drawBox(matrices, immediate, light, -0.25f, -0.56f, -0.07f, -0.15f, -0.49f, 0.03f, 45, 15, 20);
                drawBox(matrices, immediate, light, -0.28f, -0.64f, -0.09f, -0.19f, -0.56f, -0.01f, 155, 20, 35);
                drawBox(matrices, immediate, 15728880, -0.26f, -0.71f, -0.11f, -0.20f, -0.64f, -0.05f, 240, 50, 70);
                drawBox(matrices, immediate, light, 0.15f, -0.56f, -0.07f, 0.25f, -0.49f, 0.03f, 45, 15, 20);
                drawBox(matrices, immediate, light, 0.19f, -0.64f, -0.09f, 0.28f, -0.56f, -0.01f, 155, 20, 35);
                drawBox(matrices, immediate, 15728880, 0.20f, -0.71f, -0.11f, 0.26f, -0.64f, -0.05f, 240, 50, 70);
            }
            matrices.pop();
        }

        if (cfg.waistStyle != null && !"NONE".equals(cfg.waistStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            float wag = MathHelper.sin(state.age * 0.18f) * 14.0f;
            if ("FOX_TAIL".equals(cfg.waistStyle)) {
                matrices.translate(0.0f, 0.65f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32.0f));
                int[][] cols = {{215, 95, 20}, {235, 115, 30}, {245, 150, 55}, {252, 248, 242}};
                float[] sizes = {0.08f, 0.11f, 0.12f, 0.09f};
                for (int s = 0; s < 4; s++) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.45f));
                    float sz = sizes[s];
                    drawBox(matrices, immediate, light, -sz, -sz, 0.0f, sz, sz, 0.16f, cols[s][0], cols[s][1], cols[s][2]);
                    matrices.translate(0.0f, -0.02f, 0.15f);
                }
            } else if ("DEMON_TAIL".equals(cfg.waistStyle)) {
                matrices.translate(0.0f, 0.66f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f));
                for (int s = 0; s < 4; s++) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.55f));
                    drawBox(matrices, immediate, light, -0.025f, -0.025f, 0.0f, 0.025f, 0.025f, 0.14f, 35, 22, 32);
                    matrices.translate(0.0f, -0.015f, 0.135f);
                }
                drawBox(matrices, immediate, 15728880, -0.07f, -0.035f, 0.0f, 0.07f, 0.035f, 0.10f, 220, 25, 50);
                drawBox(matrices, immediate, 15728880, -0.04f, -0.025f, 0.10f, 0.04f, 0.025f, 0.16f, 255, 60, 85);
            } else if ("BELT_KATANA".equals(cfg.waistStyle)) {
                matrices.translate(-0.28f, 0.68f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
                drawBox(matrices, immediate, light, -0.03f, -0.03f, -0.45f, 0.03f, 0.03f, 0.55f, 25, 25, 32);
                drawBox(matrices, immediate, light, -0.055f, -0.055f, -0.47f, 0.055f, 0.055f, -0.44f, 240, 190, 40);
                drawBox(matrices, immediate, light, -0.024f, -0.024f, -0.68f, 0.024f, 0.024f, -0.47f, 230, 230, 240);
            } else if ("AURA_RING".equals(cfg.waistStyle)) {
                matrices.translate(0.0f, 0.65f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 4.0f));
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, -0.45f, 0.45f, 0.02f, -0.41f, 180, 60, 255);
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, 0.41f, 0.45f, 0.02f, 0.45f, 180, 60, 255);
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, -0.45f, -0.41f, 0.02f, 0.45f, 0, 225, 255);
                drawBox(matrices, immediate, 15728880, 0.41f, -0.02f, -0.45f, 0.45f, 0.02f, 0.45f, 0, 225, 255);
            }
            matrices.pop();
        }

        if (cfg.petStyle != null && !"NONE".equals(cfg.petStyle)) {
            renderDetailedPet(matrices, immediate, cfg.petStyle, light, state.age);
        }

        immediate.draw();
    }

    private void renderSculptedWing(MatrixStack matrices, VertexConsumerProvider provider, String style, int light, float age, float flap, boolean left) {
        int[] shoulderCol, primaryCol, secondaryCol, tipCol;
        boolean glowTips = true;
        boolean hasSpikes = "THORN".equals(style) || "PREDATOR".equals(style) || "MECHA".equals(style);

        switch (style) {
            case "ABYSS" -> { shoulderCol = new int[]{20, 15, 32}; primaryCol = new int[]{42, 18, 78}; secondaryCol = new int[]{95, 22, 165}; tipCol = new int[]{190, 45, 255}; }
            case "ROSE" -> { shoulderCol = new int[]{245, 245, 250}; primaryCol = new int[]{255, 240, 244}; secondaryCol = new int[]{230, 35, 65}; tipCol = new int[]{255, 20, 55}; }
            case "PREDATOR" -> { shoulderCol = new int[]{25, 25, 30}; primaryCol = new int[]{45, 42, 38}; secondaryCol = new int[]{185, 135, 25}; tipCol = new int[]{255, 210, 55}; }
            case "MECHA" -> { shoulderCol = new int[]{70, 85, 95}; primaryCol = new int[]{140, 155, 168}; secondaryCol = new int[]{40, 50, 60}; tipCol = new int[]{0, 230, 255}; }
            case "THORN" -> { shoulderCol = new int[]{25, 85, 32}; primaryCol = new int[]{48, 145, 58}; secondaryCol = new int[]{85, 200, 65}; tipCol = new int[]{185, 255, 95}; }
            default -> { shoulderCol = new int[]{245, 195, 45}; primaryCol = new int[]{255, 255, 255}; secondaryCol = new int[]{225, 238, 255}; tipCol = new int[]{255, 215, 75}; }
        }

        float dir = left ? -1.0f : 1.0f;
        matrices.push();
        matrices.translate(dir * 0.06f, 0.14f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));

        drawBox(matrices, provider, light, left ? -0.22f : 0.0f, -0.07f, -0.035f, left ? 0.0f : 0.22f, 0.03f, 0.035f, shoulderCol[0], shoulderCol[1], shoulderCol[2]);
        drawBox(matrices, provider, light, left ? -0.48f : 0.20f, -0.10f, -0.028f, left ? -0.20f : 0.48f, -0.01f, 0.028f, shoulderCol[0], shoulderCol[1], shoulderCol[2]);

        for (int i = 0; i < 6; i++) {
            matrices.push();
            matrices.translate(dir * (0.08f + i * 0.075f), -0.02f, 0.022f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? (-15.0f + i * 9.0f) : (15.0f - i * 9.0f)));
            float sLen = 0.26f + i * 0.03f;
            drawBox(matrices, provider, light, left ? -sLen : 0.0f, -0.032f, -0.012f, left ? 0.0f : sLen, 0.032f, 0.012f, primaryCol[0], primaryCol[1], primaryCol[2]);
            matrices.pop();
        }

        float[] mainLengths = {0.98f, 0.92f, 0.85f, 0.76f, 0.66f, 0.55f, 0.44f, 0.34f};
        float[] mainAngles = {-18.0f, -6.0f, 6.0f, 18.0f, 30.0f, 42.0f, 54.0f, 66.0f};
        float[] anchorX = {0.46f, 0.41f, 0.35f, 0.29f, 0.23f, 0.17f, 0.11f, 0.05f};

        for (int i = 0; i < 8; i++) {
            matrices.push();
            matrices.translate(dir * anchorX[i], -0.03f, (i % 2 == 0 ? 0.010f : -0.010f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -mainAngles[i] : mainAngles[i]));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 1 : -1) * MathHelper.sin(age * 0.20f - i * 0.35f) * 9.0f));

            float len = mainLengths[i];
            float p1 = len * 0.45f;
            float p2 = len * 0.78f;

            drawBox(matrices, provider, light, left ? -p1 : 0.0f, -0.042f, -0.016f, left ? 0.0f : p1, 0.042f, 0.016f, primaryCol[0], primaryCol[1], primaryCol[2]);
            drawBox(matrices, provider, light, left ? -p2 : p1, -0.036f, -0.013f, left ? -p1 : p2, 0.036f, 0.013f, secondaryCol[0], secondaryCol[1], secondaryCol[2]);
            drawBox(matrices, provider, glowTips ? 15728880 : light, left ? -len : p2, -0.026f, -0.010f, left ? -p2 : len, 0.026f, 0.010f, tipCol[0], tipCol[1], tipCol[2]);

            if (hasSpikes && i % 2 == 0) {
                drawBox(matrices, provider, 15728880, left ? -p1 - 0.03f : p1, 0.04f, -0.008f, left ? -p1 : p1 + 0.03f, 0.09f, 0.008f, tipCol[0], tipCol[1], tipCol[2]);
            }
            matrices.pop();
        }
        matrices.pop();
    }

    private void renderTentacles(MatrixStack matrices, VertexConsumerProvider provider, int light, float age) {
        float[] baseAnglesZ = {42.0f, -42.0f, 68.0f, -68.0f, 22.0f, -22.0f};
        float[] baseAnglesY = {25.0f, -25.0f, 15.0f, -15.0f, 38.0f, -38.0f};

        for (int t = 0; t < 6; t++) {
            matrices.push();
            matrices.translate((t % 2 == 0 ? -0.08f : 0.08f), 0.45f, 0.15f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(baseAnglesZ[t]));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(baseAnglesY[t]));

            for (int seg = 0; seg < 6; seg++) {
                float waveX = MathHelper.sin(age * 0.18f + t * 1.1f + seg * 0.65f) * 14.0f;
                float waveY = MathHelper.cos(age * 0.15f + t * 0.9f + seg * 0.55f) * 12.0f;
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(waveX - 10.0f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(waveY));

                float thick = 0.055f * (1.0f - seg * 0.13f);
                float segLen = 0.17f;
                int r = (int) MathHelper.lerp(seg / 5.0f, 75, 245);
                int g = (int) MathHelper.lerp(seg / 5.0f, 8, 35);
                int b = (int) MathHelper.lerp(seg / 5.0f, 18, 60);

                drawBox(matrices, provider, seg >= 4 ? 15728880 : light, -thick, -thick, 0.0f, thick, thick, segLen, r, g, b);
                matrices.translate(0.0f, 0.0f, segLen * 0.92f);
            }
            matrices.pop();
        }
    }

    private void renderWyvernDragon(MatrixStack matrices, VertexConsumerProvider provider, int light, float age, float flap) {
        renderSculptedWing(matrices, provider, "MECHA", light, age, flap, true);
        renderSculptedWing(matrices, provider, "MECHA", light, age, flap, false);

        matrices.push();
        matrices.translate(-0.22f, 0.55f, 0.18f);
        for (int s = 0; s < 8; s++) {
            float sway = MathHelper.sin(age * 0.15f + s * 0.6f) * 8.0f;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18.0f + sway * 0.4f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sway));
            float sz = 0.065f - Math.abs(s - 4) * 0.006f;
            drawBox(matrices, provider, light, -sz, -sz, -sz, sz, sz, 0.13f, 20, 110, 210);
            drawBox(matrices, provider, 15728880, -0.015f, -sz - 0.035f, 0.02f, 0.015f, -sz, 0.09f, 130, 230, 255);
            matrices.translate(0.04f, -0.07f, 0.02f);
        }
        drawBox(matrices, provider, light, -0.08f, -0.08f, -0.14f, 0.08f, 0.07f, 0.06f, 25, 130, 235);
        drawBox(matrices, provider, 15728880, -0.07f, -0.04f, -0.15f, -0.03f, 0.00f, -0.13f, 180, 250, 255);
        drawBox(matrices, provider, 15728880, 0.03f, -0.04f, -0.15f, 0.07f, 0.00f, -0.13f, 180, 250, 255);
        drawBox(matrices, provider, 15728880, -0.07f, -0.15f, -0.02f, -0.03f, -0.08f, 0.08f, 160, 240, 255);
        drawBox(matrices, provider, 15728880, 0.03f, -0.15f, -0.02f, 0.07f, -0.08f, 0.08f, 160, 240, 255);
        matrices.pop();
    }

    private void renderDetailedKatana(MatrixStack matrices, VertexConsumerProvider provider, int light, float angleZ, boolean redAccent) {
        matrices.push();
        matrices.translate(0.0f, 0.32f, 0.15f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angleZ));
        drawBox(matrices, provider, light, -0.024f, -0.45f, -0.012f, 0.012f, 0.36f, 0.012f, 165, 175, 190);
        drawBox(matrices, provider, 15728880, 0.012f, -0.45f, -0.010f, 0.025f, 0.38f, 0.010f, redAccent ? 245 : 80, redAccent ? 55 : 225, redAccent ? 75 : 255);
        drawBox(matrices, provider, light, -0.065f, -0.48f, -0.045f, 0.065f, -0.445f, 0.045f, 240, 190, 45);
        drawBox(matrices, provider, light, -0.022f, -0.68f, -0.018f, 0.022f, -0.48f, 0.018f, 28, 28, 36);
        drawBox(matrices, provider, light, -0.025f, -0.62f, -0.020f, 0.025f, -0.58f, 0.020f, redAccent ? 200 : 40, redAccent ? 35 : 160, redAccent ? 50 : 210);
        drawBox(matrices, provider, light, -0.026f, -0.71f, -0.022f, 0.026f, -0.68f, 0.022f, 240, 190, 45);
        matrices.pop();
    }

    private void renderDetailedPet(MatrixStack matrices, VertexConsumerProvider provider, String style, int light, float age) {
        matrices.push();
        float bob = MathHelper.sin(age * 0.15f) * 0.07f;
        matrices.translate(0.55f, -0.15f + bob, -0.08f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(age * 0.06f) * 25.0f));

        if ("DRAGON".equals(style)) {
            drawBox(matrices, provider, light, -0.09f, -0.08f, -0.10f, 0.09f, 0.08f, 0.10f, 45, 32, 65);
            drawBox(matrices, provider, light, -0.06f, -0.02f, -0.17f, 0.06f, 0.06f, -0.10f, 58, 42, 82);
            drawBox(matrices, provider, 15728880, -0.07f, -0.05f, -0.11f, -0.03f, -0.01f, -0.10f, 220, 60, 255);
            drawBox(matrices, provider, 15728880, 0.03f, -0.05f, -0.11f, 0.07f, -0.01f, -0.10f, 220, 60, 255);
            drawBox(matrices, provider, light, -0.07f, -0.14f, -0.02f, -0.03f, -0.08f, 0.03f, 200, 170, 230);
            drawBox(matrices, provider, light, 0.03f, -0.14f, -0.02f, 0.07f, -0.08f, 0.03f, 200, 170, 230);
            drawBox(matrices, provider, light, -0.025f, 0.02f, 0.10f, 0.025f, 0.06f, 0.22f, 45, 32, 65);
            float wFlap = MathHelper.sin(age * 0.55f) * 28.0f;
            matrices.push();
            matrices.translate(-0.09f, -0.02f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wFlap));
            drawBox(matrices, provider, 15728880, -0.16f,
