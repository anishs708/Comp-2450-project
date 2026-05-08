package model;

import com.google.common.base.Preconditions;

public class Obstacle {
    private static int nextId = 1;

    private final int id;
    private final ObstacleType type;
    private final Coordinate topLeft;
    private final int width;
    private final int height;

    public Obstacle(ObstacleType type, Coordinate topLeft, int width, int height) {
        this.type    = type;
        this.topLeft = topLeft;
        this.width   = width;
        this.height  = height;
        checkInvariant();
        this.id = nextId++;
    }

    private void checkInvariant() {
        Preconditions.checkNotNull(type,    "type must not be null");
        Preconditions.checkNotNull(topLeft, "topLeft must not be null");
        Preconditions.checkArgument(width >= 1,  "width must be >= 1");
        Preconditions.checkArgument(height >= 1, "height must be >= 1");
    }

    public static void resetIdCounter() {
        nextId = 1;
    }
    public int getId() {
        return id;
    }
    public ObstacleType getType(){
        return type;
    }
    public Coordinate getTopLeft(){
        return topLeft;
    }
    public int getWidth(){
        return width;
    }
    public int getHeight(){
        return height;
    }

    public boolean occupies(Coordinate c) {
        Preconditions.checkNotNull(c, "coordinate must not be null");
        int cx = c.getX(), cy = c.getY();
        int ox = topLeft.getX(), oy = topLeft.getY();
        return cx >= ox && cx < ox + width
                && cy >= oy && cy < oy + height;
    }
}