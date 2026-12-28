package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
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
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        if (state.invisible) return;
        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        float age = state.age;

        // 1. КРЫЛЬЯ (строго за спиной с плавным хлопком, без залёта на грудь)
        if (!"NONE".equals(cfg.wingStyle)) {
            if ("CUSTOM".equals(cfg.wingStyle)) {
                Identifier custom = TextureManager.getTexture("wings", cfg.selectedWingFile);
                if (custom != null) renderCustomWingPair(matrices, vertexConsumers, custom, light, age, limbDistance);
            } else {
                CosmeticModels.renderWings(matrices, vertexConsumers, cfg.wingStyle, light, age, limbDistance);
            }
        }

        // 2. СПИНА И ПЛАЩИ
        if (!"NONE".equals(cfg.backStyle)) {
            if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex != null) renderCustomShield(matrices, vertexConsumers, tex, light);
            } else if ("CAPE_CUSTOM".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("capes", cfg.selectedBackFile);
                if (tex != null) CapePhysicsRenderer.render(matrices, vertexConsumers, "CAPE_ROYAL", tex, light, age, limbDistance);
            } else if (cfg.backStyle.startsWith("CAPE_")) {
                CapePhysicsRenderer.render(matrices, vertexConsumers, cfg.backStyle, null, light, age, limbDistance);
            } else {
                CosmeticModels.renderBackItem(matrices, vertexConsumers, cfg.backStyle, light, age);
            }
        }

        // 3. ГОЛОВА
        if (!"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            HatAndHeadModels.render(matrices, vertexConsumers, cfg.headStyle, light, age);
            matrices.pop();
        }

        // 4. ШЕЯ
        if (!"NONE".equals(cfg.neckStyle)) {
            CosmeticModels.renderNeckItem(matrices, vertexConsumers, cfg.neckStyle, light, age);
        }

        // 5. ПОЯС И АУРЫ
        if (!"NONE".equals(cfg.waistStyle)) {
            if (cfg.waistStyle.startsWith("AURA_")) {
                AuraModels.render(matrices, vertexConsumers, cfg.waistStyle, light, age);
            } else {
                CosmeticModels.renderWaistItem(matrices, vertexConsumers, cfg.waistStyle, light, age);
            }
        }

        // 6. ПИТОМЕЦ (с реакцией на прыжок игрока!)
        if (!"NONE".equals(cfg.petStyle)) {
            MinecraftClient mc = MinecraftClient.getInstance();
            PlayerEntity player = mc.player;
            float targetJump = 0.0f;
            boolean inAir = false;
            if (player != null) {
                double vy = player.getVelocity().y;
                inAir = !player.isOnGround() && !player.isSwimming();
                if (inAir) {
                    // При взлёте питомец подпрыгивает выше, при падении плавно планирует
                    targetJump = (float) MathHelper.clamp(vy * 0.75 + 0.28, -0.15, 0.52);
                }
            }
            smoothedPetJump = MathHelper.lerp(0.18f, smoothedPetJump, targetJump);

            matrices.push();
            // Позиция справа от игрока на уровне земли/пояса
            matrices.translate(0.58f, 0.88f - smoothedPetJump, -0.05f);
            // Лёгкий наклон корпуса питомца при прыжке
            if (inAir) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-smoothedPetJump * 35.0f));
            }
            PetModels.render(matrices, vertexConsumers, cfg.petStyle, light, age, limbDistance, inAir, smoothedPetJump);
            matrices.pop();
        }
    }

    private void renderCustomWingPair(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float age, float limbDistance) {
        // Раскрытие строго за спиной от 18° (сложены) до 68° (раскрыты) — никогда не уходят вперёд игрока
        float flap = 18.0f + (MathHelper.sin(age * 0.22f) * 0.5f + 0.5f) * (32.0f + limbDistance * 22.0f);
        for (int side : new int[]{-1, 1}) {
            matrices.push();
            matrices.translate(side * 0.08f, 0.12f, 0.16f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * flap));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -10.0f));
            VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
            Matrix4f m = matrices.peek().getPositionMatrix();
            float x1 = side == 1 ? 0.0f : -1.15f;
            float x2 = side == 1 ? 1.15f : 0.0f;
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
