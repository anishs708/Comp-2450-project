package model;

import com.google.common.base.Preconditions;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private final List<Coordinate> path;
    private final double totalDistance;

    public Route(List<Coordinate> path) {
        Preconditions.checkNotNull(path, "path must not be null");
        Preconditions.checkArgument(!path.isEmpty(), "path must not be empty");
        this.path = new ArrayList<>(path);
        this.totalDistance = computeDistance(this.path);
        checkInvariant();
    }

    private void checkInvariant() {
        Preconditions.checkNotNull(path, "path must not be null");
        Preconditions.checkArgument(!path.isEmpty(), "path must not be empty");
        for (int i = 0; i < path.size(); i++) {
            Preconditions.checkNotNull(path.get(i), "path must not contain null coordinates");
        }
        for (int i = 1; i < path.size(); i++) {
            Preconditions.checkArgument(
                    path.get(i - 1).isAdjacentTo(path.get(i)),
                    "consecutive route points must be adjacent"
            );
        }
        Preconditions.checkArgument(totalDistance >= 0, "totalDistance must be >= 0");
    }

    private static double computeDistance(List<Coordinate> path) {
        Preconditions.checkNotNull(path, "path must not be null");
        double total = 0.0;
        for (int i = 1; i < path.size(); i++) {
            int dx = path.get(i).getX() - path.get(i - 1).getX();
            int dy = path.get(i).getY() - path.get(i - 1).getY();
            total += Math.sqrt(dx * dx + dy * dy);
        }
        return total;
    }

    public List<Coordinate> getPath() {
        return new ArrayList<>(path);
    }
    public double getTotalDistance()
    { return totalDistance;
    }
    public Coordinate getStart(){
        return path.get(0);
    }
    public Coordinate getEnd(){
        return path.get(path.size() - 1);
    }
}