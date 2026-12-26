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
    private static final Map<String, Identifier> BUILTIN = new HashMap<>();

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    public static Identifier getBuiltinWing(String style) {
        if (BUILTIN.containsKey(style)) return BUILTIN.get(style);
        NativeImage img = new NativeImage(64, 64, true);
        int c1, c2;
        switch (style) {
            case "DEMON" -> { c1 = 0xFF151520; c2 = 0xFFCC1122; }
            case "CYBER" -> { c1 = 0xFF00E5FF; c2 = 0xFFAA00FF; }
            case "ICE" -> { c1 = 0xFFB3E5FC; c2 = 0xFF0288D1; }
            case "FIRE" -> { c1 = 0xFFFFD54F; c2 = 0xFFE64A19; }
            case "BUTTERFLY" -> { c1 = 0xFFFF80AB; c2 = 0xFF7C4DFF; }
            case "DRAGON_WING" -> { c1 = 0xFF2A1B3D; c2 = 0xFF8E24AA; }
            case "CELESTIAL" -> { c1 = 0xFFFFF8E1; c2 = 0xFFFFB300; }
            default -> { c1 = 0xFFFFFFFF; c2 = 0xFFDCE7FF; }
        }
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                double dx = x / 64.0;
                double dy = y / 64.0;
                double wave = Math.sin(dy * 18.0) * 0.08;
                if (dx < (1.0 - dy * 0.65 + wave) && dy > (dx * 0.35 - 0.1)) {
                    boolean edge = dx > (0.82 - dy * 0.65);
                    img.setColorArgb(x, y, edge ? c2 : c1);
                } else {
                    img.setColorArgb(x, y, 0x00000000);
                }
            }
        }
        Identifier id = Identifier.of("mycosmetics", "builtin_wing_" + style.toLowerCase());
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, img));
        BUILTIN.put(style, id);
        return id;
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.invisible) return;
        if (state.playerName != null && !state.playerName.getString().equals(client.player.getName().getString())) return;

        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

        // 1. КРЫЛЬЯ
        if (cfg.wingStyle != null && !"NONE".equals(cfg.wingStyle)) {
            Identifier tex = "CUSTOM".equals(cfg.wingStyle)
                    ? TextureManager.getTexture("wings", cfg.selectedWingFile)
                    : getBuiltinWing(cfg.wingStyle);
            if (tex == null) tex = getBuiltinWing("ANGEL");

            float flap = MathHelper.sin(state.age * 0.22f) * 0.32f + 0.42f;
            if (state.isGliding) flap = MathHelper.sin(state.age * 0.65f) * 0.55f + 0.65f;

            renderWing(matrices, immediate, tex, light, flap, true);
            renderWing(matrices, immediate, tex, light, flap, false);
        }

        // 2. СПИНА
        if ("KATANAS".equals(cfg.backStyle)) {
            renderKatana(matrices, immediate, light, 38.0f);
            renderKatana(matrices, immediate, light, -38.0f);
        } else if ("SCYTHE".equals(cfg.backStyle)) {
            matrices.push();
            matrices.translate(0.0f, 0.30f, 0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-32.0f));
            drawBox(matrices, immediate, light, -0.02f, -0.55f, -0.02f, 0.02f, 0.55f, 0.02f, 45, 35, 30, 255);
            drawBox(matrices, immediate, 15728880, -0.02f, -0.58f, -0.015f, 0.42f, -0.46f, 0.015f, 200, 40, 60, 255);
            matrices.pop();
        } else if ("BACKPACK".equals(cfg.backStyle)) {
            matrices.push();
            matrices.translate(0.0f, 0.32f, 0.22f);
            drawBox(matrices, immediate, light, -0.18f, -0.22f, -0.08f, 0.18f, 0.22f, 0.10f, 70, 95, 65, 255);
            drawBox(matrices, immediate, light, -0.14f, 0.02f, 0.10f, 0.14f, 0.18f, 0.14f, 55, 75, 50, 255);
            matrices.pop();
        } else if ("SHIELD".equals(cfg.backStyle)) {
            Identifier shieldTex = TextureManager.getTexture("shields", cfg.selectedBackFile);
            if (shieldTex == null) shieldTex = getBuiltinWing("DEMON");
            matrices.push();
            matrices.translate(0.0f, 0.38f, 0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
            drawQuad(matrices, immediate, shieldTex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
            matrices.pop();
        } else if ("CAPE".equals(cfg.backStyle)) {
            Identifier capeTex = TextureManager.getTexture("capes", cfg.selectedBackFile);
            if (capeTex == null) capeTex = getBuiltinWing("CYBER");
            matrices.push();
            matrices.translate(0.0f, 0.02f, 0.14f);
            float swing = 12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(swing, 65.0f)));
            drawQuad(matrices, immediate, capeTex, light, -0.28f, 0.0f, 0.28f, 0.92f, 255, 255, 255, 255);
            matrices.pop();
        }

        // 3. ШЕЯ
        if (cfg.neckStyle != null && !"NONE".equals(cfg.neckStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            if ("GOLD_CHAIN".equals(cfg.neckStyle) || "DIAMOND_CHAIN".equals(cfg.neckStyle)) {
                boolean dia = "DIAMOND_CHAIN".equals(cfg.neckStyle);
                int r = dia ? 80 : 245, g = dia ? 235 : 195, b = dia ? 255 : 45;
                drawBox(matrices, immediate, light, -0.16f, 0.00f, -0.14f, 0.16f, 0.04f, 0.14f, r, g, b, 255);
                drawBox(matrices, immediate, light, -0.11f, 0.04f, -0.145f, -0.07f, 0.16f, -0.13f, r, g, b, 255);
                drawBox(matrices, immediate, light, 0.07f, 0.04f, -0.145f, 0.11f, 0.16f, -0.13f, r, g, b, 255);
                drawBox(matrices, immediate, light, -0.09f, 0.16f, -0.145f, 0.09f, 0.20f, -0.13f, r, g, b, 255);
                drawBox(matrices, immediate, 15728880, -0.045f, 0.19f, -0.155f, 0.045f, 0.28f, -0.13f, dia ? 160 : 255, dia ? 250 : 225, dia ? 255 : 80, 255);
            } else if ("CHOKER".equals(cfg.neckStyle)) {
                drawBox(matrices, immediate, light, -0.18f, -0.02f, -0.15f, 0.18f, 0.045f, 0.15f, 22, 22, 28, 255);
                drawBox(matrices, immediate, light, -0.03f, -0.01f, -0.175f, 0.03f, 0.035f, -0.15f, 210, 220, 230, 255);
                drawBox(matrices, immediate, light, -0.12f, -0.01f, -0.17f, -0.07f, 0.035f, -0.15f, 210, 220, 230, 255);
                drawBox(matrices, immediate, light, 0.07f, -0.01f, -0.17f, 0.12f, 0.035f, -0.15f, 210, 220, 230, 255);
            } else if ("SCARF".equals(cfg.neckStyle) || "BANDANA".equals(cfg.neckStyle)) {
                boolean ban = "BANDANA".equals(cfg.neckStyle);
                int r = ban ? 35 : 200, g = ban ? 35 : 35, b = ban ? 45 : 45;
                drawBox(matrices, immediate, light, -0.27f, -0.03f, -0.17f, 0.27f, 0.08f, 0.17f, r, g, b, 255);
                if (!ban) drawBox(matrices, immediate, light, 0.06f, 0.08f, -0.18f, 0.18f, 0.38f, -0.14f, 180, 28, 38, 255);
                else drawBox(matrices, immediate, light, -0.12f, 0.08f, -0.17f, 0.12f, 0.22f, -0.14f, 25, 25, 32, 255);
            }
            matrices.pop();
        }

        // 4. ГОЛОВА
        if (cfg.headStyle != null && !"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            if ("HALO".equals(cfg.headStyle)) {
                matrices.translate(0.0f, -0.62f + MathHelper.sin(state.age * 0.1f) * 0.03f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.age * 2.0f));
                drawBox(matrices, immediate, 15728880, -0.20f, -0.02f, -0.20f, 0.20f, 0.02f, 0.20f, 255, 220, 60, 220);
            } else if ("CROWN".equals(cfg.headStyle)) {
                drawBox(matrices, immediate, 15728880, -0.26f, -0.58f, -0.26f, 0.26f, -0.49f, 0.26f, 250, 195, 35, 255);
                drawBox(matrices, immediate, 15728880, -0.04f, -0.56f, -0.27f, 0.04f, -0.51f, -0.25f, 220, 30, 60, 255);
            } else if ("VISOR".equals(cfg.headStyle)) {
                drawBox(matrices, immediate, 15728880, -0.26f, -0.32f, -0.28f, 0.26f, -0.20f, -0.24f, 0, 230, 255, 210);
            } else if ("CAT_EARS_BLACK".equals(cfg.headStyle) || "CAT_EARS_WHITE".equals(cfg.headStyle)) {
                int r = "CAT_EARS_WHITE".equals(cfg.headStyle) ? 245 : 30;
                int g = "CAT_EARS_WHITE".equals(cfg.headStyle) ? 245 : 30;
                int b = "CAT_EARS_WHITE".equals(cfg.headStyle) ? 250 : 38;
                drawBox(matrices, immediate, light, -0.24f, -0.64f, -0.04f, -0.08f, -0.48f, 0.04f, r, g, b, 255);
                drawBox(matrices, immediate, light, 0.08f, -0.64f, -0.04f, 0.24f, -0.48f, 0.04f, r, g, b, 255);
                drawBox(matrices, immediate, light, -0.21f, -0.60f, -0.045f, -0.11f, -0.50f, -0.03f, 255, 130, 170, 255);
                drawBox(matrices, immediate, light, 0.11f, -0.60f, -0.045f, 0.21f, -0.50f, -0.03f, 255, 130, 170, 255);
            } else if ("HORNS".equals(cfg.headStyle)) {
                drawBox(matrices, immediate, light, -0.26f, -0.66f, -0.06f, -0.14f, -0.48f, 0.02f, 160, 20, 30, 255);
                drawBox(matrices, immediate, light, 0.14f, -0.66f, -0.06f, 0.26f, -0.48f, 0.02f, 160, 20, 30, 255);
            }
            matrices.pop();
        }

        // 5. ХВОСТЫ И ПОЯС
        if (cfg.waistStyle != null && !"NONE".equals(cfg.waistStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            float wag = MathHelper.sin(state.age * 0.2f) * 18.0f;
            if ("FOX_TAIL".equals(cfg.waistStyle)) {
                matrices.translate(0.0f, 0.65f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(35.0f));
                drawBox(matrices, immediate, light, -0.10f, -0.08f, 0.0f, 0.10f, 0.10f, 0.45f, 235, 115, 30, 255);
                drawBox(matrices, immediate, light, -0.09f, -0.07f, 0.45f, 0.09f, 0.09f, 0.62f, 250, 245, 240, 255);
            } else if ("DEMON_TAIL".equals(cfg.waistStyle)) {
                matrices.translate(0.0f, 0.66f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 1.3f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
                drawBox(matrices, immediate, light, -0.03f, -0.03f, 0.0f, 0.03f, 0.03f, 0.55f, 30, 25, 35, 255);
                drawBox(matrices, immediate, 15728880, -0.07f, -0.04f, 0.52f, 0.07f, 0.04f, 0.66f, 210, 25, 45, 255);
            } else if ("BELT_KATANA".equals(cfg.waistStyle)) {
                matrices.translate(-0.28f, 0.68f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
                drawBox(matrices, immediate, light, -0.03f, -0.03f, -0.45f, 0.03f, 0.03f, 0.55f, 25, 25, 30, 255);
                drawBox(matrices, immediate, light, -0.05f, -0.05f, -0.47f, 0.05f, 0.05f, -0.44f, 240, 190, 40, 255);
            } else if ("AURA_RING".equals(cfg.waistStyle)) {
                matrices.translate(0.0f, 0.65f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 4.0f));
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, -0.45f, 0.45f, 0.02f, -0.41f, 170, 60, 255, 220);
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, 0.41f, 0.45f, 0.02f, 0.45f, 170, 60, 255, 220);
                drawBox(matrices, immediate, 15728880, -0.45f, -0.02f, -0.45f, -0.41f, 0.02f, 0.45f, 0, 220, 255, 220);
                drawBox(matrices, immediate, 15728880, 0.41f, -0.02f, -0.45f, 0.45f, 0.02f, 0.45f, 0, 220, 255, 220);
            }
            matrices.pop();
        }

        // 6. ПИТОМЕЦ
        if (cfg.petStyle != null && !"NONE".equals(cfg.petStyle)) {
            matrices.push();
            float bob = MathHelper.sin(state.age * 0.15f) * 0.08f;
            matrices.translate(0.55f, -0.15f + bob, -0.1f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 2.5f));
            if ("DRAGON".equals(cfg.petStyle)) {
                drawBox(matrices, immediate, light, -0.10f, -0.10f, -0.12f, 0.10f, 0.10f, 0.12f, 40, 35, 55, 255);
                drawBox(matrices, immediate, 15728880, -0.08f, -0.02f, -0.13f, -0.03f, 0.03f, -0.12f, 200, 50, 255, 255);
                drawBox(matrices, immediate, 15728880, 0.03f, -0.02f, -0.13f, 0.08f, 0.03f, -0.12f, 200, 50, 255, 255);
            } else if ("WISP".equals(cfg.petStyle)) {
                drawBox(matrices, immediate, 15728880, -0.09f, -0.09f, -0.09f, 0.09f, 0.09f, 0.09f, 80, 230, 255, 210);
            } else if ("SLIME".equals(cfg.petStyle)) {
                drawBox(matrices, immediate, light, -0.11f, -0.11f, -0.11f, 0.11f, 0.11f, 0.11f, 90, 220, 90, 200);
                drawBox(matrices, immediate, light, -0.06f, -0.06f, -0.06f, 0.06f, 0.06f, 0.06f, 40, 150, 40, 255);
            } else if ("GHOST".equals(cfg.petStyle)) {
                drawBox(matrices, immediate, 15728880, -0.10f, -0.12f, -0.10f, 0.10f, 0.10f, 0.10f, 240, 245, 255, 215);
                drawBox(matrices, immediate, light, -0.06f, -0.04f, -0.11f, -0.02f, 0.01f, -0.10f, 20, 20, 30, 255);
                drawBox(matrices, immediate, light, 0.02f, -0.04f, -0.11f, 0.06f, 0.01f, -0.10f, 20, 20, 30, 255);
            } else {
                drawBox(matrices, immediate, light, -0.10f, -0.10f, -0.10f, 0.10f, 0.10f, 0.10f, 255, 190, 60, 255);
            }
            matrices.pop();
        }

        immediate.draw();
    }

    private void renderKatana(MatrixStack matrices, VertexConsumerProvider provider, int light, float angleZ) {
        matrices.push();
        matrices.translate(0.0f, 0.32f, 0.15f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angleZ));
        drawBox(matrices, provider, light, -0.025f, -0.45f, -0.015f, 0.025f, 0.35f, 0.015f, 210, 220, 235, 255);
        drawBox(matrices, provider, light, -0.06f, -0.47f, -0.04f, 0.06f, -0.44f, 0.04f, 230, 180, 40, 255);
        drawBox(matrices, provider, light, -0.022f, -0.68f, -0.018f, 0.022f, -0.47f, 0.018f, 30, 30, 35, 255);
        matrices.pop();
    }

    private void renderWing(MatrixStack matrices, VertexConsumerProvider provider, Identifier tex, int light, float angle, boolean left) {
        matrices.push();
        matrices.translate(left ? -0.07f : 0.07f, 0.16f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? angle : -angle));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        if (left) drawQuad(matrices, provider, tex, light, -0.95f, -0.28f, 0.0f, 0.62f, 255, 255, 255, 245);
        else drawQuad(matrices, provider, tex, light, 0.0f, -0.28f, 0.95f, 0.62f, 255, 255, 255, 245);
        matrices.pop();
    }

    private void drawQuad(MatrixStack matrices, VertexConsumerProvider provider, Identifier tex, int light,
                          float x1, float y1, float x2, float y2, int r, int g, int b, int a) {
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

    private void drawBox(MatrixStack matrices, VertexConsumerProvider provider, int light,
                         float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
        VertexConsumer vc = provider.getBuffer(RenderLayers.entityTranslucent(WHITE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        quad(vc, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a, light);
        quad(vc, m, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a, light);
        quad(vc, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a, light);
        quad(vc, m, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, r, g, b, a, light);
        quad(vc, m, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, r, g, b, a, light);
        quad(vc, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a, light);
    }

    private void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2,
                      float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x4, y4, z4).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
    }
}
