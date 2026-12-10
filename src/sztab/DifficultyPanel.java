package sztab;

import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class DifficultyPanel extends JPanel {

    private final ButtonGroup group = new ButtonGroup();
    private final MenuButton startButton;
    private Difficulty selected;

    public DifficultyPanel(GameWindow window) {
        setLayout(null);
        setBackground(Theme.MENU_BG);

        int optionW = 300;
        int optionH = 56;
        int y = 230;
        for (Difficulty level : Difficulty.values()) {
            TextOption option = new TextOption(level.getLabel());
            option.setBounds((Theme.WIDTH - optionW) / 2, y, optionW, optionH);
            option.addActionListener(e -> select(level));
            group.add(option);
            add(option);
            y += 72;
        }

        startButton = new MenuButton("Start", true);
        startButton.setFont(Theme.font(Font.BOLD, 22));
        startButton.setBounds((Theme.WIDTH - 260) / 2, 490, 260, 60);
        startButton.addActionListener(e -> window.startGame(selected));
        add(startButton);

        Keys.bind(this, "ESCAPE", window::showMenu);
        reset();
    }

    public void reset() {
        group.clearSelection();
        selected = null;
        startButton.setVisible(false);
        repaint();
    }

    private void select(Difficulty level) {
        selected = level;
        startButton.setVisible(true);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int cx = getWidth() / 2;

        g2.setFont(Theme.font(Font.BOLD, 40));
        g2.setColor(Theme.INK);
        Theme.drawCentered(g2, "Wybierz poziom trudności", cx, 160);

        g2.setFont(Theme.font(Font.PLAIN, 14));
        g2.setColor(Theme.INK_DIM);
        Theme.drawCentered(g2, "Esc - powrót do menu", cx, getHeight() - 24);
        g2.dispose();
    }
}
