package model;

import com.google.common.base.Preconditions;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String name;
    private final String username;
    private String password;
    private double vo2Max;
    private final List<Running> activities;
    private final List<User> following;

    public User(String name, String username,String password, double vo2Max) {
        this.name       = name;
        this.username     = username;
        this.password     = password;
        this.vo2Max     = vo2Max;
        this.activities = new ArrayList<>();
        this.following = new ArrayList<>();
        checkInvariant();
    }

    private void checkInvariant() {
        Preconditions.checkNotNull(name,     "name must not be null");
        Preconditions.checkArgument(!name.isBlank(),     "name must not be empty");
        Preconditions.checkNotNull(username, "username must not be null");
        Preconditions.checkArgument(!username.isBlank(), "username must not be empty");
        Preconditions.checkNotNull(password, "password must not be null");
        Preconditions.checkArgument(!password.isBlank(), "password must not be empty");
        Preconditions.checkArgument(vo2Max >= 0, "vo2Max must be >= 0");
        Preconditions.checkNotNull(activities, "activities must not be null");
        Preconditions.checkNotNull(following,  "following must not be null");
    }

    public String getName(){
        return name;
    }
    public String getUsername(){
        return username;
    }
    public String getPassword()
    { return password;
    }
    public double getVo2Max(){
        return vo2Max;
    }

    public void updateProfile(String newName, String newPassword, double newVo2Max) {
        Preconditions.checkNotNull(newName,     "name must not be null");
        Preconditions.checkArgument(!newName.isBlank(),     "name must not be empty");
        Preconditions.checkNotNull(newPassword, "password must not be null");
        Preconditions.checkArgument(!newPassword.isBlank(), "password must not be empty");
        Preconditions.checkArgument(newVo2Max >= 0, "vo2Max must be >= 0");
        this.name     = newName;
        this.password = newPassword;
        this.vo2Max   = newVo2Max;
        checkInvariant();
    }

    public List<Running> getActivities() {
        return new ArrayList<>(activities);
    }
    public List<User> getFollowing() {
        return new ArrayList<>(following);
    }

    public void addActivity(Running activity) {
        Preconditions.checkNotNull(activity, "activity must not be null");
        activities.add(activity);
        checkInvariant();
    }

    public boolean removeActivity(int id) {
        for (int i = 0; i < activities.size(); i++) {
            if (activities.get(i).getId() == id) {
                activities.remove(i);
                return true;
            }
        }
        return false;
    }
    public void follow(User user) {
        Preconditions.checkNotNull(user, "user must not be null");
        Preconditions.checkArgument(!user.equals(this), "cannot follow yourself");
        if (!following.contains(user)) {
            following.add(user);
        }
        checkInvariant();
    }

    public void unfollow(User user) {
        Preconditions.checkNotNull(user, "user must not be null");
        following.remove(user);
        checkInvariant();
    }

    public List<Running> getFeed() {
        List<Running> feed = new ArrayList<>(activities);
        for (User followed : following) {
            feed.addAll(followed.getActivities());
        }
        return feed;
    }

    public Running findActivityById(int id) {
        for (Running a : activities) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public Running findActivityByName(String activityName) {
        Preconditions.checkNotNull(activityName, "activityName must not be null");
        for (Running a : activities) {
            if (a.getName().equalsIgnoreCase(activityName)) return a;
        }
        return null;
    }
}