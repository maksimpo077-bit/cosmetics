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

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static Identifier whiteTex = null;

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) { super(ctx); }
    public static int[] getPalette(String id) { return CosmeticPalettes.get(id); }

    private static Identifier getWhite() {
        if (whiteTex == null) {
            NativeImage img = new NativeImage(2, 2, true);
            for (int x = 0; x < 2; x++) for (int y = 0; y < 2; y++) img.setColorArgb(x, y, 0xFFFFFFFF);
            whiteTex = Identifier.of("mycosmetics", "solid_white_1x1");
            MinecraftClient.getInstance().getTextureManager().registerTexture(whiteTex, new NativeImageBackedTexture(whiteTex::toString, img));
        }
        return whiteTex;
    }

    public static void renderPreview3D(MatrixStack matrices, VertexConsumerProvider.Immediate imm, int tab, String id, float age) {
        int light = 15728880;
        if (tab == 0) {
            float flap = MathHelper.sin(age * 0.14f) * 0.25f + 0.35f;
            renderWingStatic(matrices, imm, id, light, age, flap, true);
            renderWingStatic(matrices, imm, id, light, age, flap, false);
        } else if (tab == 1) {
            renderBackStatic(matrices, imm, id, light);
        } else if (tab == 2) {
            int[] p = getPalette(id);
            boxStatic(matrices, imm, light, -0.26f,-0.42f,-0.02f, 0.26f,0.42f,0.02f, p[0],p[1],p[2]);
            boxStatic(matrices, imm, light, -0.22f,-0.36f,-0.026f, 0.22f,0.36f,0.026f, p[3],p[4],p[5]);
            boxStatic(matrices, imm, light, -0.06f,-0.25f,-0.032f, 0.06f,0.25f,0.032f, p[6],p[7],p[8]);
        } else if (tab == 3) {
            renderHeadStatic(matrices, imm, id, light, age);
        } else if (tab == 4) {
            renderNeckStatic(matrices, imm, id, light);
        } else if (tab == 5) {
            renderWaistStatic(matrices, imm, id, light, age);
        } else if (tab == 6) {
            renderPetBody(matrices, imm, id, light, age);
        } else {
            int[] p = getPalette(id);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25f));
            boxStatic(matrices, imm, light, -0.14f,-0.14f,-0.14f, 0.14f,0.14f,0.14f, p[0],p[1],p[2]);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45f));
            boxStatic(matrices, imm, light, -0.17f,-0.06f,-0.17f, 0.17f,0.06f,0.17f, p[3],p[4],p[5]);
            boxStatic(matrices, imm, light, -0.06f,-0.24f,-0.06f, 0.06f,0.24f,0.06f, p[6],p[7],p[8]);
        }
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
            } else { renderWingStatic(matrices, imm, cfg.wingStyle, light, state.age, flap, true); renderWingStatic(matrices, imm, cfg.wingStyle, light, state.age, flap, false); }
        }

        if (cfg.backStyle != null && !"NONE".equals(cfg.backStyle)) {
            if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex == null) tex = CosmeticsScreen.getMenuIcon("ABYSS", 0);
                matrices.push(); matrices.translate(0.0f, 0.38f, 0.16f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
                boxStatic(matrices, imm, light, -0.30f,-0.36f,-0.015f, 0.30f,0.36f,0.005f, 60,65,75);
                drawQuad(matrices, imm, tex, light, -0.28f,-0.34f, 0.28f,0.34f, 255,255,255,255);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("CAPE")) {
                Identifier tex = "CAPE_CUSTOM".equals(cfg.backStyle) ? TextureManager.getTexture("capes", cfg.selectedBackFile) : CosmeticsScreen.getMenuIcon(cfg.backStyle, 2);
                if (tex == null) tex = CosmeticsScreen.getMenuIcon("CAPE_ABYSS", 2);
                matrices.push(); matrices.translate(0.0f, 0.02f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f, 65.0f)));
                drawQuad(matrices, imm, tex, light, -0.28f,0.0f, 0.28f,0.92f, 255,255,255,255);
                matrices.pop();
            } else {
                matrices.push(); matrices.translate(0.0f, 0.32f, 0.16f);
                renderBackStatic(matrices, imm, cfg.backStyle, light);
                matrices.pop();
            }
        }

        if (cfg.neckStyle != null && !"NONE".equals(cfg.neckStyle)) {
            matrices.push(); this.getContextModel().body.applyTransform(matrices);
            renderNeckStatic(matrices, imm, cfg.neckStyle, light);
            matrices.pop();
        }

        if (cfg.headStyle != null && !"NONE".equals(cfg.headStyle)) {
            matrices.push(); this.getContextModel().head.applyTransform(matrices);
            renderHeadStatic(matrices, imm, cfg.headStyle, light, state.age);
            matrices.pop();
        }

        if (cfg.waistStyle != null && !"NONE".equals(cfg.waistStyle)) {
            matrices.push(); this.getContextModel().body.applyTransform(matrices);
            matrices.translate(0.0f, 0.65f, 0.0f);
            renderWaistStatic(matrices, imm, cfg.waistStyle, light, state.age);
            matrices.pop();
        }

        if (cfg.petStyle != null && !"NONE".equals(cfg.petStyle)) {
            matrices.push();
            if (client.player.handSwinging) {
                float orbit = state.age * 0.45f;
                matrices.translate(MathHelper.sin(orbit) * 0.65f, 0.25f + MathHelper.sin(state.age * 0.5f) * 0.15f, -1.85f + MathHelper.cos(orbit) * 0.65f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 16.0f));
            } else {
                float bob = MathHelper.abs(MathHelper.sin(state.age * 0.25f)) * (0.04f + limbDistance * 0.18f);
                matrices.translate(0.58f + MathHelper.sin(state.age * 0.08f) * 0.08f, 0.85f - bob, 0.35f + MathHelper.cos(state.age * 0.08f) * 0.08f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(state.age * 0.12f) * 18.0f));
            }
            renderPetBody(matrices, imm, cfg.petStyle, light, state.age);
            matrices.pop();
        }
        imm.draw();
    }

    private static void renderBackStatic(MatrixStack m, VertexConsumerProvider pr, String style, int light) {
        int[] p = getPalette(style);
        if (style.startsWith("KATANAS")) {
            for (float a : new float[]{36f, -36f}) {
                m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(a));
                boxStatic(m, pr, light, -0.024f,-0.45f,-0.012f, 0.012f,0.36f,0.012f, p[0],p[1],p[2]);
                boxStatic(m, pr, 15728880, 0.012f,-0.45f,-0.010f, 0.025f,0.38f,0.010f, p[3],p[4],p[5]);
                boxStatic(m, pr, light, -0.065f,-0.48f,-0.045f, 0.065f,-0.445f,0.045f, p[6],p[7],p[8]);
                boxStatic(m, pr, light, -0.022f,-0.68f,-0.018f, 0.022f,-0.48f,0.018f, 28,28,36);
                m.pop();
            }
        } else if (style.startsWith("SCYTHE") || style.startsWith("AXE")) {
            m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-32.0f));
            boxStatic(m, pr, light, -0.022f,-0.58f,-0.022f, 0.022f,0.58f,0.022f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.02f,-0.60f,-0.018f, 0.32f,-0.50f,0.018f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, 0.05f,-0.50f,-0.012f, 0.44f,-0.45f,0.012f, p[6],p[7],p[8]);
            m.pop();
        } else if (style.startsWith("BACKPACK") || style.startsWith("JETPACK") || style.startsWith("QUIVER")) {
            boxStatic(m, pr, light, -0.19f,-0.22f,-0.06f, 0.19f,0.22f,0.11f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.20f,-0.24f,-0.07f, 0.20f,-0.11f,0.12f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.12f,-0.24f,0.115f, -0.08f,0.22f,0.135f, p[6],p[7],p[8]);
            boxStatic(m, pr, 15728880, 0.08f,-0.24f,0.115f, 0.12f,0.22f,0.135f, p[6],p[7],p[8]);
        } else {
            m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25.0f));
            boxStatic(m, pr, light, -0.045f,-0.48f,-0.015f, 0.045f,0.42f,0.015f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.02f,-0.46f,-0.018f, 0.02f,0.40f,0.018f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, -0.11f,-0.52f,-0.03f, 0.11f,-0.48f,0.03f, p[6],p[7],p[8]);
            boxStatic(m, pr, light, -0.025f,-0.72f,-0.02f, 0.025f,-0.52f,0.02f, 35,30,28);
            m.pop();
        }
    }

    private static void renderHeadStatic(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = getPalette(style);
        if (style.startsWith("CAP_")) {
            boxStatic(m, pr, light, -0.26f,-0.56f,-0.26f, 0.26f,-0.46f,0.26f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.23f,-0.50f,-0.42f, 0.23f,-0.46f,-0.25f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.06f,-0.55f,-0.27f, 0.06f,-0.49f,-0.255f, p[6],p[7],p[8]);
        } else if ("HAT_WITCH".equals(style)) {
            boxStatic(m, pr, light, -0.38f,-0.51f,-0.38f, 0.38f,-0.47f,0.38f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.22f,-0.62f,-0.22f, 0.22f,-0.51f,0.22f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, -0.14f,-0.74f,-0.14f, 0.14f,-0.62f,0.14f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.23f,-0.54f,-0.23f, 0.23f,-0.51f,0.23f, p[6],p[7],p[8]);
        } else if ("HAT_COWBOY".equals(style) || "TOPHAT".equals(style)) {
            boxStatic(m, pr, light, -0.36f,-0.51f,-0.36f, 0.36f,-0.47f,0.36f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.22f,-0.64f,-0.22f, 0.22f,-0.51f,0.22f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, -0.23f,-0.55f,-0.23f, 0.23f,-0.51f,0.23f, p[6],p[7],p[8]);
        } else if ("SAMURAI_HELM".equals(style)) {
            boxStatic(m, pr, light, -0.28f,-0.57f,-0.28f, 0.28f,-0.45f,0.28f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.18f,-0.66f,-0.29f, -0.04f,-0.55f,-0.26f, p[6],p[7],p[8]);
            boxStatic(m, pr, 15728880, 0.04f,-0.66f,-0.29f, 0.18f,-0.55f,-0.26f, p[6],p[7],p[8]);
        } else if (style.startsWith("HALO")) {
            m.push(); m.translate(0.0f, -0.62f + MathHelper.sin(age * 0.1f) * 0.03f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(age * 2.5f));
            boxStatic(m, pr, 15728880, -0.18f,-0.015f,-0.18f, 0.18f,0.015f,-0.14f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.18f,-0.015f,0.14f, 0.18f,0.015f,0.18f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.18f,-0.015f,-0.14f, -0.14f,0.015f,0.14f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, 0.14f,-0.015f,-0.14f, 0.18f,0.015f,0.14f, p[0],p[1],p[2]);
            m.pop();
        } else if (style.startsWith("CROWN")) {
            boxStatic(m, pr, light, -0.26f,-0.55f,-0.26f, 0.26f,-0.49f,0.26f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.26f,-0.63f,-0.26f, -0.16f,-0.55f,-0.18f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, -0.05f,-0.65f,-0.26f, 0.05f,-0.55f,-0.18f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, 0.16f,-0.63f,-0.26f, 0.26f,-0.55f,-0.18f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.03f,-0.54f,-0.275f, 0.03f,-0.50f,-0.255f, p[6],p[7],p[8]);
        } else if (style.startsWith("VISOR") || style.equals("HEADPHONES") || style.equals("AVIATORS") || style.equals("NINJA_BAND")) {
            boxStatic(m, pr, light, -0.27f,-0.34f,-0.285f, 0.27f,-0.19f,-0.245f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.24f,-0.31f,-0.295f, 0.24f,-0.22f,-0.275f, p[3],p[4],p[5]);
        } else if (style.startsWith("CAT_EARS")) {
            boxStatic(m, pr, light, -0.26f,-0.51f,-0.03f, 0.26f,-0.48f,0.03f, 35,35,42);
            boxStatic(m, pr, light, -0.24f,-0.62f,-0.04f, -0.08f,-0.50f,0.04f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.20f,-0.60f,-0.048f, -0.12f,-0.51f,-0.035f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, 0.08f,-0.62f,-0.04f, 0.24f,-0.50f,0.04f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, 0.12f,-0.60f,-0.048f, 0.20f,-0.51f,-0.035f, p[3],p[4],p[5]);
        } else {
            boxStatic(m, pr, light, -0.25f,-0.56f,-0.07f, -0.15f,-0.49f,0.03f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.28f,-0.64f,-0.09f, -0.19f,-0.56f,-0.01f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.26f,-0.71f,-0.11f, -0.20f,-0.64f,-0.05f, p[6],p[7],p[8]);
            boxStatic(m, pr, light, 0.15f,-0.56f,-0.07f, 0.25f,-0.49f,0.03f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, 0.19f,-0.64f,-0.09f, 0.28f,-0.56f,-0.01f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, 0.20f,-0.71f,-0.11f, 0.26f,-0.64f,-0.05f, p[6],p[7],p[8]);
        }
    }

    private static void renderNeckStatic(MatrixStack m, VertexConsumerProvider pr, String style, int light) {
        int[] p = getPalette(style);
        if (style.endsWith("CHAIN")) {
            boxStatic(m, pr, light, -0.16f,0.00f,-0.14f, 0.16f,0.035f,0.14f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.11f,0.035f,-0.145f, -0.07f,0.18f,-0.13f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, 0.07f,0.035f,-0.145f, 0.11f,0.18f,-0.13f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, -0.055f,0.18f,-0.155f, 0.055f,0.29f,-0.13f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.03f,0.205f,-0.165f, 0.03f,0.265f,-0.15f, p[6],p[7],p[8]);
        } else if (style.startsWith("CHOKER")) {
            boxStatic(m, pr, light, -0.18f,-0.02f,-0.15f, 0.18f,0.045f,0.15f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.025f,-0.005f,-0.185f, 0.025f,0.03f,-0.15f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.12f,-0.005f,-0.18f, -0.07f,0.03f,-0.15f, p[6],p[7],p[8]);
            boxStatic(m, pr, 15728880, 0.07f,-0.005f,-0.18f, 0.12f,0.03f,-0.15f, p[6],p[7],p[8]);
        } else {
            boxStatic(m, pr, light, -0.27f,-0.03f,-0.17f, 0.27f,0.08f,0.17f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, 0.04f,0.08f,-0.18f, 0.17f,0.36f,-0.14f, p[3],p[4],p[5]);
            boxStatic(m, pr, light, 0.04f,0.36f,-0.18f, 0.17f,0.41f,-0.14f, p[6],p[7],p[8]);
        }
    }

    private static void renderWaistStatic(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = getPalette(style); float wag = MathHelper.sin(age * 0.18f) * 14.0f;
        if (style.contains("FOX") || style.contains("WOLF")) {
            m.push(); m.translate(0.0f, 0.0f, 0.14f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32.0f));
            float[] sizes = {0.08f, 0.11f, 0.12f, 0.09f};
            for (int s = 0; s < 4; s++) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.45f));
                int r = s==3?p[6]:(int)MathHelper.lerp(s/3f,p[0],p[3]), g = s==3?p[7]:(int)MathHelper.lerp(s/3f,p[1],p[4]), b = s==3?p[8]:(int)MathHelper.lerp(s/3f,p[2],p[5]);
                boxStatic(m, pr, light, -sizes[s],-sizes[s],0.0f, sizes[s],sizes[s],0.16f, r,g,b);
                m.translate(0.0f, -0.02f, 0.15f);
            }
            m.pop();
        } else if (style.contains("TAIL")) {
            m.push(); m.translate(0.0f, 0.0f, 0.14f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f));
            for (int s = 0; s < 4; s++) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.55f));
                boxStatic(m, pr, light, -0.025f,-0.025f,0.0f, 0.025f,0.025f,0.14f, p[0],p[1],p[2]);
                m.translate(0.0f, -0.015f, 0.135f);
            }
            boxStatic(m, pr, 15728880, -0.07f,-0.035f,0.0f, 0.07f,0.035f,0.10f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.04f,-0.025f,0.10f, 0.04f,0.025f,0.16f, p[6],p[7],p[8]);
            m.pop();
        } else if (style.startsWith("AURA_")) {
            m.push(); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 4.0f));
            boxStatic(m, pr, 15728880, -0.45f,-0.02f,-0.45f, 0.45f,0.02f,-0.41f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.45f,-0.02f,0.41f, 0.45f,0.02f,0.45f, p[0],p[1],p[2]);
            boxStatic(m, pr, 15728880, -0.45f,-0.02f,-0.45f, -0.41f,0.02f,0.45f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, 0.41f,-0.02f,-0.45f, 0.45f,0.02f,0.45f, p[3],p[4],p[5]);
            m.pop();
        } else {
            m.push(); m.translate(-0.28f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
            boxStatic(m, pr, light, -0.03f,-0.03f,-0.45f, 0.03f,0.03f,0.55f, p[0],p[1],p[2]);
            boxStatic(m, pr, light, -0.055f,-0.055f,-0.47f, 0.055f,0.055f,-0.44f, p[3],p[4],p[5]);
            boxStatic(m, pr, 15728880, -0.024f,-0.024f,-0.68f, 0.024f,0.024f,-0.47f, p[6],p[7],p[8]);
            m.pop();
        }
    }

    private static void renderPetBody(MatrixStack matrices, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = getPalette(style);
        if ("MINION".equals(style)) {
            boxStatic(matrices, pr, light, -0.11f,-0.22f,-0.09f, 0.11f,0.08f,0.09f, p[0],p[1],p[2]);
            boxStatic(matrices, pr, light, -0.115f,0.04f,-0.095f, 0.115f,0.22f,0.095f, p[3],p[4],p[5]);
            boxStatic(matrices, pr, light, -0.12f,-0.12f,-0.098f, 0.12f,-0.07f,0.098f, 25,25,30);
            boxStatic(matrices, pr, 15728880, -0.055f,-0.14f,-0.115f, 0.055f,-0.04f,-0.09f, p[6],p[7],p[8]);
            boxStatic(matrices, pr, 15728880, -0.035f,-0.12f,-0.12f, 0.035f,-0.06f,-0.11f, 255,255,255);
        } else if ("AMONGUS".equals(style)) {
            boxStatic(matrices, pr, light, -0.12f,-0.22f,-0.09f, 0.12f,0.14f,0.09f, p[0],p[1],p[2]);
            boxStatic(matrices, pr, light, -0.09f,-0.14f,0.09f, 0.09f,0.10f,0.16f, p[6],p[7],p[8]);
            boxStatic(matrices, pr, 15728880, -0.08f,-0.14f,-0.115f, 0.08f,-0.03f,-0.085f, p[3],p[4],p[5]);
            float step = MathHelper.sin(age * 0.35f) * 0.06f;
            boxStatic(matrices, pr, light, -0.10f,0.14f,-0.06f+step, -0.02f,0.24f,0.06f+step, p[0],p[1],p[2]);
                        boxStatic(matrices, pr, light, 0.02f,0.14f,-0.06f-step, 0.10f,0.24f,0.06f-step, p[0],p[1],p[2]);
        } else if ("UFO".equals(style) || "CYBER_DRONE".equals(style)) {
            boxStatic(matrices, pr, light, -0.16f,-0.03f,-0.16f, 0.16f,0.03f,0.16f, p[0],p[1],p[2]);
            boxStatic(matrices, pr, 15728880, -0.08f,-0.09f,-0.08f, 0.08f,-0.03f,0.08f, p[3],p[4],p[5]);
            boxStatic(matrices, pr, 15728880, -0.18f,-0.01f,-0.02f, 0.18f,0.01f,0.02f, p[6],p[7],p[8]);
        } else if ("DRAGON".equals(style) || "PHOENIX_PET".equals(style) || "BAT_PET".equals(style) || "MINI_BEE".equals(style)) {
            boxStatic(matrices, pr, light, -0.09f,-0.08f,-0.10f, 0.09f,0.08f,0.10f, p[0],p[1],p[2]);
            float wf = MathHelper.sin(age * 0.55f) * 28.0f;
            matrices.push(); matrices.translate(-0.09f,-0.02f,0.0f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf)); boxStatic(matrices, pr, 15728880, -0.16f,-0.02f,-0.04f, 0.0f,0.01f,0.05f, p[3],p[4],p[5]); matrices.pop();
            matrices.push(); matrices.translate(0.09f,-0.02f,0.0f); matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf)); boxStatic(matrices, pr, 15728880, 0.0f,-0.02f,-0.04f, 0.16f,0.01f,0.05f, p[3],p[4],p[5]); matrices.pop();
        } else {
            boxStatic(matrices, pr, light, -0.10f,-0.08f,-0.10f, 0.10f,0.10f,0.10f, p[0],p[1],p[2]);
            boxStatic(matrices, pr, light, -0.09f,-0.15f,-0.03f, -0.04f,-0.08f,0.03f, p[3],p[4],p[5]);
            boxStatic(matrices, pr, light, 0.04f,-0.15f,-0.03f, 0.09f,-0.08f,0.03f, p[3],p[4],p[5]);
            boxStatic(matrices, pr, light, -0.04f,0.00f,0.10f, 0.04f,0.07f,0.22f, p[3],p[4],p[5]);
            boxStatic(matrices, pr, 15728880, -0.07f,-0.04f,-0.11f, -0.03f,0.00f,-0.10f, p[6],p[7],p[8]);
            boxStatic(matrices, pr, 15728880, 0.03f,-0.04f,-0.11f, 0.07f,0.00f,-0.10f, p[6],p[7],p[8]);
        }
    }

    private static void renderWingStatic(MatrixStack matrices, VertexConsumerProvider pr, String style, int light, float age, float flap, boolean left) {
        int[] p = getPalette(style); int[] c0 = {p[0],p[1],p[2]}, c1 = {p[3],p[4],p[5]}, c2 = {p[6],p[7],p[8]};
        boolean spikes = "THORN".equals(style) || "PREDATOR".equals(style) || "MECHA".equals(style) || "VOID".equals(style);
        float dir = left ? -1.0f : 1.0f;
        matrices.push(); matrices.translate(dir * 0.06f, 0.14f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        for (int b = 0; b < 6; b++) {
            float t = b / 5.0f, xA = b * 0.075f, xB = xA + 0.085f, yOff = -b * 0.008f;
            boxStatic(matrices, pr, light, left?-xB:xA, -0.065f+yOff, -0.028f, left?-xA:xB, 0.025f+yOff, 0.028f, (int)MathHelper.lerp(t,c0[0],c1[0]), (int)MathHelper.lerp(t,c0[1],c1[1]), (int)MathHelper.lerp(t,c0[2],c1[2]));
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
                boxStatic(matrices, pr, s >= 6 ? 15728880 : light, left?-pB:pA, -hH, -hZ, left?-pA:pB, hH, hZ, (int)MathHelper.lerp(k,a[0],b[0]), (int)MathHelper.lerp(k,a[1],b[1]), (int)MathHelper.lerp(k,a[2],b[2]));
            }
            if (spikes && i % 2 == 0) { float sp = len * 0.48f; boxStatic(matrices, pr, 15728880, left?-sp-0.025f:sp, 0.032f, -0.006f, left?-sp:sp+0.025f, 0.075f, 0.006f, c2[0],c2[1],c2[2]); }
            matrices.pop();
        }
        matrices.pop();
    }

    private static void renderCustomWing(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float angle, boolean left) {
        matrices.push(); matrices.translate(left ? -0.07f : 0.07f, 0.16f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? angle : -angle));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        if (left) drawQuad(matrices, pr, tex, light, -0.95f,-0.28f, 0.0f,0.62f, 255,255,255,245);
        else drawQuad(matrices, pr, tex, light, 0.0f,-0.28f, 0.95f,0.62f, 255,255,255,245);
        matrices.pop();
    }

    private static void drawQuad(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float x2, float y2, int r, int g, int b, int a) {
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

    private static void boxStatic(MatrixStack matrices, VertexConsumerProvider pr, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(getWhite()));
        Matrix4f m = matrices.peek().getPositionMatrix();
        quad(vc,m, x1,y1,z2, x2,y1,z2, x2,y2,z2, x1,y2,z2, (int)(r*0.95f),(int)(g*0.95f),(int)(b*0.95f),255,light);
        quad(vc,m, x2,y1,z1, x1,y1,z1, x1,y2,z1, x2,y2,z1, (int)(r*0.95f),(int)(g*0.95f),(int)(b*0.95f),255,light);
        quad(vc,m, x1,y1,z1, x1,y1,z2, x1,y2,z2, x1,y2,z1, (int)(r*0.82f),(int)(g*0.82f),(int)(b*0.82f),255,light);
        quad(vc,m, x2,y1,z2, x2,y1,z1, x2,y2,z1, x2,y2,z2, (int)(r*0.82f),(int)(g*0.82f),(int)(b*0.82f),255,light);
        quad(vc,m, x1,y1,z1, x2,y1,z1, x2,y1,z2, x1,y1,z2, r,g,b,255,light);
        quad(vc,m, x1,y2,z2, x2,y2,z2, x2,y2,z1, x1,y2,z1, (int)(r*0.68f),(int)(g*0.68f),(int)(b*0.68f),255,light);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a, int light) {
        vc.vertex(m,x1,y1,z1).color(r,g,b,a).texture(0,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
        vc.vertex(m,x2,y2,z2).color(r,g,b,a).texture(1,0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
        vc.vertex(m,x3,y3,z3).color(r,g,b,a).texture(1,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
        vc.vertex(m,x4,y4,z4).color(r,g,b,a).texture(0,1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0,1,0);
    }
}

