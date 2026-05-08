package model;

import com.google.common.base.Preconditions;

public class Grid {
    private final int width;
    private final int height;

    public Grid(int width, int height) {
        this.width = width;
        this.height = height;
        checkInvariant();
    }
    private void checkInvariant() {
        Preconditions.checkArgument(width >= 1,  "width must be >= 1");
        Preconditions.checkArgument(height >= 1, "height must be >= 1");
    }

    public int getWidth()  {
        return width;
    }
    public int getHeight() {
        return height;
    }

    public boolean contains(Coordinate c) {
        Preconditions.checkNotNull(c, "coordinate must not be null");
        return c.getX() >= 0 && c.getX() < width
                && c.getY() >= 0 && c.getY() < height;
    }


}
