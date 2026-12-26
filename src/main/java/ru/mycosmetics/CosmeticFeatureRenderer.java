package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) {
        super(ctx);
    }

    public static int[] getPalette(String id) {
        return CosmeticPalettes.get(id);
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
                if (tex != null) {
                    for (boolean left : new boolean[]{true, false}) {
                        matrices.push();
                        matrices.translate(left ? -0.07f : 0.07f, 0.16f, 0.14f);
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
                        CosmeticModels.drawQuad(matrices, imm, tex, light, left ? -0.95f : 0.0f, -0.28f, left ? 0.0f : 0.95f, 0.62f, 255, 255, 255, 245);
                        matrices.pop();
                    }
                }
            } else {
                CosmeticModels.renderWing(matrices, imm, cfg.wingStyle, light, state.age, flap, true);
                CosmeticModels.renderWing(matrices, imm, cfg.wingStyle, light, state.age, flap, false);
            }
        }

        if (cfg.backStyle != null && !"NONE".equals(cfg.backStyle)) {
            if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex == null) tex = CosmeticsScreen.getMenuIcon("ABYSS", 0);
                matrices.push();
                matrices.translate(0.0f, 0.38f, 0.16f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
                CosmeticModels.box(matrices, imm, light, -0.30f, -0.36f, -0.015f, 0.30f, 0.36f, 0.005f, 60, 65, 75);
                CosmeticModels.drawQuad(matrices, imm, tex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
                matrices.pop();
            } else if (cfg.backStyle.startsWith("CAPE")) {
                Identifier tex = "CAPE_CUSTOM".equals(cfg.backStyle)
                    ? TextureManager.getTexture("capes", cfg.selectedBackFile)
                    : CosmeticsScreen.getMenuIcon(cfg.backStyle, 2);
                if (tex == null) tex = CosmeticsScreen.getMenuIcon("CAPE_ABYSS", 2);
                matrices.push();
                matrices.translate(0.0f, 0.02f, 0.14f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
                    Math.min(12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f, 65.0f)
                ));
                CosmeticModels.drawQuad(matrices, imm, tex, light, -0.28f, 0.0f, 0.28f, 0.92f, 255, 255, 255, 255);
                matrices.pop();
            } else {
                matrices.push();
                matrices.translate(0.0f, 0.32f, 0.16f);
                CosmeticModels.renderBack(matrices, imm, cfg.backStyle, light);
                matrices.pop();
            }
        }

        if (cfg.neckStyle != null && !"NONE".equals(cfg.neckStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            CosmeticModels.renderNeck(matrices, imm, cfg.neckStyle, light);
            matrices.pop();
        }

        if (cfg.headStyle != null && !"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            matrices.translate(0.0f, -0.015f, 0.0f);
            CosmeticModels.renderHead(matrices, imm, cfg.headStyle, light, state.age);
            matrices.pop();
        }

        if (cfg.waistStyle != null && !"NONE".equals(cfg.waistStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            matrices.translate(0.0f, 0.65f, 0.0f);
            CosmeticModels.renderWaist(matrices, imm, cfg.waistStyle, light, state.age);
            matrices.pop();
        }

        if (cfg.petStyle != null && !"NONE".equals(cfg.petStyle)) {
            matrices.push();
            boolean inAir = !client.player.isOnGround();
            if (client.player.handSwinging) {
                float orbit = state.age * 0.55f;
                matrices.translate(MathHelper.sin(orbit) * 0.85f, 0.15f + MathHelper.cos(orbit * 2.0f) * 0.15f, -0.85f + MathHelper.cos(orbit) * 0.85f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(state.age * 22.0f));
            } else {
                float floatX = MathHelper.sin(state.age * 0.09f) * 0.12f;
                float floatY = MathHelper.sin(state.age * 0.16f) * 0.09f;
                float floatZ = MathHelper.cos(state.age * 0.09f) * 0.12f;
                float jumpY = inAir ? -0.32f : 0.0f;
                float runBounce = limbDistance > 0.05f ? -Math.abs(MathHelper.sin(limbAngle * 0.75f)) * 0.14f : 0.0f;
                matrices.translate(0.68f + floatX, 0.62f + floatY + jumpY + runBounce, 0.15f + floatZ);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(state.age * 0.08f) * 18.0f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(limbDistance * 18.0f));
            }
            PetModels.render(matrices, imm, cfg.petStyle, light, state.age, limbDistance);
            matrices.pop();
        }

        imm.draw();
    }
}
