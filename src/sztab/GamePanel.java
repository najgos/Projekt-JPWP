package sztab;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel {

    private static final int FRAME_DELAY_MS = 33;
    private static final int BAR_H = 48;
    private static final int MAP_W = 640;
    private static final int MAP_H = 560;
    private static final int MAP_Y = BAR_H;
    private static final int BOTTOM_Y = MAP_Y + MAP_H;
    private static final int POINT_HALF = 14;
    private static final int RING = POINT_HALF + 5;
    private static final int TEAM_SIZE = 34;
    private static final double MESSAGE_TIME = 3.0;

    private static final Font BADGE_FONT = Theme.font(Font.BOLD, 14);
    private static final int INFO_X = 690;

    private final List<Sector> sectors = Sector.createDefault();
    private final BufferedImage[] maps = new BufferedImage[sectors.size()];
    private final Timer loop;
    private GameState state;
    private long lastFrame;

    private Incident selected;
    private String message;
    private Color messageColor = Theme.INK_DIM;
    private double messageLeft;

    public GamePanel(GameWindow window) {
        setBackground(Theme.MENU_BG);
        for (int i = 0; i < sectors.size(); i++) {
            maps[i] = Resources.image(sectors.get(i).getImageFile());
        }
        state = new GameState(Difficulty.SREDNI, sectors, new Random());
        loop = new Timer(FRAME_DELAY_MS, e -> tick());

        Keys.bind(this, "ESCAPE", window::showMenu);
        TeamType[] types = TeamType.values();
        for (int i = 0; i < types.length; i++) {
            TeamType type = types[i];
            Keys.bind(this, String.valueOf(i + 1), () -> sendTeam(type));
        }

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e.getPoint());
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(isClickable(e.getPoint())
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void start(Difficulty difficulty) {
        state = new GameState(difficulty, sectors, new Random());
        selected = null;
        message = null;
        lastFrame = System.nanoTime();
        loop.start();
        repaint();
    }

    public void stop() {
        loop.stop();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - lastFrame) / 1e9);
        lastFrame = now;

        state.update(dt);
        if (selected != null && !state.getIncidents().contains(selected)) {
            selected = null;
        }
        if (messageLeft > 0) {
            messageLeft -= dt;
        }
        if (state.isOver()) {
            loop.stop();
        }
        repaint();
    }

    private void handleClick(Point p) {
        if (state.isOver()) {
            return;
        }
        if (p.y >= BOTTOM_Y) {
            int button = sendButtonAt(p);
            if (button >= 0) {
                sendTeam(TeamType.values()[button]);
            }
            return;
        }
        selected = incidentAt(p);
        repaint();
    }

    private boolean isClickable(Point p) {
        return incidentAt(p) != null || sendButtonAt(p) >= 0;
    }

    private boolean canChooseTeam() {
        return selected != null && selected.getAssignedTeam() == null;
    }

    private int sendButtonAt(Point p) {
        if (!canChooseTeam()) {
            return -1;
        }
        for (int i = 0; i < TeamType.values().length; i++) {
            if (sendButton(i).contains(p)) {
                return i;
            }
        }
        return -1;
    }

    private void sendTeam(TeamType type) {
        if (state.isOver()) {
            return;
        }
        if (selected == null) {
            showMessage("Najpierw kliknij zgłoszenie na mapie.", Theme.RED);
            return;
        }
        switch (state.dispatch(selected, type)) {
            case OK:
                showMessage("Wysłano " + type.getShortName() + " do " + selected.getPoint().getFullName() + ".",
                        Theme.ACCENT);
                selected = null;
                break;
            case WRONG_TYPE:
                showMessage("Zła ekipa - ekipa nie wyjechała. -" + GameState.WRONG_TEAM_PENALTY + " pkt.",
                        Theme.RED);
                break;
            case NO_FREE_TEAM:
                showMessage("Brak wolnej ekipy: " + type.getLabel() + ".", Theme.RED);
                break;
            case ALREADY_ASSIGNED:
                showMessage("Do tego zgłoszenia jedzie już ekipa.", Theme.RED);
                break;
            default:
                showMessage("To zgłoszenie nie jest już aktywne.", Theme.RED);
                selected = null;
                break;
        }
        repaint();
    }

    private void showMessage(String text, Color color) {
        message = text;
        messageColor = color;
        messageLeft = MESSAGE_TIME;
    }

    private Incident incidentAt(Point p) {
        List<Incident> incidents = state.getIncidents();
        for (int i = incidents.size() - 1; i >= 0; i--) {
            Incident incident = incidents.get(i);
            if (ringBounds(incident).contains(p) || badgeBounds(incident).contains(p)) {
                return incident;
            }
        }
        return null;
    }

    private static Point screenPoint(MapPoint p) {
        return new Point(p.getSectorIndex() * MAP_W + p.getX(), MAP_Y + p.getY());
    }

    private static Rectangle ringBounds(Incident incident) {
        Point c = screenPoint(incident.getPoint());
        return new Rectangle(c.x - RING, c.y - RING, 2 * RING, 2 * RING);
    }

    private static String badgeText(Incident incident) {
        String text = incident.getType().getLabel() + "  Z" + incident.getLevel()
                + "  ·  " + formatTime(incident.getSecondsLeft());
        Team team = incident.getAssignedTeam();
        return team == null ? text : text + "  ·  " + team.getType().getShortName() + " w drodze";
    }

    private Rectangle badgeBounds(Incident incident) {
        Point c = screenPoint(incident.getPoint());
        int sectorX = incident.getPoint().getSectorIndex() * MAP_W;
        int bw = getFontMetrics(BADGE_FONT).stringWidth(badgeText(incident)) + 18;
        int bh = 26;
        int bx = Math.max(sectorX + 4, Math.min(c.x - bw / 2, sectorX + MAP_W - bw - 4));
        int by = c.y - RING - 6 - bh;
        return new Rectangle(bx, by, bw, bh);
    }

    private static Rectangle teamBox(int index) {
        return new Rectangle(24 + index * 212, BOTTOM_Y + 24, 200, 40);
    }

    private static Rectangle sendButton(int index) {
        Rectangle box = teamBox(index);
        return new Rectangle(box.x, box.y + box.height + 6, box.width, 32);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth();

        paintStatusBar(g2, w);
        paintMaps(g2);
        for (Incident incident : state.getIncidents()) {
            paintIncident(g2, incident);
        }
        for (Team team : state.getTeams()) {
            paintTeam(g2, team);
        }
        paintBottomPanel(g2, w);
        if (state.isOver()) {
            paintStormOver(g2, w);
        }
        g2.dispose();
    }

    private void paintStatusBar(Graphics2D g2, int w) {
        g2.setColor(Theme.STATUS_BAR);
        g2.fillRect(0, 0, w, BAR_H);
        g2.setColor(Theme.LINE);
        g2.fillRect(0, BAR_H - 1, w, 1);

        g2.setFont(Theme.font(Font.BOLD, 17));
        g2.setColor(Theme.INK);
        g2.drawString("Burza: " + formatTime((int) Math.ceil(state.getTimeLeft()))
                + "        Punkty: " + state.getScore()
                + "        Obsłużone: " + state.getHandled()
                + "        Utracone: " + state.getLost(), 24, 31);
        g2.setFont(Theme.font(Font.PLAIN, 15));
        g2.setColor(Theme.INK_DIM);
        String right = "Poziom: " + state.getDifficulty().getLabel() + "     Esc - menu";
        g2.drawString(right, w - 24 - g2.getFontMetrics().stringWidth(right), 31);
    }

    private void paintMaps(Graphics2D g2) {
        for (int i = 0; i < sectors.size(); i++) {
            int x = i * MAP_W;
            if (maps[i] != null) {
                g2.drawImage(maps[i], x, MAP_Y, MAP_W, MAP_H, null);
            } else {
                g2.setFont(Theme.font(Font.BOLD, 18));
                g2.setColor(Theme.RED);
                Theme.drawCentered(g2, "Brak pliku mapy " + sectors.get(i).getImageFile(),
                        x + MAP_W / 2, MAP_Y + MAP_H / 2);
            }
            g2.setFont(Theme.font(Font.BOLD, 16));
            g2.setColor(Theme.INK_DIM);
            g2.drawString(sectors.get(i).getName(), x + 16, MAP_Y + 28);
        }
        g2.setColor(Theme.LINE);
        g2.fillRect(MAP_W, MAP_Y, 1, MAP_H);
    }

    private void paintIncident(Graphics2D g2, Incident incident) {
        Color color = Theme.threatColor(incident.getLevel());
        Rectangle ring = ringBounds(incident);
        Rectangle badge = badgeBounds(incident);
        boolean isSelected = incident == selected;

        g2.setStroke(new BasicStroke(3f));
        g2.setColor(color);
        g2.drawRoundRect(ring.x, ring.y, ring.width, ring.height, 6, 6);

        g2.fillRoundRect(badge.x, badge.y, badge.width, badge.height, 8, 8);
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRect(badge.x + 4, badge.y + badge.height - 5,
                (int) ((badge.width - 8) * incident.getTimeFraction()), 2);

        g2.setFont(BADGE_FONT);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(incident.getLevel() == Incident.MAX_LEVEL ? Color.WHITE : Theme.INK);
        g2.drawString(badgeText(incident), badge.x + 9,
                badge.y + (badge.height - fm.getHeight()) / 2 + fm.getAscent() - 1);

        if (isSelected) {
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(Theme.ACCENT);
            g2.drawRoundRect(badge.x - 4, badge.y - 4, badge.width + 8, badge.height + 8, 12, 12);
            g2.drawRoundRect(ring.x - 4, ring.y - 4, ring.width + 8, ring.height + 8, 10, 10);
        }
    }

    private void paintTeam(Graphics2D g2, Team team) {
        Point2D.Double pos = team.getPosition();
        if (pos == null) {
            return;
        }
        int x = (int) Math.round(team.getTarget().getSectorIndex() * MAP_W + pos.x) - TEAM_SIZE / 2;
        int y = (int) Math.round(MAP_Y + pos.y) - TEAM_SIZE / 2;

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x - 2, y - 2, TEAM_SIZE + 4, TEAM_SIZE + 4, 8, 8);
        g2.setColor(Theme.teamColor(team.getType()));
        g2.fillRoundRect(x, y, TEAM_SIZE, TEAM_SIZE, 6, 6);
        if (team.getState() == Team.State.WORKING) {
            g2.setStroke(new BasicStroke(2.5f));
            g2.setColor(Theme.YELLOW);
            g2.drawRoundRect(x - 1, y - 1, TEAM_SIZE + 2, TEAM_SIZE + 2, 8, 8);
        }
        g2.setFont(Theme.font(Font.BOLD, 11));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        String label = team.getType().getShortName();
        g2.drawString(label, x + (TEAM_SIZE - fm.stringWidth(label)) / 2,
                y + (TEAM_SIZE - fm.getHeight()) / 2 + fm.getAscent());
    }

    private void paintBottomPanel(Graphics2D g2, int w) {
        g2.setColor(Theme.LINE);
        g2.fillRect(0, BOTTOM_Y, w, 1);

        g2.setFont(Theme.font(Font.BOLD, 12));
        g2.setColor(Theme.INK_DIM);
        g2.drawString("EKIPY  (wolne / wszystkie)", 24, BOTTOM_Y + 17);
        g2.drawString("ZGŁOSZENIE", INFO_X, BOTTOM_Y + 17);

        TeamType[] types = TeamType.values();
        for (int i = 0; i < types.length; i++) {
            paintTeamBox(g2, teamBox(i), types[i], i + 1);
            if (canChooseTeam()) {
                paintSendButton(g2, sendButton(i), state.countFree(types[i]) > 0);
            }
        }

        String line1;
        String line2;
        Color line1Color = Theme.INK;
        if (selected == null) {
            line1 = "Kliknij zgłoszenie na mapie,";
            line2 = "potem WYŚLIJ pod właściwą ekipą (zła ekipa: -" + GameState.WRONG_TEAM_PENALTY + " pkt).";
            line1Color = Theme.INK_DIM;
        } else {
            line1 = selected.getType().getLabel() + "  ·  " + selected.getPoint().getFullName()
                    + "  ·  Z" + selected.getLevel() + "  ·  " + formatTime(selected.getSecondsLeft());
            Team team = selected.getAssignedTeam();
            if (team != null) {
                line2 = "Ekipa " + team.getType().getShortName() + " jest w drodze.";
            } else if (state.getDifficulty().showsRequiredTeam()) {
                line2 = "Wymaga: " + selected.getType().getRequiredTeam().getLabel();
            } else {
                line2 = "Wybierz właściwą ekipę.";
            }
        }
        g2.setFont(Theme.font(Font.BOLD, 16));
        g2.setColor(line1Color);
        g2.drawString(line1, INFO_X, BOTTOM_Y + 50);
        g2.setFont(Theme.font(Font.PLAIN, 15));
        if (message != null && messageLeft > 0) {
            g2.setColor(messageColor);
            g2.drawString(message, INFO_X, BOTTOM_Y + 78);
        } else {
            g2.setColor(Theme.INK_DIM);
            g2.drawString(line2, INFO_X, BOTTOM_Y + 78);
        }
    }

    private void paintTeamBox(Graphics2D g2, Rectangle box, TeamType type, int hotkey) {
        int free = state.countFree(type);
        int total = state.getDifficulty().getTeamsPerType();

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(box.x, box.y, box.width, box.height, 10, 10);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Theme.LINE);
        g2.drawRoundRect(box.x, box.y, box.width, box.height, 10, 10);

        g2.setColor(Theme.teamColor(type));
        g2.fillRoundRect(box.x + 10, box.y + 10, 20, 20, 5, 5);

        g2.setFont(Theme.font(Font.BOLD, 14));
        g2.setColor(free > 0 ? Theme.INK : Theme.INK_DIM);
        g2.drawString(type.getLabel(), box.x + 40, box.y + 17);
        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.setColor(free > 0 ? Theme.INK_DIM : Theme.RED);
        g2.drawString("wolne: " + free + " / " + total + "      [" + hotkey + "]", box.x + 40, box.y + 33);
    }

    private void paintSendButton(Graphics2D g2, Rectangle button, boolean enabled) {
        g2.setColor(enabled ? Theme.ACCENT : Theme.LINE);
        g2.fillRoundRect(button.x, button.y, button.width, button.height, 10, 10);
        g2.setFont(Theme.font(Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        String text = enabled ? "WYŚLIJ" : "BRAK WOLNYCH";
        g2.drawString(text, button.x + (button.width - fm.stringWidth(text)) / 2,
                button.y + (button.height - fm.getHeight()) / 2 + fm.getAscent());
    }

    private void paintStormOver(Graphics2D g2, int w) {
        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRect(0, MAP_Y, w, MAP_H);
        int cx = w / 2;
        int cy = MAP_Y + MAP_H / 2;
        g2.setFont(Theme.font(Font.BOLD, 40));
        g2.setColor(Theme.INK);
        Theme.drawCentered(g2, "Koniec burzy", cx, cy - 40);
        g2.setFont(Theme.font(Font.PLAIN, 20));
        g2.setColor(Theme.INK_DIM);
        Theme.drawCentered(g2, "Punkty: " + state.getScore()
                + "     Obsłużone: " + state.getHandled()
                + "     Utracone: " + state.getLost()
                + "     Błędne wysłania: " + state.getWrongDispatches(), cx, cy + 4);
        Theme.drawCentered(g2, String.format("Średni czas reakcji: %.1f s", state.getAverageReaction()),
                cx, cy + 36);
        Theme.drawCentered(g2, "Esc - powrót do menu", cx, cy + 80);
    }

    private static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
