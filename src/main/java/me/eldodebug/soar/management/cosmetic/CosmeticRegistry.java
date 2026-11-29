package me.eldodebug.soar.management.cosmetic;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;

/**
 * Adds one cosmetic layer to each player renderer. Implement Cosmetic and add an instance to
 * cosmetics to render another attachment. The registry filters invisible players and leaves capes
 * to their own layers.
 */
public final class CosmeticRegistry implements LayerRenderer<AbstractClientPlayer> {

    private final List<Cosmetic> cosmetics = Collections.singletonList(new CarpyyCrown());
    private final RenderPlayer renderer;

    public CosmeticRegistry(RenderPlayer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                              float partialTicks, float age, float headYaw, float headPitch, float scale) {
        if (player.isInvisible()) {
            return;
        }
        for (Cosmetic cosmetic : cosmetics) {
            if (cosmetic.appliesTo(player)) {
                cosmetic.render(player, renderer, age, scale);
            }
        }
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
