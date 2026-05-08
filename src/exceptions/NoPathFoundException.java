package exceptions;

public class NoPathFoundException extends RuntimeException {
    public NoPathFoundException() {
        super("No path found between the given coordinates using the available routes.");
    }
}
