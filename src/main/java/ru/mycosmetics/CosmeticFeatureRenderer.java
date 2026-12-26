package ru.mycosmetics;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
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
    private static final ModelPart WINGS_ROOT = createWingsData().createModel();
    private static final ModelPart LEFT_INNER = WINGS_ROOT.getChild("left_wing").getChild("left_inner");
    private static final ModelPart LEFT_MID = LEFT_INNER.getChild("left_mid");
    private static final ModelPart LEFT_OUTER = LEFT_MID.getChild("left_outer");
    private static final ModelPart RIGHT_INNER = WINGS_ROOT.getChild("right_wing").getChild("right_inner");
    private static final ModelPart RIGHT_MID = RIGHT_INNER.getChild("right_mid");
    private static final ModelPart RIGHT_OUTER = RIGHT_MID.getChild("right_outer");

    private static final ModelPart BACK_PACK = box(10, 12, 5);
    private static final ModelPart BACK_BLADE = box(3, 22, 2);
    private static final ModelPart CAPE_MESH = box(10, 16, 1);
    private static final ModelPart HEAD_CROWN = box(10, 4, 10);
    private static final ModelPart HEAD_HORN = box(2, 7, 2);
    private static final ModelPart NECK_RING = box(9, 2, 9);
    private static final ModelPart NECK_GEM = box(3, 3, 2);
    private static final ModelPart BELT_BAND = box(9, 3, 5);
    private static final ModelPart BELT_SIDE = box(2, 7, 3);
    private static final ModelPart PET_BODY = box(6, 6, 6);
    private static final ModelPart PET_WING = box(5, 3, 1);
    private static final ModelPart EFFECT_SHARD = box(2, 2, 2);

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) {
        super(ctx);
    }

    private static ModelPart box(float w, float h, float d) {
        ModelData data = new ModelData();
        data.getRoot().addChild("b",
            ModelPartBuilder.create().uv(0, 0).cuboid(-w / 2f, -h / 2f, -d / 2f, w, h, d, new Dilation(0.01f)),
            ModelTransform.NONE);
        return TexturedModelData.of(data, 256, 256).createModel();
    }

    private static TexturedModelData createWingsData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        Dilation dil = new Dilation(0.02f);

        ModelPartData lw = root.addChild("left_wing", ModelPartBuilder.create(), ModelTransform.of(1.5f, 2.0f, 2.4f, 0f, 0f, 0f));
        ModelPartData li = lw.addChild("left_inner",
            ModelPartBuilder.create().uv(0, 0).cuboid(0.0f, -3.0f, -1.4f, 14.0f, 12.0f, 2.8f, dil),
            ModelTransform.NONE);
        ModelPartData lm = li.addChild("left_mid",
            ModelPartBuilder.create().uv(0, 256).cuboid(0.0f, -2.0f, -1.1f, 16.0f, 14.0f, 2.2f, dil),
            ModelTransform.of(13.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        lm.addChild("left_outer",
            ModelPartBuilder.create().uv(0, 512).cuboid(0.0f, -1.0f, -0.8f, 14.0f, 10.0f, 1.6f, dil),
            ModelTransform.of(15.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));

        ModelPartData rw = root.addChild("right_wing", ModelPartBuilder.create(), ModelTransform.of(-1.5f, 2.0f, 2.4f, 0f, 0f, 0f));
        ModelPartData ri = rw.addChild("right_inner",
            ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-14.0f, -3.0f, -1.4f, 14.0f, 12.0f, 2.8f, dil),
            ModelTransform.NONE);
        ModelPartData rm = ri.addChild("right_mid",
            ModelPartBuilder.create().uv(0, 256).mirrored().cuboid(-16.0f, -2.0f, -1.1f, 16.0f, 14.0f, 2.2f, dil),
            ModelTransform.of(-13.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        rm.addChild("right_outer",
            ModelPartBuilder.create().uv(0, 512).mirrored().cuboid(-14.0f, -1.0f, -0.8f, 14.0f, 10.0f, 1.6f, dil),
            ModelTransform.of(-15.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));

        return TexturedModelData.of(data, 1024, 1024);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float yaw, float pitch) {
        CosmeticConfig.State cfg = CosmeticConfig.get();
        float time = cfg.animationsEnabled ? state.age : 0f;
        boolean gliding = state.glidingTicks > 0;
        float moveSpeed = state.limbSwingAmplitude;

        for (CosmeticPalettes.Slot slot : CosmeticPalettes.Slot.values()) {
            String id = cfg.equipped.get(slot);
            CosmeticPalettes.ItemDef item = CosmeticPalettes.find(slot, id);
            if (item == null) continue;

            Identifier baseTex = TextureManager.getBaseTexture(item);
            if (baseTex == null) continue;

            RenderLayer baseLayer = RenderLayers.entityTranslucent(baseTex);
            Identifier glowTex = TextureManager.getGlowTexture(item);
            RenderLayer glowLayer = glowTex != null ? RenderLayers.entityTranslucent(glowTex) : null;

            matrices.push();
            if (slot == CosmeticPalettes.Slot.HEAD) {
                getContextModel().head.applyTransform(matrices);
            } else if (slot != CosmeticPalettes.Slot.PETS && slot != CosmeticPalettes.Slot.EFFECTS) {
                getContextModel().body.applyTransform(matrices);
            }

            enqueueItem3D(item, matrices, queue, baseLayer, glowLayer, light, OverlayTexture.DEFAULT_UV, time, gliding, moveSpeed);
            matrices.pop();
        }
    }

    public static void enqueueItem3D(CosmeticPalettes.ItemDef item, MatrixStack m, OrderedRenderCommandQueue queue,
                                     RenderLayer baseLayer, RenderLayer glowLayer, int light, int overlay,
                                     float time, boolean gliding, float moveSpeed) {
        if (item.slot() == CosmeticPalettes.Slot.WINGS) {
            float amp = gliding ? 0.72f : 0.34f + Math.min(0.25f, moveSpeed * 0.4f);
            float freq = gliding ? 0.32f : 0.14f;
            float flap = MathHelper.sin(time * freq) * amp;
            float waveMid = MathHelper.cos(time * freq - 0.6f) * 0.25f;
            float waveOuter = MathHelper.cos(time * freq - 1.2f) * 0.35f;

            LEFT_INNER.yaw = 0.42f + flap;
            LEFT_INNER.roll = -0.16f - flap * 0.35f;
            LEFT_MID.yaw = -0.34f + waveMid;
            LEFT_OUTER.yaw = -0.24f + waveOuter;

            RIGHT_INNER.yaw = -(0.42f + flap);
            RIGHT_INNER.roll = 0.16f + flap * 0.35f;
            RIGHT_MID.yaw = 0.34f - waveMid;
            RIGHT_OUTER.yaw = 0.24f - waveOuter;

            m.push();
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f));
            m.translate(0.0, -0.78, -0.16);
            float s = 0.0625f * (item.shapeVariant() == 2 ? 1.05f : 1.18f);
            m.scale(s, s, s);
            enqueuePart(WINGS_ROOT, m, queue, baseLayer, glowLayer, light, overlay);
            m.pop();
            return;
        }

        float s = 0.0625f;
        m.push();
        m.scale(s, s, s);

        switch (item.slot()) {
            case BACK -> {
                m.translate(0.0, 5.5, 3.6);
                if (item.shapeVariant() == 0) {
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(38f + MathHelper.sin(time * 0.08f) * 2f));
                    enqueuePart(BACK_BLADE, m, queue, baseLayer, glowLayer, light, overlay);
                } else if (item.shapeVariant() == 2) {
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(time * 0.04f));
                    enqueuePart(BACK_BLADE, m, queue, baseLayer, glowLayer, light, overlay);
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90f));
                    enqueuePart(BACK_BLADE, m, queue, baseLayer, glowLayer, light, overlay);
                } else {
                    m.translate(0.0, MathHelper.sin(time * 0.1f) * 0.25f, 0.0);
                    enqueuePart(BACK_PACK, m, queue, baseLayer, glowLayer, light, overlay);
                }
            }
            case CAPE -> {
                m.translate(0.0, 8.0, 2.4);
                float sway = 0.14f + Math.min(0.65f, moveSpeed * 0.55f) + MathHelper.sin(time * 0.1f) * 0.05f;
                m.multiply(RotationAxis.POSITIVE_X.rotation(sway));
                enqueuePart(CAPE_MESH, m, queue, baseLayer, glowLayer, light, overlay);
            }
            case HEAD -> {
                if (item.shapeVariant() == 1) {
                    m.translate(0.0, -9.8 + MathHelper.sin(time * 0.1f) * 0.35f, 0.0);
                    m.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.05f));
                    enqueuePart(HEAD_CROWN, m, queue, baseLayer, glowLayer, light, overlay);
                } else if (item.shapeVariant() == 2) {
                    for (int side : new int[]{-1, 1}) {
                        m.push();
                        m.translate(side * 4.2, -9.2, -1.0);
                        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 22f));
                        enqueuePart(HEAD_HORN, m, queue, baseLayer, glowLayer, light, overlay);
                        m.pop();
                    }
                } else {
                    m.translate(0.0, -8.5, 0.0);
                    enqueuePart(HEAD_CROWN, m, queue, baseLayer, glowLayer, light, overlay);
                }
            }
            case NECK -> {
                m.translate(0.0, 0.6, 0.0);
                enqueuePart(NECK_RING, m, queue, baseLayer, glowLayer, light, overlay);
                m.translate(0.0, 1.5, -4.6);
                m.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin(time * 0.08f) * 0.2f));
                enqueuePart(NECK_GEM, m, queue, baseLayer, glowLayer, light, overlay);
            }
            case BELT -> {
                m.translate(0.0, 11.2, 0.0);
                enqueuePart(BELT_BAND, m, queue, baseLayer, glowLayer, light, overlay);
                m.translate(5.2, 1.5, 0.0);
                m.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin(time * 0.12f) * 0.12f));
                enqueuePart(BELT_SIDE, m, queue, baseLayer, glowLayer, light, overlay);
            }
            case PETS -> {
                double orbit = time * 0.06;
                m.translate(Math.cos(orbit) * 14.0, -8.0 + MathHelper.sin(time * 0.14f) * 2.0, Math.sin(orbit) * 14.0);
                m.multiply(RotationAxis.POSITIVE_Y.rotation((float) -orbit));
                enqueuePart(PET_BODY, m, queue, baseLayer, glowLayer, light, overlay);
                for (int side : new int[]{-1, 1}) {
                    m.push();
                    m.translate(side * 4.5, -1.0, 0.0);
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(side * MathHelper.sin(time * 0.35f) * 0.6f));
                    enqueuePart(PET_WING, m, queue, baseLayer, glowLayer, light, overlay);
                    m.pop();
                }
            }
            case EFFECTS -> {
                for (int i = 0; i < 6; i++) {
                    double a = time * 0.08 + i * (Math.PI / 3.0);
                    float yOff = 2.0f + (float) Math.sin(time * 0.12 + i) * 6.0f;
                    m.push();
                    m.translate(Math.cos(a) * 11.5, yOff, Math.sin(a) * 11.5);
                    m.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.15f + i));
                    m.multiply(RotationAxis.POSITIVE_X.rotation(time * 0.12f));
                    enqueuePart(EFFECT_SHARD, m, queue, baseLayer, glowLayer, light, overlay);
                    m.pop();
                }
            }
            case WINGS -> {
            }
        }
        m.pop();
    }

    private static void enqueuePart(ModelPart part, MatrixStack m, OrderedRenderCommandQueue queue,
                                    RenderLayer baseLayer, RenderLayer glowLayer, int light, int overlay) {
        queue.submitModelPart(part, m, baseLayer, light, overlay, null);
        if (glowLayer != null) {
            queue.submitModelPart(part, m, glowLayer, 0xF000F0, overlay, null);
        }
    }
}
