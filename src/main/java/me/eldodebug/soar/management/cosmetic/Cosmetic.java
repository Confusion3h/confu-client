package me.eldodebug.soar.management.cosmetic;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;

interface Cosmetic {
    boolean appliesTo(AbstractClientPlayer player);

    void render(AbstractClientPlayer player, RenderPlayer renderer, float age, float modelScale);
}
