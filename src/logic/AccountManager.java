package logic;
import com.google.common.base.Preconditions;
import exceptions.DuplicateUsernameException;
import exceptions.UserNotFoundException;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class AccountManager {
    private final List<User> users;

    public AccountManager() {
        this.users = new ArrayList<>();
    }
    public void addUser(User user) {
        Preconditions.checkNotNull(user, "user must not be null");
        if (findByUsername(user.getUsername()) != null) {
            throw new DuplicateUsernameException(user.getUsername());
        }
        users.add(user);
    }
    public User findByUsername(String username) {
        Preconditions.checkNotNull(username, "username must not be null");
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }
    public User authenticate(String username, String password) {
        Preconditions.checkNotNull(username, "username must not be null");
        Preconditions.checkNotNull(password, "password must not be null");
        User user = findByUsername(username);
        if (user == null) {
            throw new UserNotFoundException(username);
        }
        if (!user.getPassword().equals(password)) {
            throw new UserNotFoundException(username);
        }
        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
