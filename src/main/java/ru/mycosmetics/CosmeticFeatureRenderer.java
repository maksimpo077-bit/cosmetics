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

        // 1. Крылья (жёстко привязаны к спине, повторяют наклон при приседании)
        if (!"NONE".equals(cfg.wingStyle)) {
            float flap = 0.28f + MathHelper.sin(state.age * 0.16f) * (0.15f + limbDistance * 0.25f);
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            if ("CUSTOM".equals(cfg.wingStyle)) {
                Identifier tex = TextureManager.getTexture("wings", cfg.selectedWingFile);
                if (tex != null) {
                    for (int side = 0; side < 2; side++) {
                        boolean left = side == 0;
                        matrices.push();
                        matrices.translate(left ? -0.05f : 0.05f, 0.14f, 0.15f);
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
                        CosmeticModels.drawQuad(matrices, imm, tex, light, left ? -0.95f : 0.0f, -0.28f, left ? 0.0f : 0.95f, 0.62f, 255, 255, 255, 245);
                        matrices.pop();
                    }
                }
            } else {
                CosmeticModels.renderWing(matrices, imm, cfg.wingStyle, light, state.age, flap, true);
                CosmeticModels.renderWing(matrices, imm, cfg.wingStyle, light, state.age, flap, false);
            }
            matrices.pop();
        }

        // 2. Спина и плащи
        if (!"NONE".equals(cfg.backStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            if ("SHIELD".equals(cfg.backStyle)) {
                Identifier tex = TextureManager.getTexture("shields", cfg.selectedBackFile);
                if (tex != null) {
                    matrices.translate(0.0f, 0.28f, 0.16f);
                    CosmeticModels.box(matrices, imm, light, -0.30f, -0.36f, -0.015f, 0.30f, 0.36f, 0.005f, 60, 65, 75);
                    CosmeticModels.drawQuad(matrices, imm, tex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
                }
            } else if ("CAPE_CUSTOM".equals(cfg.backStyle) || cfg.backStyle.startsWith("CAPE_")) {
                Identifier customTex = "CAPE_CUSTOM".equals(cfg.backStyle)
                    ? TextureManager.getTexture("capes", cfg.selectedBackFile)
                    : null;
                CapePhysicsRenderer.render(matrices, imm, cfg.backStyle, customTex, light, state.age, limbDistance);
            } else {
                matrices.translate(0.0f, 0.28f, 0.16f);
                CosmeticModels.renderBack(matrices, imm, cfg.backStyle, light);
            }
            matrices.pop();
        }

        // 3. Шея
        if (!"NONE".equals(cfg.neckStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            CosmeticModels.renderNeck(matrices, imm, cfg.neckStyle, light);
            matrices.pop();
        }

        // 4. Голова (повторяет повороты и наклоны головы)
        if (!"NONE".equals(cfg.headStyle)) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            HatAndHeadModels.render(matrices, imm, cfg.headStyle, light, state.age);
            matrices.pop();
        }

        // 5. Пояс и хвосты
        if (!"NONE".equals(cfg.waistStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            matrices.translate(0.0f, 0.68f, 0.0f);
            CosmeticModels.renderWaist(matrices, imm, cfg.waistStyle, light, state.age);
            matrices.pop();
        }

        // 6. 3D-ауры и эффекты вокруг игрока
        if (!"NONE".equals(cfg.trailType)) {
            matrices.push();
            AuraModels.render(matrices, imm, cfg.trailType, light, state.age);
            matrices.pop();
        }

        // 7. Питомец — привязан к корпусу справа на уровне плеча, всегда рядом с тобой
        if (!"NONE".equals(cfg.petStyle)) {
            matrices.push();
            this.getContextModel().body.applyTransform(matrices);
            float floatY = MathHelper.sin(state.age * 0.14f) * 0.045f;
            float runBounce = Math.abs(MathHelper.sin(state.age * 0.45f)) * limbDistance * 0.05f;
            float sideSway = MathHelper.cos(state.age * 0.09f) * 0.03f;
            // Позиция: -0.52f справа от плеча игрока, 0.12f по высоте, -0.05f чуть вперёд чтобы видеть боковым зрением
            matrices.translate(-0.52f + sideSway, 0.12f + floatY - runBounce, -0.05f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(12.0f + MathHelper.sin(state.age * 0.08f) * 10.0f));
            PetModels.render(matrices, imm, cfg.petStyle, light, state.age, limbDistance);
            matrices.pop();
        }

        imm.draw();
    }
}
