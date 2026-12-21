package com.deeply.ds.mixin;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code /darkersky} をクライアント側のコマンド辞書に登録し、チャットの
 * コマンド予測候補・シンタックスハイライトに表示されるようにします。
 *
 * <p>26.4 以降ではコマンドツリー受信処理 ({@code handleCommands}) が
 * {@link ClientCommonPacketListenerImpl} へ移動し、{@link SuggestionBox} に保持されます。
 * コマンド辞書が再構築されるたびに末尾でこのノードを追加します。ノードはあくまで表示用で、
 * 実行は {@link ChatScreenMixin} が横取りして設定画面を開くため、サーバーへは送信されません。</p>
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public class ClientCommonPacketListenerMixin {
	@Shadow
	protected SuggestionBox commandSuggestions;

	@SuppressWarnings("unchecked")
	@Inject(method = "handleCommands", at = @At("TAIL"))
	private void darkerSky$registerCommandSuggestion(ClientboundCommandsPacket packet, CallbackInfo ci) {
		((CommandBoxAccessor<SuggestionContext>) (Object) this.commandSuggestions)
			.darkerSky$getDispatcher()
			.register(LiteralArgumentBuilder.<SuggestionContext>literal("darkersky")
				.executes(context -> 0));
	}
}
