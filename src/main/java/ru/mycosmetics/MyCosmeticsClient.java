package ru.mycosmetics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;

public class MyCosmeticsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TextureManager.initFolders();
        CosmeticConfig.load();

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CosmeticFeatureRenderer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            String trail = CosmeticConfig.INSTANCE.trailType;
            if ("NONE".equals(trail)) return;

            if (client.player.getVelocity().horizontalLengthSquared() > 0.002) {
                SimpleParticleType type = switch (trail) {
                    case "HEART" -> ParticleTypes.HEART;
                    case "FLAME" -> ParticleTypes.FLAME;
                    case "SNOWFLAKE" -> ParticleTypes.SNOWFLAKE;
                    case "PORTAL" -> ParticleTypes.PORTAL;
                    default -> null;
                };
                if (type != null) {
                    client.world.addParticleClient(
                            type,
                            client.player.getX() + (Math.random() - 0.5) * 0.4,
                            client.player.getY() + 0.15,
                            client.player.getZ() + (Math.random() - 0.5) * 0.4,
                            0.0, 0.02, 0.0
                    );
                }
            }
        });
    }
}
