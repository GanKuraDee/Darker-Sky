package com.deeply.ds.mixin;

import com.deeply.ds.DarkerSky;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 大気フォグ色およびフレームバッファクリア色を暗くします。
 *
 * <p>{@code setupClearColor(float)} が算出する {@code fogRed / fogGreen / fogBlue} は、
 * フレームバッファのクリア色（＝地平線に見える明るい帯）と、後続の {@code setupFog} で
 * 設定される OpenGL フォグ色の<b>両方</b>の元になります。末尾で RGB を DARKNESS 倍し
 * {@code GlStateManager.clearColor} を更新すれば、その両方が同時に暗くなります。</p>
 *
 * <p>水中・溶岩やネザー・エンドのフォグには影響させないよう、
 * オーバーワールド（{@code dimension.isNatural()}）かつ大気中のときだけ適用します。</p>
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow
	private Minecraft minecraft;
	@Shadow
	private float fogRed;
	@Shadow
	private float fogGreen;
	@Shadow
	private float fogBlue;

	@Inject(method = "setupClearColor(F)V", at = @At("TAIL"))
	private void darkerSky$darkenFogColor(float tickDelta, CallbackInfo ci) {
		float d = DarkerSky.getDarkness();
		if (d >= 1.0F) {
			return;
		}
		if (this.minecraft.world == null || !this.minecraft.world.dimension.isNatural()) {
			return;
		}
		Material material = Camera.getBlockInside(this.minecraft.world, this.minecraft.getCamera(), tickDelta).getMaterial();
		if (material == Material.WATER || material == Material.LAVA) {
			return;
		}
		this.fogRed *= d;
		this.fogGreen *= d;
		this.fogBlue *= d;
		GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
	}
}
