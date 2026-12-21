package com.deeply.ds.mixin;

import com.deeply.ds.gui.DarkerSkyScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;
import java.util.concurrent.FutureTask;

/**
 * チャットで {@code /darkersky} と入力されたら設定画面を開き、サーバーへは送信しません。
 *
 * <p>OSL を使わないクライアントコマンド実装です。{@code sendChatMessage(String, boolean)} の
 * {@code sendChat} 呼び出し直前でキャンセルすることで、チャット履歴には残しつつ
 * サーバーへの送信と「未知のコマンド」エラーを防ぎます。チャット画面自体は呼び出し元
 * ({@code ChatScreen#keyPressed}) が直後に {@code openScreen(null)} で閉じるため、
 * {@code Minecraft#tasks} キューへ積んで次フレームで設定画面を開きます。</p>
 */
@Mixin(Screen.class)
public class ScreenMixin {
	@Shadow
	protected Minecraft minecraft;

	@Inject(
		method = "sendChatMessage(Ljava/lang/String;Z)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;sendChat(Ljava/lang/String;)V"
		),
		cancellable = true
	)
	private void darkerSky$openSettings(String message, boolean addToChat, CallbackInfo ci) {
		if (message != null && message.trim().equalsIgnoreCase("/darkersky")) {
			Minecraft client = this.minecraft;
			Queue<FutureTask<?>> tasks = ((MinecraftAccessor) client).darkerSky$getTasks();
			synchronized (tasks) {
				tasks.add(new FutureTask<>(() -> client.openScreen(new DarkerSkyScreen(null)), null));
			}
			ci.cancel();
		}
	}
}
