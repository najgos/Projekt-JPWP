package sztab;

import java.awt.geom.Point2D;

public class Team {

    public enum State {
        IN_BASE, TO_SCENE, WORKING, RETURNING
    }

    private final TeamType type;

    private State state = State.IN_BASE;
    private Incident incident;
    private MapPoint target;
    private double distance;
    private double workLeft;

    public Team(TeamType type) {
        this.type = type;
    }

    void dispatch(Incident incident) {
        this.incident = incident;
        this.target = incident.getPoint();
        this.distance = 0;
        this.state = State.TO_SCENE;
        incident.assign(this);
    }

    boolean update(double dt, double speed) {
        switch (state) {
            case TO_SCENE:
                distance += speed * dt;
                if (distance >= target.getRouteLength()) {
                    distance = target.getRouteLength();
                    return true;
                }
                break;
            case WORKING:
                workLeft -= dt;
                if (workLeft <= 0) {
                    state = State.RETURNING;
                }
                break;
            case RETURNING:
                distance -= speed * dt;
                if (distance <= 0) {
                    state = State.IN_BASE;
                    incident = null;
                    target = null;
                    distance = 0;
                }
                break;
            default:
                break;
        }
        return false;
    }

    void startWork(double seconds) {
        state = State.WORKING;
        workLeft = seconds;
    }

    void returnToBase() {
        state = State.RETURNING;
    }

    public boolean isFree() {
        return state == State.IN_BASE;
    }

    public TeamType getType() {
        return type;
    }

    public State getState() {
        return state;
    }

    public Incident getIncident() {
        return incident;
    }

    public MapPoint getTarget() {
        return target;
    }

    public Point2D.Double getPosition() {
        return target == null ? null : target.positionAt(distance);
    }
}
