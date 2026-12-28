package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

final class ScreenUi {

    static final int OUTER_MARGIN = 6;
    static final int LINE_HEIGHT = 10;
    static final int BUTTON_HEIGHT = 20;

    private ScreenUi() {
    }

    static int panelWidth(int screenWidth, int desired) {
        int available = Math.max(120, screenWidth - OUTER_MARGIN * 2);
        return Math.max(Math.min(120, screenWidth - 2), Math.min(desired, available));
    }

    static int sidebarWidth(int panelWidth) {
        return Math.max(64, Math.min(112, panelWidth / 3));
    }

    static String fitText(Font font, String text, int maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) {
            return "";
        }
        if (font.width(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int ellipsisWidth = font.width(ellipsis);
        if (maxWidth <= ellipsisWidth) {
            return font.plainSubstrByWidth(text, maxWidth);
        }
        return font.plainSubstrByWidth(text, maxWidth - ellipsisWidth) + ellipsis;
    }

    static List<FormattedCharSequence> wrap(Font font, String text, int maxWidth) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }
        return font.split(Component.literal(text), Math.max(20, maxWidth));
    }
}
