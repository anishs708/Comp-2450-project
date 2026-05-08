package model;

import com.google.common.base.Preconditions;
public class Coordinate {
    private final int x;
    private final int y;

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
        checkInvariant();
    }
    private void checkInvariant() {
        Preconditions.checkArgument(x >= 0, "x must be >= 0");
        Preconditions.checkArgument(y >= 0, "y must be >= 0");
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }


    public boolean isAdjacentTo(Coordinate other) {
        Preconditions.checkNotNull(other, "other must not be null");
        int dx = Math.abs(this.x - other.x);
        int dy = Math.abs(this.y - other.y);
        return dx <= 1 && dy <= 1 && !(dx == 0 && dy == 0);
    }


    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate)) return false;
        Coordinate that = (Coordinate) o;
        return x == that.x && y == that.y;
    }

    public int hashCode() {
        return 31 * x + y;
    }
    public String toString() {
        return "(" + x + ", " + y + ")";
    }

}
