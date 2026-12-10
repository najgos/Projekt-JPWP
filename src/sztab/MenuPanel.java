package sztab;

import javax.swing.JPanel;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class MenuPanel extends JPanel {

    public MenuPanel(GameWindow window) {
        setLayout(null);
        setBackground(Theme.MENU_BG);

        MenuButton newGameButton = new MenuButton("Rozpocznij nową grę", false);
        newGameButton.setFont(Theme.font(Font.BOLD, 22));
        newGameButton.setBounds((Theme.WIDTH - 360) / 2, 328, 360, 64);
        newGameButton.addActionListener(e -> window.showDifficulty());
        add(newGameButton);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setFont(Theme.font(Font.BOLD, 52));
        g2.setColor(Theme.INK);
        Theme.drawCentered(g2, "Sztab kryzysowy", getWidth() / 2, 170);
        g2.dispose();
    }
}
