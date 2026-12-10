package sztab;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameState {

    public enum DispatchResult {
        OK, NOT_ACTIVE, ALREADY_ASSIGNED, WRONG_TYPE, NO_FREE_TEAM
    }

    public static final double STORM_DURATION = 5 * 60;
    public static final double TEAM_SPEED = 48;
    public static final double WORK_TIME = 3;
    private static final double FIRST_SPAWN = 2.0;
    private static final int LOST_PENALTY = 50;
    public static final int WRONG_TEAM_PENALTY = 25;
    private static final int POINTS_PER_LEVEL = 100;
    private static final int MAX_REACTION_BONUS = 50;
    private static final double[] LEVEL_WEIGHTS = {0.5, 0.35, 0.15};

    private final Difficulty difficulty;
    private final List<MapPoint> points = new ArrayList<>();
    private final List<Incident> incidents = new ArrayList<>();
    private final List<Team> teams = new ArrayList<>();
    private final Random random;

    private double elapsed;
    private double nextSpawn = FIRST_SPAWN;
    private int score;
    private int lost;
    private int handled;
    private int wrongDispatches;
    private double reactionSum;

    public GameState(Difficulty difficulty, List<Sector> sectors, Random random) {
        this.difficulty = difficulty;
        this.random = random;
        for (Sector sector : sectors) {
            points.addAll(sector.getPoints());
        }
        for (TeamType type : TeamType.values()) {
            for (int i = 1; i <= difficulty.getTeamsPerType(); i++) {
                teams.add(new Team(type));
            }
        }
    }

    public void update(double dt) {
        if (isOver()) {
            return;
        }
        elapsed = Math.min(STORM_DURATION, elapsed + dt);

        nextSpawn -= dt;
        if (nextSpawn <= 0) {
            spawnIncident();
            nextSpawn += currentSpawnInterval();
        }

        Iterator<Incident> it = incidents.iterator();
        while (it.hasNext()) {
            Incident incident = it.next();
            if (incident.update(dt)) {
                it.remove();
                lost++;
                score -= LOST_PENALTY;
            }
        }

        for (Team team : teams) {
            if (team.update(dt, TEAM_SPEED)) {
                onTeamArrived(team);
            }
        }
    }

    private void onTeamArrived(Team team) {
        Incident incident = team.getIncident();
        if (incidents.remove(incident)) {
            handled++;
            reactionSum += incident.getReactionTime();
            int bonus = Math.max(0, MAX_REACTION_BONUS - 2 * (int) incident.getReactionTime());
            score += POINTS_PER_LEVEL * incident.getLevel() + bonus;
            team.startWork(WORK_TIME);
        } else {
            team.returnToBase();
        }
    }

    public DispatchResult dispatch(Incident incident, TeamType type) {
        if (isOver() || incident == null || !incidents.contains(incident)) {
            return DispatchResult.NOT_ACTIVE;
        }
        if (incident.getAssignedTeam() != null) {
            return DispatchResult.ALREADY_ASSIGNED;
        }
        if (incident.getType().getRequiredTeam() != type) {
            wrongDispatches++;
            score -= WRONG_TEAM_PENALTY;
            return DispatchResult.WRONG_TYPE;
        }
        for (Team team : teams) {
            if (team.getType() == type && team.isFree()) {
                team.dispatch(incident);
                return DispatchResult.OK;
            }
        }
        return DispatchResult.NO_FREE_TEAM;
    }

    private double currentSpawnInterval() {
        double progress = elapsed / STORM_DURATION;
        return difficulty.getSpawnIntervalStart()
                + (difficulty.getSpawnIntervalEnd() - difficulty.getSpawnIntervalStart()) * progress;
    }

    private void spawnIncident() {
        List<MapPoint> free = new ArrayList<>(points);
        for (Incident incident : incidents) {
            free.remove(incident.getPoint());
        }
        for (Team team : teams) {
            free.remove(team.getTarget());
        }
        if (free.isEmpty()) {
            return;
        }
        MapPoint point = free.get(random.nextInt(free.size()));
        IncidentType[] types = IncidentType.values();
        IncidentType type = types[random.nextInt(types.length)];
        incidents.add(new Incident(type, point, randomLevel(), difficulty.getIncidentTime()));
    }

    private int randomLevel() {
        double r = random.nextDouble();
        for (int i = 0; i < LEVEL_WEIGHTS.length; i++) {
            r -= LEVEL_WEIGHTS[i];
            if (r < 0) {
                return i + 1;
            }
        }
        return LEVEL_WEIGHTS.length;
    }

    public List<Incident> getIncidents() {
        return Collections.unmodifiableList(incidents);
    }

    public List<Team> getTeams() {
        return Collections.unmodifiableList(teams);
    }

    public int countFree(TeamType type) {
        int count = 0;
        for (Team team : teams) {
            if (team.getType() == type && team.isFree()) {
                count++;
            }
        }
        return count;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public double getTimeLeft() {
        return STORM_DURATION - elapsed;
    }

    public boolean isOver() {
        return elapsed >= STORM_DURATION;
    }

    public int getScore() {
        return score;
    }

    public int getLost() {
        return lost;
    }

    public int getHandled() {
        return handled;
    }

    public int getWrongDispatches() {
        return wrongDispatches;
    }

    public double getAverageReaction() {
        return handled == 0 ? 0 : reactionSum / handled;
    }
}
