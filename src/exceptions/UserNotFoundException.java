package exceptions;

public class UserNotFoundException  extends RuntimeException {
    public UserNotFoundException(String username) {
        super("User '" + username + "' not found. Please check the username and try again.");
    }
}
