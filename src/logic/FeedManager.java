package logic;
import model.Running;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class FeedManager {
    public List<Running> getFeed(User user) {
        if (user == null) throw new IllegalArgumentException("user must not be null");
        return user.getFeed();
    }
    public List<Running> getPersonalActivities(User user) {
        if (user == null) throw new IllegalArgumentException("user must not be null");
        return user.getActivities();
    }
}
