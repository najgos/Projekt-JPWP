package sztab;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameWindow extends JFrame {

    private static final String MENU = "menu";
    private static final String DIFFICULTY = "difficulty";
    private static final String GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);

    private final MenuPanel menuPanel;
    private final DifficultyPanel difficultyPanel;
    private final GamePanel gamePanel;

    public GameWindow() {
        super("Sztab kryzysowy");

        menuPanel = new MenuPanel(this);
        difficultyPanel = new DifficultyPanel(this);
        gamePanel = new GamePanel(this);

        screens.setPreferredSize(new Dimension(Theme.WIDTH, Theme.HEIGHT));
        screens.add(menuPanel, MENU);
        screens.add(difficultyPanel, DIFFICULTY);
        screens.add(gamePanel, GAME);
        setContentPane(screens);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        setResizable(false);
        pack();
        setLocationRelativeTo(null);

        showMenu();
        setVisible(true);
    }

    public void showMenu() {
        gamePanel.stop();
        cards.show(screens, MENU);
    }

    public void showDifficulty() {
        difficultyPanel.reset();
        cards.show(screens, DIFFICULTY);
    }

    public void startGame(Difficulty difficulty) {
        gamePanel.start(difficulty);
        cards.show(screens, GAME);
    }

    public void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Czy na pewno chcesz zakończyć grę?",
                "Zakończ grę",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
