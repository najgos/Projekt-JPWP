package sztab;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.List;

public class MapPoint {

    private final int sectorIndex;
    private final String sectorId;
    private final String name;
    private final List<Point> route;
    private final double routeLength;

    public MapPoint(int sectorIndex, String sectorId, String name, List<Point> route) {
        this.sectorIndex = sectorIndex;
        this.sectorId = sectorId;
        this.name = name;
        this.route = List.copyOf(route);
        double length = 0;
        for (int i = 1; i < route.size(); i++) {
            length += route.get(i - 1).distance(route.get(i));
        }
        this.routeLength = length;
    }

    public Point2D.Double positionAt(double distance) {
        double left = Math.max(0, Math.min(distance, routeLength));
        for (int i = 1; i < route.size(); i++) {
            Point a = route.get(i - 1);
            Point b = route.get(i);
            double segment = a.distance(b);
            if (left <= segment) {
                double t = segment == 0 ? 0 : left / segment;
                return new Point2D.Double(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t);
            }
            left -= segment;
        }
        Point end = route.get(route.size() - 1);
        return new Point2D.Double(end.x, end.y);
    }

    public int getSectorIndex() {
        return sectorIndex;
    }

    public int getX() {
        return route.get(route.size() - 1).x;
    }

    public int getY() {
        return route.get(route.size() - 1).y;
    }

    public double getRouteLength() {
        return routeLength;
    }

    public String getFullName() {
        return sectorId + "-" + name;
    }
}
