package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    public static int[] getPalette(String s) {
        return CosmeticPalettes.get(s);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        VertexConsumerProvider.Immediate imm = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();

        if (!"NONE".equals(cfg.wingStyle)) {
            float flap = 0.25f + MathHelper.sin(state.age * 0.16f) * (0.16f + limbDistance * 0.28f);
            if ("CUSTOM".equals(cfg.wingStyle)) {
                Identifier tex = TextureManager.getTexture("wings", cfg.selectedWingFile);
                if (tex != null) {
                    for (int side = 0; side < 2; side++) {
                        boolean left = side == 0;
                        matrices.push();
                        this.getContextModel().body.applyTransform(matrices);
                        matrices.translate(left ? -0.05f : 0.05f, 0.14f, 0.15f);
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
                        CosmeticModels.drawQuad(matrices, imm, tex, light, left ? -0.95f : 0.0f, -0.28f, left ? 0.0f : 0.95f, 0.62f, 255, 255, 255, 245);
                        matrices.pop();
                    }
                }
            } else {
                matrices.push();
                this.getContextModel().body.applyTransform(matrices);
                CosmeticModels.renderWing(matrices, imm, cfg.wingStyle, light, state.age, flap, true);
                CosmeticModels.renderWing(matrices, imm, cfg.wingStyle, light, state.age, flap, false);
                matrices.pop();
            }
        }

        if (!"NONE".equals(cfg.backStyle)) {
            if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex != null) {
                    matrices.push();
                    this.getContextModel().body.applyTransform(matrices);
                    matrices.translate(0.0f, 0.28f, 0.16f);
                    CosmeticModels.box(matrices, imm, light, -0.30f, -0.36f, -0.015f, 0.30f, 0.36f, 0.005f, 60, 65, 75);
                    CosmeticModels.drawQuad(matrices, imm, tex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
                    matrices.pop();
                }
            } else if ("CAPE_CUSTOM".equals(cfg.backStyle) || cfg.backStyle.startsWith("CAPE_")) {
                Identifier tex = "CAPE_CUSTOM".equals(cfg.backStyle)
                    ? TextureManager.getTexture("capes", cfg.selectedBackFile)
                    : CosmeticsScreen.getMenuIcon(cfg.backStyle, 2);
                if (tex != null) {
                    matrices.push();
                    this.getContextModel().body.applyTransform(matrices);
                    matrices.translate(0.0f, 0.02f, 0.14f);
                    float swing = 8.0f + limbDistance * 36.0f + MathHelper.sin(state.age * 0.12f) * 3.0f;
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing));
                    CosmeticModels.drawQuad(matrices, imm, tex, light, -0.28f, 0.0f, 0.28f, 0.92f, 255, 255, 255, 255);
                    matrices.pop();
                }
            } else {
                matrices.push();
                this.getContextModel().body.applyTransform(matrices);
                matrices.translate(0.0f, 0.28f, 0.16f);
                CosmeticModels.renderBack(matrices, imm, cfg.backStyle, light);
                matrices.pop();
            }
        }

        if (!"NONE".equals(cfg.neckStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            CosmeticModels.renderNeck(matrices, imm, cfg.neckStyle, light);
            matrices.pop();
        }

        if (!"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            CosmeticModels.renderHead(matrices, imm, cfg.headStyle, light, state.age);
            matrices.pop();
        }

        if (!"NONE".equals(cfg.waistStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            matrices.translate(0.0f, 0.68f, 0.0f);
            CosmeticModels.renderWaist(matrices, imm, cfg.waistStyle, light, state.age);
            matrices.pop();
        }

        if (!"NONE".equals(cfg.petStyle)) {
            matrices.push();
            float bob = MathHelper.sin(state.age * 0.14f) * 0.045f + MathHelper.sin(state.age * 0.45f) * limbDistance * 0.04f;
            float swayX = MathHelper.cos(state.age * 0.08f) * 0.05f;
            float swayZ = MathHelper.sin(state.age * 0.10f) * 0.05f;
            matrices.translate(0.62f + swayX, 0.56f + bob, 0.08f + swayZ);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(state.age * 0.09f) * 14.0f));
            PetModels.render(matrices, imm, cfg.petStyle, light, state.age, limbDistance);
            matrices.pop();
        }

        imm.draw();
    }
}
