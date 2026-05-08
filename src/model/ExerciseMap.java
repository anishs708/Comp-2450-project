package model;

import com.google.common.base.Preconditions;
import exceptions.ObstacleOutOfBoundsException;
import exceptions.ObstacleOverlapException;
import java.util.ArrayList;
import java.util.List;

public class ExerciseMap {
    private final Grid grid;
    private final List<Obstacle> obstacles;

    public ExerciseMap(Grid grid) {
        Preconditions.checkNotNull(grid, "grid must not be null");
        this.grid      = grid;
        this.obstacles = new ArrayList<>();
        checkInvariant();
    }

    private void checkInvariant() {
        Preconditions.checkNotNull(grid,      "grid must not be null");
        Preconditions.checkNotNull(obstacles, "obstacles must not be null");
    }

    public Grid getGrid() {
        return grid;
    }
    public List<Obstacle> getObstacles() {
        return new ArrayList<>(obstacles);
    }

    public void addObstacle(Obstacle obstacle) {
        Preconditions.checkNotNull(obstacle, "obstacle must not be null");
        int ox = obstacle.getTopLeft().getX();
        int oy = obstacle.getTopLeft().getY();
        int ex = ox + obstacle.getWidth()  - 1;
        int ey = oy + obstacle.getHeight() - 1;
        if (!grid.contains(new Coordinate(ox, oy)) || !grid.contains(new Coordinate(ex, ey))) {
            throw new ObstacleOutOfBoundsException();
        }
        for (Obstacle existing : obstacles) {
            if (overlaps(existing, obstacle)) {
                throw new ObstacleOverlapException(existing.getId());
            }
        }
        obstacles.add(obstacle);
        checkInvariant();
    }

    public boolean removeObstacle(int id) {
        for (int i = 0; i < obstacles.size(); i++) {
            if (obstacles.get(i).getId() == id) {
                obstacles.remove(i);
                return true;
            }
        }
        return false;
    }

    public Obstacle findObstacleById(int id) {
        for (Obstacle o : obstacles) {
            if (o.getId() == id) return o;
        }
        return null;
    }

    public boolean hasObstacleAt(Coordinate c) {
        Preconditions.checkNotNull(c, "coordinate must not be null");
        for (Obstacle o : obstacles) {
            if (o.occupies(c)) return true;
        }
        return false;
    }

    private boolean overlaps(Obstacle a, Obstacle b) {
        int ax1 = a.getTopLeft().getX(), ay1 = a.getTopLeft().getY();
        int ax2 = ax1 + a.getWidth() - 1, ay2 = ay1 + a.getHeight() - 1;
        int bx1 = b.getTopLeft().getX(), by1 = b.getTopLeft().getY();
        int bx2 = bx1 + b.getWidth() - 1, by2 = by1 + b.getHeight() - 1;
        return !(ax2 < bx1 || bx2 < ax1 || ay2 < by1 || by2 < ay1);
    }
}