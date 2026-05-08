package ui;
import model.Obstacle;
import model.Running;
import java.time.format.DateTimeFormatter;

public class ActivityPrinter {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static String format(Running activity) {
        return String.format(
                "[ID %d] \"%s\" | Start: %s | Speed: %.1f u/h | Distance: %.2f u | Duration: %.0f min",
                activity.getId(),
                activity.getName(),
                activity.getStartTime().format(FORMATTER),
                activity.getAverageSpeed(),
                activity.getDistance(),
                activity.getDuration() * 60
        );
    }

    public static String formatObstacle(Obstacle obstacle) {
        return String.format("[ID %d] %s at (%d, %d), size %dx%d",
                obstacle.getId(),
                obstacle.getType(),
                obstacle.getTopLeft().getX(),
                obstacle.getTopLeft().getY(),
                obstacle.getWidth(),
                obstacle.getHeight()
        );
    }
}
