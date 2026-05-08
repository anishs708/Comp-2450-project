package persistence;

import com.google.common.base.Preconditions;
import logic.AccountManager;
import model.*;

import javax.json.*;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class UserPersistence {
    private final Path filePath;

    public UserPersistence(String filePath) {
        Preconditions.checkNotNull(filePath, "filePath must not be null");
        Preconditions.checkArgument(!filePath.isBlank(), "filePath must not be empty");
        this.filePath = Path.of(filePath);
    }
    public void save(AccountManager accountManager) {
        Preconditions.checkNotNull(accountManager, "accountManager must not be null");

        JsonArrayBuilder usersArray = Json.createArrayBuilder();
        for (User user : accountManager.getAllUsers()) {
            usersArray.add(userToJson(user));
        }

        JsonObject root = Json.createObjectBuilder()
                .add("users", usersArray)
                .build();

        try {
            Files.writeString(filePath, root.toString());
        } catch (IOException e) {
            System.out.println("Warning: could not save data. " + e.getMessage());
        }
    }

    public void load(AccountManager accountManager) {
        Preconditions.checkNotNull(accountManager, "accountManager must not be null");

        if (!Files.exists(filePath)) return;

        try {
            String content = Files.readString(filePath);
            JsonObject root = Json.createReader(new StringReader(content)).readObject();
            JsonArray usersArray = root.getJsonArray("users");
            if (usersArray == null) return;

            List<User> loadedUsers = new ArrayList<>();
            for (JsonValue userValue : usersArray) {
                JsonObject userNode = userValue.asJsonObject();
                User user = userFromJson(userNode);
                if (user != null) {
                    loadedUsers.add(user);
                    accountManager.addUser(user);
                }
            }

            int i = 0;
            for (JsonValue userValue : usersArray) {
                JsonObject userNode    = userValue.asJsonObject();
                JsonArray followingArr = userNode.getJsonArray("following");
                if (followingArr != null) {
                    for (JsonValue followedValue : followingArr) {
                        String username = ((JsonString) followedValue).getString();
                        User followed   = accountManager.findByUsername(username);
                        if (followed != null && i < loadedUsers.size()) {
                            loadedUsers.get(i).follow(followed);
                        }
                    }
                }
                i++;
            }
        } catch (IOException e) {
            System.out.println("Warning: could not load data. " + e.getMessage());
        }
    }

    private JsonObject userToJson(User user) {
        JsonArrayBuilder activitiesArray = Json.createArrayBuilder();
        for (Running activity : user.getActivities()) {
            activitiesArray.add(activityToJson(activity));
        }

        JsonArrayBuilder followingArray = Json.createArrayBuilder();
        for (User followed : user.getFollowing()) {
            followingArray.add(followed.getUsername());
        }

        return Json.createObjectBuilder()
                .add("name",       user.getName())
                .add("username",   user.getUsername())
                .add("password",   user.getPassword())
                .add("vo2Max",     user.getVo2Max())
                .add("activities", activitiesArray)
                .add("following",  followingArray)
                .build();
    }

    private User userFromJson(JsonObject node) {
        try {
            String name     = node.getString("name");
            String username = node.getString("username");
            String password = node.getString("password");
            double vo2Max   = node.getJsonNumber("vo2Max").doubleValue();

            if (name.isBlank() || username.isBlank() || password.isBlank() || vo2Max < 0) {
                System.out.println("Warning: skipping invalid user in file.");
                return null;
            }

            User user = new User(name, username, password, vo2Max);

            JsonArray activitiesArray = node.getJsonArray("activities");
            if (activitiesArray != null) {
                for (JsonValue activityValue : activitiesArray) {
                    Running activity = activityFromJson(activityValue.asJsonObject());
                    if (activity != null) {
                        user.addActivity(activity);
                    }
                }
            }

            return user;
        } catch (Exception e) {
            System.out.println("Warning: skipping invalid user. " + e.getMessage());
            return null;
        }
    }

    private JsonObject activityToJson(Running activity) {
        JsonArrayBuilder pathArray = Json.createArrayBuilder();
        for (Coordinate c : activity.getRoute().getPath()) {
            pathArray.add(Json.createObjectBuilder()
                    .add("x", c.getX())
                    .add("y", c.getY())
                    .build());
        }

        return Json.createObjectBuilder()
                .add("name",         activity.getName())
                .add("averageSpeed", activity.getAverageSpeed())
                .add("startTime",    activity.getStartTime().toString())
                .add("path",         pathArray)
                .build();
    }

    private Running activityFromJson(JsonObject node) {
        try {
            String name         = node.getString("name");
            double averageSpeed = node.getJsonNumber("averageSpeed").doubleValue();
            LocalDateTime start = LocalDateTime.parse(node.getString("startTime"));

            JsonArray pathArray   = node.getJsonArray("path");
            List<Coordinate> path = new ArrayList<>();
            if (pathArray != null) {
                for (JsonValue coordValue : pathArray) {
                    JsonObject coordNode = coordValue.asJsonObject();
                    int x = coordNode.getInt("x");
                    int y = coordNode.getInt("y");
                    path.add(new Coordinate(x, y));
                }
            }

            if (path.isEmpty()) return null;

            if (name.isBlank() || averageSpeed < 0) {
                System.out.println("Warning: skipping invalid activity.");
                return null;
            }

            Route route = new Route(path);
            return new Running(name, averageSpeed, start, route);
        } catch (Exception e) {
            System.out.println("Warning: skipping invalid activity. " + e.getMessage());
            return null;
        }
    }
}