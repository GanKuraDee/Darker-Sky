package com.deeply.ds.gui;

import com.deeply.ds.DarkerSky;
import com.deeply.ds.DarkerSkyConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;

import org.lwjgl.input.Keyboard;

/**
 * {@code /darkersky} で開く設定画面。スライダーで空の明るさを調整します。
 * スライダーを動かすと即座に空へ反映され、画面が閉じるときに変更があれば設定ファイルへ保存します。
 */
public class DarkerSkyScreen extends Screen {
	private static final int ID_SLIDER = 0;
	private static final int ID_RESET = 1;
	private static final int ID_DONE = 2;

	/** 閉じたときに戻る画面（Mod Menu の一覧など）。null ならゲームへ戻る。 */
	private final Screen parent;
	private String title;
	private DarknessSlider slider;
	private ButtonWidget resetButton;

	public DarkerSkyScreen(Screen parent) {
		this.parent = parent;
	}

	@Override
	public void init() {
		this.title = DarkerSkyText.title();
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		this.buttons.clear();
		this.slider = new DarknessSlider(ID_SLIDER, centerX - 100, centerY - 20, 200, 20, this::updateResetButtonState);
		this.resetButton = new ButtonWidget(ID_RESET, centerX - 100, centerY + 10, 98, 20, I18n.translate("controls.reset"));
		ButtonWidget doneButton = new ButtonWidget(ID_DONE, centerX + 2, centerY + 10, 98, 20, I18n.translate("gui.done"));

		this.buttons.add(this.slider);
		this.buttons.add(this.resetButton);
		this.buttons.add(doneButton);

		this.updateResetButtonState();
	}

	private void updateResetButtonState() {
		if (this.resetButton != null) {
			this.resetButton.active = Math.abs(DarkerSky.getDarkness() - DarkerSky.DEFAULT_DARKNESS) >= 0.0001F;
		}
	}

	@Override
	protected void buttonClicked(ButtonWidget button) {
		if (!button.active) {
			return;
		}
		if (button.id == ID_RESET) {
			this.slider.resetToDefault();
		} else if (button.id == ID_DONE) {
			this.minecraft.openScreen(this.parent);
		}
	}

	@Override
	protected void keyPressed(char chr, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			this.minecraft.openScreen(this.parent);
			return;
		}
		if (this.slider != null && (key == Keyboard.KEY_LEFT || key == Keyboard.KEY_RIGHT)) {
			int step = Screen.isShiftDown() ? 5 : 1;
			this.slider.nudge(key == Keyboard.KEY_LEFT ? -step : step);
			return;
		}
		super.keyPressed(chr, key);
	}

	@Override
	public void render(int mouseX, int mouseY, float tickDelta) {
		// ワールド内では背景を描かず、空の明るさ変化をそのまま確認できるようにする。
		// タイトル画面等 (world == null) では通常どおりメニュー背景を描画する。
		if (this.minecraft.world == null) {
			this.renderBackground();
		}
		this.drawCenteredString(this.textRenderer, this.title, this.width / 2, this.height / 2 - 44, 0xFFFFFF);
		super.render(mouseX, mouseY, tickDelta);
	}

	@Override
	public void removed() {
		// 完了・ESC 以外（死亡や切断等）で閉じた場合でも変更を失わないよう removed() で保存する。
		DarkerSkyConfig.saveIfChanged();
		super.removed();
	}

	/** 空の明るさ (0%〜100% = {@link DarkerSky#getDarkness()} の 0.0〜1.0) を調整するスライダー。 */
	private static final class DarknessSlider extends ButtonWidget {
		private final Runnable onChange;
		private float value;
		private boolean dragging;

		DarknessSlider(int id, int x, int y, int width, int height, Runnable onChange) {
			super(id, x, y, width, height, "");
			this.onChange = onChange;
			this.value = DarkerSky.getDarkness();
			this.updateMessage();
		}

		void resetToDefault() {
			this.value = DarkerSky.DEFAULT_DARKNESS;
			DarkerSky.setDarkness(DarkerSky.DEFAULT_DARKNESS);
			this.updateMessage();
			this.onChange.run();
		}

		void nudge(int deltaPercent) {
			int currentPercent = Math.round(this.value * 100.0F);
			int nextPercent = Math.max(0, Math.min(100, currentPercent + deltaPercent));
			this.applyNormalizedValue(nextPercent / 100.0F);
		}

		private void updateFromMouse(int mouseX) {
			float normalized = MathHelper.clamp((float) (mouseX - (this.x + 4)) / (float) (this.width - 8), 0.0F, 1.0F);
			this.applyNormalizedValue(normalized);
		}

		private void applyNormalizedValue(float normalized) {
			this.value = normalized;
			// 表示パーセントと保存値が一致するよう 1% 刻みに丸めて即座に空へ反映
			float brightness = Math.round(normalized * 100.0F) / 100.0F;
			DarkerSky.setDarkness(brightness);
			this.updateMessage();
			this.onChange.run();
		}

		private void updateMessage() {
			int percent = Math.round(this.value * 100.0F);
			this.message = DarkerSkyText.brightness(percent + "%");
		}

		@Override
		protected int getYImage(boolean hovered) {
			return 0;
		}

		@Override
		protected void renderBackground(Minecraft minecraft, int mouseX, int mouseY) {
			if (!this.visible) {
				return;
			}
			if (this.dragging) {
				this.updateFromMouse(mouseX);
			}
			minecraft.getTextureManager().bind(WIDGETS_LOCATION);
			GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
			int knobX = this.x + (int) (this.value * (float) (this.width - 8));
			this.drawTexture(knobX, this.y, 0, 66, 4, 20);
			this.drawTexture(knobX + 4, this.y, 196, 66, 4, 20);
		}

		@Override
		public boolean mouseClicked(Minecraft minecraft, int mouseX, int mouseY) {
			if (super.mouseClicked(minecraft, mouseX, mouseY)) {
				this.updateFromMouse(mouseX);
				this.dragging = true;
				return true;
			}
			return false;
		}

		@Override
		public void mouseReleased(int mouseX, int mouseY) {
			if (this.dragging) {
				this.dragging = false;
				super.playClickSound(Minecraft.getInstance().getSoundManager());
			}
		}

		@Override
		public void playClickSound(net.minecraft.client.sound.system.SoundManager soundManager) {
			// 押下時ではなくリリース時に音を鳴らす（バニラと同じ挙動）
		}
	}
}
