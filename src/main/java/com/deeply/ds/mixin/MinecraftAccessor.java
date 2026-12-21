package com.deeply.ds.mixin;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Queue;
import java.util.concurrent.FutureTask;

/**
 * {@link Minecraft} の次フレーム実行キュー ({@code tasks}) へアクセスするための Accessor です。
 *
 * <p>1.8.9 の {@code Minecraft#executeTask} はメインスレッドから呼ばれるとキューへ積まずに
 * 即座に同期実行するため、チャット画面が閉じるのを待ってから設定画面を開く用途では
 * {@code tasks} キューへ直接積む必要があります。</p>
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
	@Accessor("tasks")
	Queue<FutureTask<?>> darkerSky$getTasks();
}
