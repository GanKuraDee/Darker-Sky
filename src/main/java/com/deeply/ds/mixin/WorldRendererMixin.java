package com.deeply.ds.mixin;

import com.deeply.ds.DarkerSky;

import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 空ドームの色を暗くします。
 *
 * <p>{@code WorldRenderer#renderSky(float, int)} 内の {@code getSkyColor} は
 * オーバーワールド（{@code dimension.isNatural()}）の空ドーム描画時にのみ呼ばれるため、
 * 戻り値の RGB を DARKNESS 倍することで天頂側を暗くします。地平線側はフォグ色
 * ({@link GameRendererMixin}) が同じ係数で暗くなるため、全体が均一になります。</p>
 */
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
	@Redirect(
		method = "renderSky(FI)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/world/ClientWorld;getSkyColor(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/math/Vec3d;"
		)
	)
	private Vec3d darkerSky$darkenSkyColor(ClientWorld world, Entity camera, float tickDelta) {
		return DarkerSky.darken(world.getSkyColor(camera, tickDelta));
	}
}
