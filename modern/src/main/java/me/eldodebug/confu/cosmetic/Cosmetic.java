package me.eldodebug.confu.cosmetic;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

interface Cosmetic {
    boolean appliesTo(AbstractClientPlayerEntity player);

    void render(AbstractClientPlayerEntity player, PlayerEntityModel<AbstractClientPlayerEntity> model,
                MatrixStack matrices, VertexConsumerProvider vertices, int light, float age);
}
