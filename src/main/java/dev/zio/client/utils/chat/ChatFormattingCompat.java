/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.utils.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

/**
 * 26.2 removed the colour and code accessors from {@link ChatFormatting}; these helpers restore them.
 */
public final class ChatFormattingCompat {
   private ChatFormattingCompat() {
   }

   public static @Nullable Integer getColor(ChatFormatting format) {
      TextColor color = TextColor.fromLegacyFormat(format);
      return color == null ? null : color.getValue();
   }

   public static char getChar(ChatFormatting format) {
      return format.toString().charAt(1);
   }
}
