package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.NametagModule;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

	@Redirect(method = "renderLabelIfPresent", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
	private void confu$scaleTag(MatrixStack matrices, float x, float y, float z) {
		float scale = ConfuClient.get().modules().get(NametagModule.class).scale();
		matrices.scale(x * scale, y * scale, z * scale);
	}

	@ModifyArg(method = "renderLabelIfPresent", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/font/TextRenderer;draw(Lnet/minecraft/text/Text;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/font/TextRenderer$TextLayerType;II)I"),
			index = 8)
	private int confu$tagBackground(int background) {
		return ConfuClient.get().modules().get(NametagModule.class).background() ? background : 0;
	}
}
