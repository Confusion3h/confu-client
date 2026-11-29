package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import me.eldodebug.confu.module.impl.mobends.MoBendsRender;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayerArmor;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** Mo' Bends (1.8.9 LayerBendsPlayerArmor): armor, trims and glint are drawn with the bending armor model. */
@Mixin(ArmorFeatureRenderer.class)
public abstract class MoBendsArmorMixin {

	@Shadow @Final
	private BipedEntityModel<?> innerModel;

	@Redirect(method = {"renderArmorParts", "renderTrim", "renderGlint"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/BipedEntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V"))
	private void confu$mobendsArmor(BipedEntityModel<?> model, MatrixStack matrices, VertexConsumer consumer, int light, int overlay,
			float r, float g, float b, float a) {
		int id = MoBendsRender.currentEntityId();
		if (id < 0) {
			model.render(matrices, consumer, light, overlay, r, g, b, a);
			return;
		}
		ModelBendsPlayerArmor armor = MoBendsRender.armorModel(model == innerModel);
		armor.copyVisibility(model);
		armor.sync(id);
		armor.render(matrices, consumer, light, overlay, r, g, b, a);
	}
}
