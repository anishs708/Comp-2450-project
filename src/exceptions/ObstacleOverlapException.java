package exceptions;

public class ObstacleOverlapException extends RuntimeException {
    public ObstacleOverlapException(int id) {
        super("Obstacle overlaps with existing obstacle ID " + id + ". Please choose a different location.");
    }
}
