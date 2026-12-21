package com.deeply.ds;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.util.math.Vec3d;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Darker Sky (Ornithe 1.8.9) はクライアント専用の見た目 Mod です。
 *
 * <p>空の描画色を Java 側 (Mixin) で暗くします。暗さ係数 {@link #getDarkness()} は
 * 設定ファイル・設定画面 (<code>/darkersky</code>) から実行時に変更でき、
 * Mixin が毎フレームこの値を参照するため即座に反映されます。</p>
 *
 * <ul>
 *   <li>{@code WorldRenderer#renderSky(float, int)} … 空ドームの色</li>
 *   <li>{@code GameRenderer#setupClearColor(float)} … 大気フォグ色（= 地平線帯のクリア色）</li>
 * </ul>
 *
 * <p>{@code /darkersky} コマンドは OSL を使わず、
 * {@code ScreenMixin} がチャット送信を横取りして設定画面を開きます。</p>
 */
public class DarkerSky implements ClientModInitializer {
	public static final String MOD_ID = "darker-sky";

	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	/** 設定が無い場合の初期値。1.0=バニラ / 0.5=明るさ半分 / 0.0=真っ暗。 */
	public static final float DEFAULT_DARKNESS = 0.5F;

	/** 現在の空の明るさ係数 (0.0〜1.0)。設定画面・config から変更される。 */
	private static volatile float darkness = DEFAULT_DARKNESS;

	public static float getDarkness() {
		return darkness;
	}

	/** 明るさ係数を 0.0〜1.0 にクランプして設定します。NaN や無限大は無視します。 */
	public static void setDarkness(float value) {
		if (!Float.isFinite(value)) {
			return;
		}
		darkness = Math.max(0.0F, Math.min(1.0F, value));
	}

	@Override
	public void onInitializeClient() {
		DarkerSkyConfig.load();
		LOGGER.info("[Darker Sky] Loaded. Type /darkersky in chat to open the settings screen. Current brightness = {}", darkness);
	}

	/**
	 * RGB ベクトルを現在の {@link #getDarkness()} 倍した新しい {@link Vec3d} を返します。
	 * バニラと同じ明るさ ({@code 1.0F}) のときはそのまま返します。
	 */
	public static Vec3d darken(Vec3d color) {
		float d = darkness;
		if (d >= 1.0F) {
			return color;
		}
		return new Vec3d(color.x * d, color.y * d, color.z * d);
	}
}
