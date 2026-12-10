package sztab;

public class Incident {

    public static final int MAX_LEVEL = 3;
    private static final double TIME_FACTOR = 0.75;

    private final IncidentType type;
    private final MapPoint point;
    private int level;
    private double levelTime;
    private double timeLeft;
    private double age;
    private Team assignedTeam;
    private double reactionTime;

    public Incident(IncidentType type, MapPoint point, int level, double levelTime) {
        this.type = type;
        this.point = point;
        this.level = level;
        this.levelTime = levelTime;
        this.timeLeft = levelTime;
    }

    public boolean update(double dt) {
        age += dt;
        timeLeft -= dt;
        if (timeLeft > 0) {
            return false;
        }
        if (level >= MAX_LEVEL) {
            return true;
        }
        level++;
        levelTime *= TIME_FACTOR;
        timeLeft = levelTime;
        return false;
    }

    void assign(Team team) {
        assignedTeam = team;
        reactionTime = age;
    }

    public Team getAssignedTeam() {
        return assignedTeam;
    }

    public double getReactionTime() {
        return reactionTime;
    }

    public IncidentType getType() {
        return type;
    }

    public MapPoint getPoint() {
        return point;
    }

    public int getLevel() {
        return level;
    }

    public int getSecondsLeft() {
        return (int) Math.ceil(Math.max(0, timeLeft));
    }

    public double getTimeFraction() {
        return Math.max(0, timeLeft / levelTime);
    }
}
