package me.eldodebug.soar.management.cosmetic;

import me.eldodebug.soar.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.soar.special.Carpyy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

final class CarpyyCrown implements Cosmetic {

    private static final double TAU = 2 * Math.PI;
    private static final int[] GEM_COLORS = {0xFF557E, 0x5FE9EF, 0xAF88FF, 0x76F59C};
    private static final ResourceLocation TEXTURE = new ResourceLocation("soar/cosmetics/carpyy_crown.png");

    private final ModelBase model = new ModelBase() {};
    private final ModelRenderer band = part()
            .addBox(-4, -3, -5, 9, 2, 1)
            .addBox(-2, -4, -5, 4, 1, 1)
            .addBox(-1, -6, -5, 2, 2, 1)
            .addBox(4, -4, -5, 1, 1, 1);
    private final ModelRenderer rim = part().addBox(-4, -1, -5, 9, 1, 1);
    private final ModelRenderer gem = part().addBox(-1, -1, -0.5f, 2, 2, 1);
    private final ModelRenderer sparkle = part()
            .addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1)
            .addBox(-1.5f, -0.5f, -0.5f, 1, 1, 1)
            .addBox(0.5f, -0.5f, -0.5f, 1, 1, 1);

    private ModelRenderer part() {
        return new ModelRenderer(model, 0, 0).setTextureSize(32, 8);
    }

    @Override
    public boolean appliesTo(AbstractClientPlayer player) {
        return Carpyy.isUuid(player.getUniqueID())
                && (player != Minecraft.getMinecraft().thePlayer || Carpyy.verifiedLocal());
    }

    @Override
    public void render(AbstractClientPlayer player, RenderPlayer renderer, float age, float modelScale) {
        ModelPlayer playerModel = renderer.getMainModel();
        ModelRenderer head = playerModel.bipedHead;
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlStateManager.pushMatrix();
        // Keep raw lighting, color and the lightmap coordinates inside the attribute stack.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
        try {
            renderer.bindTexture(TEXTURE);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_BLEND);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            if (playerModel instanceof ModelBendsPlayer) {
                // Mo' Bends parents the head to the animated torso.
                playerModel.bipedBody.postRender(modelScale);
            }
            GlStateManager.translate(head.rotationPointX * modelScale,
                    head.rotationPointY * modelScale - 0.70 + 0.045 * Math.sin(age * TAU / 56),
                    head.rotationPointZ * modelScale);
            GlStateManager.rotate(age * 2 % 360, 0, 1, 0);
            for (int side = 0; side < GEM_COLORS.length; side++) {
                draw(band, 0xFFD166, 1, modelScale);
                draw(rim, 0xC88124, 1, modelScale);

                GlStateManager.pushMatrix();
                GlStateManager.translate(0, -3.2f * modelScale, -5.15f * modelScale);
                GlStateManager.rotate(45, 0, 0, 1);
                float pulse = 0.78f + 0.22f * (float) Math.sin(age * TAU / 42 + side * 1.5);
                draw(gem, GEM_COLORS[side], pulse, modelScale);
                GlStateManager.popMatrix();

                GlStateManager.rotate(90, 0, 1, 0);
            }
            renderSparkles(age, modelScale);
        } finally {
            GlStateManager.bindTexture(previousTexture);
            GL11.glPopAttrib();
            GlStateManager.popMatrix();
        }
    }

    // Render-only particles follow the crown and never add anything to the world's particle manager.
    private void renderSparkles(float age, float modelScale) {
        for (int i = 0; i < 3; i++) {
            float life = (age + i * 29) % 94 / 34;
            if (life <= 0 || life >= 1) {
                continue;
            }
            double angle = i * TAU / 3 + life * 1.8;
            float glow = (float) Math.sin(life * Math.PI);
            GlStateManager.pushMatrix();
            GlStateManager.translate(Math.cos(angle) * 0.44, -0.06 - life * 0.35, Math.sin(angle) * 0.44);
            GlStateManager.rotate((float) Math.toDegrees(angle), 0, 1, 0);
            GlStateManager.rotate(25, 0, 0, 1);
            float size = 0.42f * glow;
            GlStateManager.scale(size, size, size);
            draw(sparkle, 0xFFF0BC, glow, modelScale);
            GlStateManager.popMatrix();
        }
    }

    private static void draw(ModelRenderer part, int rgb, float brightness, float modelScale) {
        float channel = brightness / 255f;
        GL11.glColor4f(((rgb >> 16) & 255) * channel, ((rgb >> 8) & 255) * channel, (rgb & 255) * channel, 1);
        part.render(modelScale);
    }
}
