package model;

public enum ObstacleType {
    ROCK,
    TREE,
    BUSH,
    PUDDLE;

    @Override
    public String toString() {
        String name = this.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}