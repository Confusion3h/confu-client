package me.eldodebug.confu.cosmetic;

import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Adds one cosmetic feature to each player renderer. Implement Cosmetic and add it to COSMETICS
 * to render another attachment. The registry filters invisible players and leaves capes to their own features.
 */
public final class CosmeticRegistry {

    private static final List<Cosmetic> COSMETICS = List.of(new CarpyyCrown());

    private CosmeticRegistry() {}

    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new CosmeticFeature(playerRenderer));
            }
        });
    }

    private static final class CosmeticFeature
            extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

        private CosmeticFeature(PlayerEntityRenderer renderer) {
            super(renderer);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light,
                           AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                           float tickDelta, float age, float headYaw, float headPitch) {
            if (player.isInvisible()) {
                return;
            }
            for (Cosmetic cosmetic : COSMETICS) {
                if (cosmetic.appliesTo(player)) {
                    cosmetic.render(player, getContextModel(), matrices, vertices, light, age);
                }
            }
        }
    }
}
