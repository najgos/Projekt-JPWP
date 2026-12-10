package sztab;

import javax.swing.JToggleButton;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class TextOption extends JToggleButton {

    public TextOption(String text) {
        super(text);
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
        boolean selected = isSelected();

        g2.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 30));
        if (selected) {
            g2.setColor(Theme.ACCENT);
        } else if (getModel().isRollover()) {
            g2.setColor(Theme.INK);
        } else {
            g2.setColor(Theme.INK_DIM);
        }

        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int x = (getWidth() - textW) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);

        if (selected) {
            g2.fillRect(x, y + 6, textW, 3);
        }
        g2.dispose();
    }
}
