package com.deeply.ds.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.Language;

/**
 * 設定画面の文言を組み立てます。
 *
 * <p>OSL (Ornithe Standard Libraries) を必須にしていないため、Mod 内の {@code .lang}
 * ファイルが読み込まれていない環境でも生の翻訳キーが出ないよう、
 * {@link I18n#translate} で翻訳が見つからない場合は英語/日本語の組み込み文言へフォールバックします。</p>
 */
public final class DarkerSkyText {
	private static final String KEY_TITLE = "darker-sky.title";
	private static final String KEY_BRIGHTNESS = "darker-sky.options.brightness";

	private DarkerSkyText() {
	}

	/** 画面タイトル。 */
	public static String title() {
		return of(KEY_TITLE, "Darker Sky", "Darker Sky");
	}

	/** スライダーのラベル。{@code value} は "50%" のような表示用の文字列。 */
	public static String brightness(String value) {
		return of(KEY_BRIGHTNESS, "Sky Brightness: " + value, "空の明るさ: " + value, value);
	}

	private static String of(String key, String en, String ja, Object... args) {
		String translated = I18n.translate(key, args);
		if (translated != null && !translated.equals(key)) {
			return translated;
		}
		return isJapanese() ? ja : en;
	}

	/** 現在選択中の言語が日本語か。ゲーム起動直後など判定できない場合は英語扱い。 */
	private static boolean isJapanese() {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.getLanguageManager() == null) {
			return false;
		}
		Language lang = client.getLanguageManager().getLanguage();
		if (lang == null) {
			return false;
		}
		String code = lang.getCode();
		return code != null && code.toLowerCase(java.util.Locale.ROOT).startsWith("ja");
	}
}
