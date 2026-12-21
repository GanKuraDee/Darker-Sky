package com.deeply.ds.mixin;

import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Locale;

/**
 * チャット欄の Tab 補完候補に {@code /darkersky} を追加します。
 */
@Mixin(ChatScreen.class)
public class ChatScreenMixin {
	private static final String COMMAND = "/darkersky";

	@Shadow
	protected TextFieldWidget chatField;

	@ModifyVariable(method = "setMessageHistory([Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true, index = 1)
	private String[] darkerSky$addTabCompletion(String[] suggestions) {
		if (this.chatField == null) {
			return suggestions;
		}
		String input = this.chatField.getText();
		if (input == null || !input.startsWith("/") || input.indexOf(' ') >= 0) {
			return suggestions;
		}
		if (!COMMAND.startsWith(input.toLowerCase(Locale.ROOT))) {
			return suggestions;
		}
		if (suggestions != null) {
			for (String s : suggestions) {
				if (COMMAND.equalsIgnoreCase(s)) {
					return suggestions;
				}
			}
			String[] merged = new String[suggestions.length + 1];
			merged[0] = COMMAND;
			System.arraycopy(suggestions, 0, merged, 1, suggestions.length);
			return merged;
		}
		return new String[] { COMMAND };
	}
}
