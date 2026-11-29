package me.eldodebug.confu.cosmetic;

import me.eldodebug.confu.special.Carpyy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

final class CarpyyCrown implements Cosmetic {

    private static final float PIXEL = 1 / 16f;
    private static final double TAU = 2 * Math.PI;
    private static final int[] GEM_COLORS = {0xFF557E, 0x5FE9EF, 0xAF88FF, 0x76F59C};
    private static final RenderLayer EMISSIVE = RenderLayer.getEntityTranslucentEmissive(
            new Identifier("confu", "textures/cosmetic/carpyy_crown.png"));

    private final ModelPart band = bake(ModelPartBuilder.create().uv(0, 0)
            .cuboid(-4, -3, -5, 9, 2, 1)
            .cuboid(-2, -4, -5, 4, 1, 1)
            .cuboid(-1, -6, -5, 2, 2, 1)
            .cuboid(4, -4, -5, 1, 1, 1));
    private final ModelPart rim = bake(ModelPartBuilder.create().uv(0, 0).cuboid(-4, -1, -5, 9, 1, 1));
    private final ModelPart gem = bake(ModelPartBuilder.create().uv(0, 0).cuboid(-1, -1, -0.5f, 2, 2, 1));
    private final ModelPart sparkle = bake(ModelPartBuilder.create().uv(0, 0)
            .cuboid(-0.5f, -1.5f, -0.5f, 1, 3, 1)
            .cuboid(-1.5f, -0.5f, -0.5f, 1, 1, 1)
            .cuboid(0.5f, -0.5f, -0.5f, 1, 1, 1));

    private static ModelPart bake(ModelPartBuilder builder) {
        ModelData data = new ModelData();
        data.getRoot().addChild("geometry", builder, ModelTransform.NONE);
        return TexturedModelData.of(data, 32, 8).createModel().getChild("geometry");
    }

    @Override
    public boolean appliesTo(AbstractClientPlayerEntity player) {
        return Carpyy.isUuid(player.getUuid())
                && (player != MinecraftClient.getInstance().player || Carpyy.verifiedLocal());
    }

    @Override
    public void render(AbstractClientPlayerEntity player, PlayerEntityModel<AbstractClientPlayerEntity> model,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light, float age) {
        ModelPart head = model.head;
        VertexConsumer buffer = vertices.getBuffer(EMISSIVE);
        matrices.push();
        matrices.translate(head.pivotX * PIXEL, head.pivotY * PIXEL - 0.70 + 0.045 * Math.sin(age * TAU / 56),
                head.pivotZ * PIXEL);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 2 % 360));
        for (int side = 0; side < GEM_COLORS.length; side++) {
            draw(band, matrices, buffer, 0xFFD166, 1, 1);
            draw(rim, matrices, buffer, 0xC88124, 1, 1);

            matrices.push();
            matrices.translate(0, -3.2 * PIXEL, -5.15 * PIXEL);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45));
            float pulse = 0.78f + 0.22f * (float) Math.sin(age * TAU / 42 + side * 1.5);
            draw(gem, matrices, buffer, GEM_COLORS[side], pulse, 1);
            matrices.pop();

            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
        }
        renderSparkles(matrices, buffer, age);
        matrices.pop();
    }

    // Render-only particles follow the crown and never add anything to the world's particle manager.
    private void renderSparkles(MatrixStack matrices, VertexConsumer buffer, float age) {
        for (int i = 0; i < 3; i++) {
            float life = (age + i * 29) % 94 / 34;
            if (life <= 0 || life >= 1) {
                continue;
            }
            double angle = i * TAU / 3 + life * 1.8;
            float glow = (float) Math.sin(life * Math.PI);
            matrices.push();
            matrices.translate(Math.cos(angle) * 0.44, -0.06 - life * 0.35, Math.sin(angle) * 0.44);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float) angle));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25));
            float size = 0.42f * glow;
            matrices.scale(size, size, size);
            draw(sparkle, matrices, buffer, 0xFFF0BC, 1, glow);
            matrices.pop();
        }
    }

    private static void draw(ModelPart part, MatrixStack matrices, VertexConsumer buffer, int rgb,
                             float brightness, float alpha) {
        float channel = brightness / 255f;
        part.render(matrices, buffer, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV,
                ((rgb >> 16) & 255) * channel, ((rgb >> 8) & 255) * channel, (rgb & 255) * channel, alpha);
    }
}
