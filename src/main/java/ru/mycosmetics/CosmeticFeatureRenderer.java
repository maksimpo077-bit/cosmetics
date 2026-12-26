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
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier DEFAULT_WHITE = Identifier.ofVanilla("textures/misc/white.png");

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.invisible) return;
        if (state.playerName != null && !state.playerName.getString().equals(client.player.getName().getString())) return;

        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

        if (cfg.wingsEnabled) {
            Identifier wingTex = TextureManager.getTexture("wings", cfg.selectedWing);
            if (wingTex == null) wingTex = DEFAULT_WHITE;

            float flap = MathHelper.sin(state.age * 0.25f) * 0.35f + 0.45f;
            if (state.isGliding) flap = MathHelper.sin(state.age * 0.65f) * 0.55f + 0.65f;

            renderWing(matrices, immediate, wingTex, light, flap, true);
            renderWing(matrices, immediate, wingTex, light, flap, false);
        }

        if (cfg.shieldEnabled) {
            Identifier shieldTex = TextureManager.getTexture("shields", cfg.selectedShield);
            if (shieldTex != null) {
                matrices.push();
                if (state.isInSneakingPose) {
                    matrices.translate(0.0f, 0.2f, 0.0f);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
                }
                matrices.translate(0.0f, 0.38f, 0.16f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15.0f));
                drawQuad(matrices, immediate, shieldTex, light, -0.28f, -0.34f, 0.28f, 0.34f, 255, 255, 255, 255);
                matrices.pop();
            }
        }

        if (cfg.capeEnabled && !cfg.shieldEnabled) {
            Identifier capeTex = TextureManager.getTexture("capes", cfg.selectedCape);
            if (capeTex != null) {
                matrices.push();
                matrices.translate(0.0f, 0.02f, 0.14f);
                float swing = 12.0f + MathHelper.sin(state.age * 0.15f) * 4.0f + limbDistance * 35.0f;
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(swing, 65.0f)));
                drawQuad(matrices, immediate, capeTex, light, -0.28f, 0.0f, 0.28f, 0.92f, 255, 255, 255, 255);
                matrices.pop();
            }
        }

        if (cfg.haloEnabled) {
            matrices.push();
            this.getContextModel().head.applyTransform(matrices);
            matrices.translate(0.0f, -0.62f + MathHelper.sin(state.age * 0.1f) * 0.03f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(state.age * 2.0f));
            drawQuad(matrices, immediate, DEFAULT_WHITE, 15728880, -0.22f, -0.22f, 0.22f, 0.22f, 255, 220, 80, 200);
            matrices.pop();
        }

        immediate.draw();
    }

    private void renderWing(MatrixStack matrices, VertexConsumerProvider provider, Identifier tex, int light, float angle, boolean left) {
        matrices.push();
        matrices.translate(left ? -0.08f : 0.08f, 0.18f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(left ? angle : -angle));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 12.0f : -12.0f));
        if (left) {
            drawQuad(matrices, provider, tex, light, -0.85f, -0.25f, 0.0f, 0.55f, 255, 255, 255, 240);
        } else {
            drawQuad(matrices, provider, tex, light, 0.0f, -0.25f, 0.85f, 0.55f, 255, 255, 255, 240);
        }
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
}
