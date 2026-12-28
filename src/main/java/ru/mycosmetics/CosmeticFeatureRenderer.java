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
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static float smoothedPetJump = 0.0f;

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    public static int[] getPalette(String style) {
        return CosmeticPalettes.get(style);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        if (state.invisible) return;
        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        if (cfg == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate vertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();
        float age = state.age;

        if (!"NONE".equals(cfg.wingStyle)) {
            if ("CUSTOM".equals(cfg.wingStyle)) {
                Identifier custom = TextureManager.getTexture("wings", cfg.selectedWingFile);
                if (custom != null) renderCustomWingPair(matrices, vertexConsumers, custom, light, age);
            } else {
                CosmeticModels.renderWings(matrices, vertexConsumers, cfg.wingStyle, light, age, 0.0f);
            }
        }

        if (!"NONE".equals(cfg.backStyle)) {
            if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex != null) renderCustomShield(matrices, vertexConsumers, tex, light);
            } else if ("CAPE_CUSTOM".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("capes", cfg.selectedBackFile);
                if (tex != null) CapePhysicsRenderer.render(matrices, vertexConsumers, "CAPE_ROYAL", tex, light, age, 0.0f);
            } else if (cfg.backStyle.startsWith("CAPE_")) {
                CapePhysicsRenderer.render(matrices, vertexConsumers, cfg.backStyle, null, light, age, 0.0f);
            } else {
                CosmeticModels.renderBackItem(matrices, vertexConsumers, cfg.backStyle, light, age);
            }
        }

        if (!"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            HatAndHeadModels.render(matrices, vertexConsumers, cfg.headStyle, light, age);
            matrices.pop();
        }

        if (!"NONE".equals(cfg.neckStyle)) {
            CosmeticModels.renderNeckItem(matrices, vertexConsumers, cfg.neckStyle, light, age);
        }

        if (!"NONE".equals(cfg.waistStyle)) {
            if (cfg.waistStyle.startsWith("AURA_")) {
                AuraModels.render(matrices, vertexConsumers, cfg.waistStyle, light, age);
            } else {
                CosmeticModels.renderWaistItem(matrices, vertexConsumers, cfg.waistStyle, light, age);
            }
        }

        if (!"NONE".equals(cfg.petStyle)) {
            PlayerEntity player = mc.player;
            float targetJump = 0.0f;
            boolean inAir = false;
            if (player != null) {
                double vy = player.getVelocity().y;
                inAir = !player.isOnGround() && !player.isSwimming();
                if (inAir) {
                    targetJump = (float) MathHelper.clamp(vy * 0.85 + 0.32, -0.10, 0.58);
                }
            }
            smoothedPetJump = MathHelper.lerp(0.22f, smoothedPetJump, targetJump);

            matrices.push();
            matrices.translate(0.58f, 0.88f - smoothedPetJump, -0.05f);
            if (inAir) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-smoothedPetJump * 36.0f));
            }
            PetModels.render(matrices, vertexConsumers, cfg.petStyle, light, age, 0.0f, inAir, smoothedPetJump);
            matrices.pop();
        }

        if (cfg.trailType != null && !"NONE".equals(cfg.trailType)) {
            renderGroundEffectRing(matrices, vertexConsumers, cfg.trailType, age);
        }

        vertexConsumers.draw();
    }

    private void renderGroundEffectRing(MatrixStack m, VertexConsumerProvider pr, String trail, float age) {
        int[] p = CosmeticPalettes.get(trail);
        Identifier tex = CosmeticModels.getHdTex(trail);
        int full = 15728880;
        m.push();
        m.translate(0.0f, 1.44f, 0.0f);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.3f));
        int segs = 20;
        for (int i = 0; i < segs; i++) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((360.0f / segs) * i));
            float pulse = MathHelper.sin(age * 0.11f + i * 0.6f) * 0.03f;
            CosmeticModels.hdBox(m, pr, tex, full, -0.055f, -0.01f, 0.52f + pulse, 0.055f, 0.012f, 0.56f + pulse, p[0], p[1], p[2]);
            if (i % 4 == 0) {
                float orbY = -0.08f + MathHelper.sin(age * 0.11f + i) * 0.06f;
                CosmeticModels.hdBox(m, pr, tex, full, -0.025f, orbY - 0.025f, 0.54f, 0.025f, orbY + 0.025f, 0.59f, p[6], p[7], p[8]);
            }
            m.pop();
        }
        m.pop();
    }

    private void renderCustomWingPair(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float age) {
        float flap = 14.0f + (MathHelper.sin(age * 0.11f) * 0.5f + 0.5f) * 40.0f;
        for (int side : new int[]{-1, 1}) {
            matrices.push();
            matrices.translate(side * 0.06f, 0.12f, 0.15f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -8.0f));
            VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
            Matrix4f m = matrices.peek().getPositionMatrix();
            float x1 = side == 1 ? 0.0f : -1.10f;
            float x2 = side == 1 ? 1.10f : 0.0f;
            float u1 = side == 1 ? 0.0f : 1.0f;
            float u2 = side == 1 ? 1.0f : 0.0f;
            vc.vertex(m, x1, -0.25f, 0).color(255, 255, 255, 255).texture(u1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
            vc.vertex(m, x1, 0.78f, 0).color(255, 255, 255, 255).texture(u1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
            vc.vertex(m, x2, 0.78f, 0).color(255, 255, 255, 255).texture(u2, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
            vc.vertex(m, x2, -0.25f, 0).color(255, 255, 255, 255).texture(u2, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
            matrices.pop();
        }
    }

    private void renderCustomShield(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light) {
        matrices.push();
        matrices.translate(0.0f, 0.34f, 0.18f);
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f m = matrices.peek().getPositionMatrix();
        vc.vertex(m, -0.32f, -0.38f, 0).color(255, 255, 255, 255).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, -0.32f, 0.38f, 0).color(255, 255, 255, 255).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, 0.32f, 0.38f, 0).color(255, 255, 255, 255).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, 0.32f, -0.38f, 0).color(255, 255, 255, 255).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        matrices.pop();
    }
}
