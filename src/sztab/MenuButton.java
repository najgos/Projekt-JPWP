package sztab;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class MenuButton extends JButton {

    private static final int ARC = 12;

    private final boolean primary;

    public MenuButton(String text, boolean primary) {
        super(text);
        this.primary = primary;
        setFont(Theme.font(Font.BOLD, primary ? 20 : 17));
        setForeground(primary ? Color.WHITE : Theme.INK);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth();
        int h = getHeight();
        ButtonModel model = getModel();
        boolean hover = model.isRollover();
        boolean pressed = model.isPressed();

        if (primary) {
            g2.setColor(pressed ? Theme.ACCENT_PRESSED : hover ? Theme.ACCENT_HOVER : Theme.ACCENT);
            g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        } else {
            g2.setColor(pressed ? Theme.CARD_SELECTED : hover ? Theme.CARD_HOVER : Theme.MENU_BG);
            g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            g2.setColor(hover ? Theme.ACCENT : Theme.LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        }

        g2.setFont(getFont());
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + (pressed ? 1 : 0);
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }
}
