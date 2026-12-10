package sztab;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class Theme {

    private Theme() {
    }

    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;

    public static final Color MENU_BG = Color.WHITE;
    public static final Color INK = new Color(0x1F2A3C);
    public static final Color INK_DIM = new Color(0x5E6B80);
    public static final Color CARD_HOVER = new Color(0xECF1F8);
    public static final Color CARD_SELECTED = new Color(0xE4EEFB);
    public static final Color LINE = new Color(0xB9C5D6);
    public static final Color ACCENT = new Color(0x2F6FC0);
    public static final Color ACCENT_HOVER = new Color(0x3F86DD);
    public static final Color ACCENT_PRESSED = new Color(0x285FA6);

    public static final Color STATUS_BAR = new Color(0xF0F3F7);

    public static final Color YELLOW = new Color(0xE5C04A);
    public static final Color ORANGE = new Color(0xE8892B);
    public static final Color RED = new Color(0xD8403F);

    private static final String FONT_NAME = "Segoe UI";

    public static Color threatColor(int level) {
        switch (level) {
            case 1:
                return YELLOW;
            case 2:
                return ORANGE;
            default:
                return RED;
        }
    }

    public static Color teamColor(TeamType type) {
        switch (type) {
            case STRAZ:
                return new Color(0x8E2F2F);
            case TECHNICZNA:
                return new Color(0x5B4BB0);
            default:
                return new Color(0x1E7D55);
        }
    }

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    public static void antialias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
