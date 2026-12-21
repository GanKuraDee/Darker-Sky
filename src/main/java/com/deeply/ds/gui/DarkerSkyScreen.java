package com.deeply.ds.gui;

import com.deeply.ds.DarkerSky;
import com.deeply.ds.DarkerSkyConfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * {@code /darkersky} で開く設定画面。スライダーで空の明るさを調整します。
 * スライダーを動かすと即座に空へ反映され、画面が閉じるときに変更があれば設定ファイルへ保存します。
 */
public class DarkerSkyScreen extends Screen {
	/** 閉じたときに戻る画面（Mod Menu の一覧など）。null ならゲームへ戻る。 */
	private final Screen parent;
	private DarknessSlider slider;
	private Button resetButton;

	public DarkerSkyScreen(Screen parent) {
		// 言語の切り替えに追従できるよう、文言は画面を開くたびに組み立てる。
		super(DarkerSkyText.title());
		this.parent = parent;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		int titleWidth = this.font.width(this.title);
		this.addRenderableWidget(new StringWidget(centerX - titleWidth / 2, centerY - 50, titleWidth, 20, this.title, this.font));

		this.slider = this.addRenderableWidget(
			new DarknessSlider(centerX - 100, centerY - 20, 200, 20, this::updateResetButtonState));

		this.resetButton = this.addRenderableWidget(
			Button.builder(Component.translatable("controls.reset"), button -> this.slider.resetToDefault())
				.bounds(centerX - 100, centerY + 10, 98, 20)
				.build());

		this.addRenderableWidget(
			Button.builder(Component.translatable("gui.done"), button -> this.onClose())
				.bounds(centerX + 2, centerY + 10, 98, 20)
				.build());

		this.updateResetButtonState();
	}

	private void updateResetButtonState() {
		if (this.resetButton != null) {
			this.resetButton.active = Math.abs(DarkerSky.getDarkness() - DarkerSky.DEFAULT_DARKNESS) >= 0.0001F;
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		// ワールド内では背景ブラーや暗幕を描かず、空の明るさ変化をそのまま確認できるようにする。
		// タイトル画面等 (level == null) では通常どおりメニュー背景を描画する。
		if (this.minecraft.level == null) {
			super.extractBackground(graphics, mouseX, mouseY, a);
		}
	}

	@Override
	public void onClose() {
		// parent が null ならゲームへ、非 null なら元の画面(Mod Menu 一覧など)へ戻る。
		// 26.1.x では画面切替は Minecraft#setScreen。setScreenAndShow の強制描画を避けて
		// 黒い画面のちらつきを防ぐ。
		this.minecraft.setScreen(this.parent);
	}

	@Override
	public void removed() {
		// onClose 以外（死亡や切断等）で閉じた場合でも変更を失わないよう removed() で保存する。
		DarkerSkyConfig.saveIfChanged();
		super.removed();
	}

	/** 空の明るさ (0%〜100% = {@link DarkerSky#getDarkness()} の 0.0〜1.0) を調整するスライダー。 */
	private static final class DarknessSlider extends AbstractSliderButton {
		private final Runnable onChange;

		DarknessSlider(int x, int y, int width, int height, Runnable onChange) {
			super(x, y, width, height, Component.empty(), DarkerSky.getDarkness());
			this.onChange = onChange;
			this.updateMessage();
		}

		void resetToDefault() {
			this.value = DarkerSky.DEFAULT_DARKNESS;
			DarkerSky.setDarkness(DarkerSky.DEFAULT_DARKNESS);
			this.updateMessage();
			this.onChange.run();
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			if (this.canChangeValue) {
				boolean left = event.isLeft();
				boolean right = event.isRight();
				if (left || right) {
					int step = event.hasShiftDown() ? 5 : 1;
					int currentPercent = Math.round((float) this.value * 100.0F);
					int nextPercent = Math.max(0, Math.min(100, currentPercent + (left ? -step : step)));
					this.setValue(nextPercent / 100.0);
					return true;
				}
			}
			return super.keyPressed(event);
		}

		@Override
		protected void updateMessage() {
			int percent = Math.round((float) this.value * 100.0F);
			this.setMessage(DarkerSkyText.brightness(percent + "%"));
		}

		@Override
		protected void applyValue() {
			// 表示パーセントと保存値が一致するよう 1% 刻みに丸めて即座に空へ反映
			float brightness = Math.round((float) this.value * 100.0F) / 100.0F;
			DarkerSky.setDarkness(brightness);
			this.onChange.run();
		}
	}
}
