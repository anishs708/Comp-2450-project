package logic;

import ca.umanitoba.cs.comp2450.stack.Stack;
import exceptions.NoPathFoundException;
import model.Coordinate;
import model.ExerciseMap;
import model.Running;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PathFinder {

    private final ExerciseMap map;

    public PathFinder(ExerciseMap map) {
        Preconditions.checkNotNull(map, "map must not be null");
        this.map = map;
    }

    public List<Coordinate> findPath(Coordinate start, Coordinate end, List<Running> routes) {
        Preconditions.checkNotNull(start,  "start must not be null");
        Preconditions.checkNotNull(end,    "end must not be null");
        Preconditions.checkNotNull(routes, "routes must not be null");

        Set<Coordinate> visitable = new HashSet<>();
        for (Running r : routes) {
            for (Coordinate c : r.getRoute().getPath()) {
                if (!map.hasObstacleAt(c)) {
                    visitable.add(c);
                }
            }
        }

        visitable.add(start);
        visitable.add(end);

        Stack<Coordinate> stack = new LinkedStack<>();
        Set<Coordinate> visited = new HashSet<>();
        List<Coordinate> path   = new ArrayList<>();

        Coordinate current = start;

        while (!current.equals(end)) {
            visited.add(current);
            path.add(current);

            for (Coordinate neighbour : getNeighbours(current)) {
                if (!visited.contains(neighbour) && visitable.contains(neighbour)) {
                    stack.push(neighbour);
                }
            }

            if (stack.isEmpty()) {
                throw new NoPathFoundException();
            }

            current = stack.pop();

            while (!path.isEmpty() && !path.get(path.size() - 1).isAdjacentTo(current)) {
                path.remove(path.size() - 1);
            }
        }

        path.add(end);
        return path;
    }

    private List<Coordinate> getNeighbours(Coordinate coord) {
        Preconditions.checkNotNull(coord, "coord must not be null");
        List<Coordinate> neighbours = new ArrayList<>();
        int x = coord.getX();
        int y = coord.getY();
        int W = map.getGrid().getWidth();
        int H = map.getGrid().getHeight();

        int[][] directions = {
                {0, 1}, {0, -1}, {1, 0}, {-1, 0},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
        };

        for (int[] d : directions) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && nx < W && ny >= 0 && ny < H) {
                neighbours.add(new Coordinate(nx, ny));
            }
        }
        return neighbours;
    }
}