package sztab;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sector {

    private static final int GRID_SCALE = 4;

    private final int index;
    private final String id;
    private final String name;
    private final String imageFile;
    private final List<MapPoint> points = new ArrayList<>();

    public Sector(int index, String id, String name, String imageFile) {
        this.index = index;
        this.id = id;
        this.name = name;
        this.imageFile = imageFile;
    }

    private Sector route(String pointName, int... grid) {
        List<Point> route = new ArrayList<>();
        for (int i = 0; i + 1 < grid.length; i += 2) {
            route.add(new Point(grid[i] * GRID_SCALE + 2, grid[i + 1] * GRID_SCALE + 2));
        }
        points.add(new MapPoint(index, id, pointName, route));
        return this;
    }

    public String getName() {
        return name;
    }

    public String getImageFile() {
        return imageFile;
    }

    public List<MapPoint> getPoints() {
        return Collections.unmodifiableList(points);
    }

    public static List<Sector> createDefault() {
        Sector a = new Sector(0, "A", "Sektor A - północ", "sektor_A.png")
                .route("T1", 141, 70, 128, 70, 128, 44)
                .route("T2", 141, 70, 128, 70, 128, 100, 108, 100)
                .route("T3", 141, 70, 96, 70, 96, 40, 76, 40)
                .route("T4", 141, 70, 60, 70, 60, 108, 36, 108)
                .route("T5", 141, 70, 60, 70, 60, 20, 24, 20, 24, 56);
        Sector b = new Sector(1, "B", "Sektor B - południe", "sektor_B.png")
                .route("T1", 24, 70, 32, 70, 32, 96)
                .route("T2", 24, 70, 64, 70, 64, 44)
                .route("T3", 24, 70, 100, 70, 100, 100)
                .route("T4", 24, 70, 142, 70, 142, 36)
                .route("T5", 24, 70, 64, 70, 64, 124, 148, 124, 148, 100);
        return List.of(a, b);
    }
}
