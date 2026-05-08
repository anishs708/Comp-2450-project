package exceptions;

public class ObstacleOutOfBoundsException extends RuntimeException {
    public ObstacleOutOfBoundsException() {
        super("Obstacle extends outside the map bounds. Please enter a location and size that fits within the map.");
    }
}
