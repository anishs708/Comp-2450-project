package ui;

import exceptions.*;
import logic.AccountManager;
import logic.FeedManager;
import logic.PathFinder;
import model.*;
import persistence.UserPersistence;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class REPL {
    private static final DateTimeFormatter DT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner scanner;
    private final ExerciseTracker tracker;
    private final FeedManager feedManager;
    private final UserPersistence persistence;
    private User currentUser;

    public REPL(ExerciseTracker tracker, UserPersistence persistence) {
        this.scanner     = new Scanner(System.in);
        this.tracker     = tracker;
        this.feedManager = new FeedManager();
        this.persistence = persistence;
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim().toUpperCase();
            switch (input) {
                case "HELP"            -> printHelp();
                case "CREATE ACCOUNT"  -> createAccount();
                case "SIGN IN"         -> signIn();
                case "SIGN OUT"        -> signOut();
                case "UPDATE PROFILE"  -> updateProfile();
                case "VIEW FEED"       -> viewFeed();
                case "FOLLOW"          -> followUser();
                case "ADD ACTIVITY"    -> addActivity();
                case "ADD OBSTACLE"    -> addObstacle();
                case "FIND ROUTE"      -> findRoute();
                case "SHOW MAP"        -> showMap(null);
                case "SHOW OBSTACLES"  -> showObstacles();
                case "SHOW ACTIVITIES" -> showActivities();
                case "REMOVE ACTIVITY" -> removeActivity();
                case "REMOVE OBSTACLE" -> removeObstacle();
                case "EXIT", "QUIT"    -> { System.out.println("Goodbye!"); running = false; }
                default -> System.out.println("Unknown command. Type HELP to see available commands.");
            }
        }
    }

    private void createAccount() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Choose a username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Choose a password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Enter your VO2Max (or 0 if unknown): ");
        String vo2Input = scanner.nextLine().trim();

        if (name.isBlank()) {
            System.out.println("Error: Name cannot be empty. Please try again.");
            return;
        }
        if (username.isBlank()) {
            System.out.println("Error: Username cannot be empty. Please try again.");
            return;
        }
        if (password.isBlank()) {
            System.out.println("Error: Password cannot be empty. Please try again.");
            return;
        }

        double vo2;
        try {
            vo2 = Double.parseDouble(vo2Input);
            if (vo2 < 0) {
                System.out.println("Error: VO2Max cannot be negative. Please try again.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: VO2Max must be a number. Please try again.");
            return;
        }

        try {
            User user = new User(name, username, password, vo2);
            tracker.getAccountManager().addUser(user);
            currentUser = user;
            persistence.save(tracker.getAccountManager());
            System.out.println("Account created! Welcome, " + name + "!");
        } catch (DuplicateUsernameException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void signIn() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Error: Username and password cannot be empty. Please try again.");
            return;
        }

        try {
            currentUser = tracker.getAccountManager().authenticate(username, password);
            System.out.println("Welcome back, " + currentUser.getName() + "!");
        } catch (UserNotFoundException e) {
            System.out.println("Error: Incorrect username or password. Please try again.");
        }
    }

    private void signOut() {
        if (currentUser == null) {
            System.out.println("You are not signed in.");
            return;
        }
        System.out.println("Signed out. Goodbye, " + currentUser.getName() + "!");
        currentUser = null;
    }

    private void updateProfile() {
        if (!requireSignIn()) return;
        System.out.print("Enter new name (current: " + currentUser.getName() + "): ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter new password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Enter new VO2Max (current: " + currentUser.getVo2Max() + "): ");
        String vo2Input = scanner.nextLine().trim();

        if (name.isBlank()) {
            System.out.println("Error: Name cannot be empty. Please try again.");
            return;
        }
        if (password.isBlank()) {
            System.out.println("Error: Password cannot be empty. Please try again.");
            return;
        }

        double vo2;
        try {
            vo2 = Double.parseDouble(vo2Input);
            if (vo2 < 0) {
                System.out.println("Error: VO2Max cannot be negative. Please try again.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: VO2Max must be a number. Please try again.");
            return;
        }

        currentUser.updateProfile(name, password, vo2);
        persistence.save(tracker.getAccountManager());
        System.out.println("Profile updated successfully!");
    }

    private void viewFeed() {
        if (!requireSignIn()) return;
        List<Running> feed = feedManager.getFeed(currentUser);
        if (feed.isEmpty()) {
            System.out.println("No activities in your feed yet. Add some activities or follow other users!");
            return;
        }
        System.out.println("\nYour Feed ");
        for (Running a : feed) {
            System.out.println("  " + ActivityPrinter.format(a));
        }
    }

    private void followUser() {
        if (!requireSignIn()) return;
        System.out.print("Enter username to follow: ");
        String username = scanner.nextLine().trim();

        if (username.isBlank()) {
            System.out.println("Error: Username cannot be empty. Please try again.");
            return;
        }
        if (username.equalsIgnoreCase(currentUser.getUsername())) {
            System.out.println("Error: You cannot follow yourself.");
            return;
        }

        User target = tracker.getAccountManager().findByUsername(username);
        if (target == null) {
            System.out.println("Error: User '" + username + "' not found. Please check the username and try again.");
            return;
        }
        if (currentUser.getFollowing().contains(target)) {
            System.out.println("You are already following " + username + ".");
            return;
        }

        currentUser.follow(target);
        persistence.save(tracker.getAccountManager());
        System.out.println("You are now following " + target.getName() + "!");
    }

    private void addActivity() {
        if (!requireSignIn()) return;

        System.out.print("Enter activity name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("Error: Activity name cannot be empty. Please try again.");
            return;
        }

        System.out.print("Enter average speed (units/hour e.g. 10.0): ");
        double speed;
        try {
            speed = Double.parseDouble(scanner.nextLine().trim());
            if (speed < 0) {
                System.out.println("Error: Speed cannot be negative. Please try again.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Speed must be a number. Please try again.");
            return;
        }

        System.out.print("Enter start date/time (yyyy-MM-dd HH:mm): ");
        LocalDateTime startTime;
        try {
            startTime = LocalDateTime.parse(scanner.nextLine().trim(), DT_FORMAT);
        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date format. Please use yyyy-MM-dd HH:mm (e.g. 2026-03-10 07:00).");
            return;
        }

        Route route = chooseRoute();
        if (route == null) return;

        try {
            Running activity = new Running(name, speed, startTime, route);
            currentUser.addActivity(activity);
            persistence.save(tracker.getAccountManager());
            System.out.println("Activity added: " + ActivityPrinter.format(activity));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Could not add activity. " + e.getMessage());
        }
    }

    private Route chooseRoute() {
        System.out.println("Route options:");
        System.out.println("  1. Enter route manually");
        System.out.println("  2. Use a previous route");
        System.out.print("Choose (1 or 2): ");
        String choice = scanner.nextLine().trim();

        if (choice.equals("2")) {
            List<Running> activities = currentUser.getActivities();
            if (activities.isEmpty()) {
                System.out.println("No previous activities found. Please enter route manually.");
                return enterRouteManually();
            }
            System.out.println("Your previous activities:");
            for (Running a : activities) {
                System.out.println("  " + ActivityPrinter.format(a));
            }
            System.out.print("Enter activity ID to reuse its route: ");
            try {
                int id = Integer.parseInt(scanner.nextLine().trim());
                Running selected = currentUser.findActivityById(id);
                if (selected == null) {
                    System.out.println("Error: Activity ID " + id + " not found. Please enter route manually.");
                    return enterRouteManually();
                }
                System.out.println("Reusing route from: " + selected.getName());
                return selected.getRoute();
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid integer ID. Entering route manually.");
                return enterRouteManually();
            }
        }
        return enterRouteManually();
    }

    private Route enterRouteManually() {
        System.out.println("Enter route coordinates one per line (x y). Type DONE when finished.");
        List<Coordinate> path = new ArrayList<>();
        while (true) {
            System.out.print("  Point " + (path.size() + 1) + ": ");
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("DONE")) break;
            int[] xy = parseXY(line);
            if (xy == null) {
                System.out.println("Error: Please enter coordinates as two integers separated by a space (e.g. 3 5).");
                continue;
            }
            try {
                path.add(new Coordinate(xy[0], xy[1]));
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage() + ". Please try again.");
            }
        }
        if (path.isEmpty()) {
            System.out.println("Error: Route must have at least one coordinate.");
            return null;
        }
        try {
            return new Route(path);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid route. " + e.getMessage());
            return null;
        }
    }

    private void removeActivity() {
        if (!requireSignIn()) return;
        showActivities();
        System.out.print("Enter activity ID to remove: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (currentUser.removeActivity(id)) {
                System.out.println("Activity removed.");
            } else {
                System.out.println("Error: No activity found with ID " + id + ". Please check the ID and try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid integer ID.");
        }
    }

    private void addObstacle() {
        if (!requireSignIn()) return;
        System.out.println("Obstacle types: ROCK, TREE, BUSH, PUDDLE");
        System.out.print("Enter obstacle type: ");
        ObstacleType type;
        try {
            type = ObstacleType.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid obstacle type. Please choose from ROCK, TREE, BUSH, PUDDLE.");
            return;
        }

        int[] tl = promptXY("Enter top-left corner (x y): ");
        if (tl == null) return;

        System.out.print("Enter obstacle width: ");
        int w;
        try {
            w = Integer.parseInt(scanner.nextLine().trim());
            if (w < 1) {
                System.out.println("Error: Width must be at least 1. Please try again.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Width must be a whole number. Please try again.");
            return;
        }

        System.out.print("Enter obstacle height: ");
        int h;
        try {
            h = Integer.parseInt(scanner.nextLine().trim());
            if (h < 1) {
                System.out.println("Error: Height must be at least 1. Please try again.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Height must be a whole number. Please try again.");
            return;
        }

        try {
            Coordinate topLeft = new Coordinate(tl[0], tl[1]);
            Obstacle obs = new Obstacle(type, topLeft, w, h);
            tracker.getMap().addObstacle(obs);
            System.out.println("Obstacle added: " + ActivityPrinter.formatObstacle(obs));
        } catch (ObstacleOutOfBoundsException | ObstacleOverlapException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + ". Please try again.");
        }
    }

    private void removeObstacle() {
        if (!requireSignIn()) return;
        showObstacles();
        System.out.print("Enter obstacle ID to remove: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (tracker.getMap().removeObstacle(id)) {
                System.out.println("Obstacle removed.");
            } else {
                System.out.println("Error: No obstacle found with ID " + id + ". Please check the ID and try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid integer ID.");
        }
    }

    private void findRoute() {
        if (!requireSignIn()) return;

        int[] startXY = promptXY("Enter start coordinate (x y): ");
        if (startXY == null) return;
        int[] endXY = promptXY("Enter end coordinate (x y): ");
        if (endXY == null) return;

        Coordinate start, end;
        try {
            start = new Coordinate(startXY[0], startXY[1]);
            end   = new Coordinate(endXY[0], endXY[1]);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + ". Coordinates must be >= 0.");
            return;
        }

        if (!tracker.getMap().getGrid().contains(start) || !tracker.getMap().getGrid().contains(end)) {
            System.out.println("Error: Coordinates must be within the map bounds. Please try again.");
            return;
        }

        System.out.println("Route mode:");
        System.out.println("  1. Use only my own routes");
        System.out.println("  2. Use all routes from my feed");
        System.out.print("Choose (1 or 2): ");
        String choice = scanner.nextLine().trim();

        List<Running> routes;
        if (choice.equals("1")) {
            routes = currentUser.getActivities();
        } else if (choice.equals("2")) {
            routes = currentUser.getFeed();
        } else {
            System.out.println("Error: Please enter 1 or 2.");
            return;
        }

        if (routes.isEmpty()) {
            System.out.println("Error: No routes available to search through. Add some activities first.");
            return;
        }

        try {
            PathFinder pathFinder = new PathFinder(tracker.getMap());
            List<Coordinate> path = pathFinder.findPath(start, end, routes);
            System.out.println("\nPath found!");
            System.out.print("Route: ");
            for (Coordinate c : path) {
                System.out.print(c + " ");
            }
            System.out.println();
            showMap(new Route(path));
        } catch (NoPathFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Could not create route from found path. " + e.getMessage());
        }
    }

    private void showMap(Route highlight) {
        Grid grid = tracker.getMap().getGrid();
        int W = grid.getWidth(), H = grid.getHeight();
        char[][] display = new char[H][W];
        for (char[] row : display) Arrays.fill(row, '.');

        for (Obstacle obs : tracker.getMap().getObstacles()) {
            int ox = obs.getTopLeft().getX(), oy = obs.getTopLeft().getY();
            for (int dy = 0; dy < obs.getHeight(); dy++) {
                for (int dx = 0; dx < obs.getWidth(); dx++) {
                    int gx = ox + dx, gy = oy + dy;
                    if (gx < W && gy < H) display[gy][gx] = '*';
                }
            }
        }

        if (highlight != null) {
            for (Coordinate c : highlight.getPath()) {
                if (c.getX() < W && c.getY() < H) display[c.getY()][c.getX()] = '>';
            }
        } else if (currentUser != null) {
            for (Running act : currentUser.getActivities()) {
                for (Coordinate c : act.getRoute().getPath()) {
                    if (c.getX() < W && c.getY() < H) display[c.getY()][c.getX()] = '>';
                }
            }
        }

        System.out.println("MAP LEGEND: '.' = empty  '>' = route  '*' = obstacle\n");
        System.out.print("   ");
        for (int x = 0; x < W; x++) System.out.printf("%2d", x);
        System.out.println();
        for (int y = 0; y < H; y++) {
            System.out.printf("%2d  ", y);
            for (int x = 0; x < W; x++) System.out.print(display[y][x] + " ");
            System.out.println();
        }
    }

    private void showObstacles() {
        List<Obstacle> obs = tracker.getMap().getObstacles();
        if (obs.isEmpty()) {
            System.out.println("No obstacles on the map.");
            return;
        }
        System.out.println("\nObstacles");
        for (Obstacle o : obs) {
            System.out.println("  " + ActivityPrinter.formatObstacle(o));
        }
    }

    private void showActivities() {
        if (!requireSignIn()) return;
        List<Running> acts = currentUser.getActivities();
        if (acts.isEmpty()) {
            System.out.println("No activities recorded yet.");
            return;
        }
        System.out.println("\nYour Activities ");
        for (Running a : acts) {
            System.out.println("  " + ActivityPrinter.format(a));
        }
    }

    private boolean requireSignIn() {
        if (currentUser == null) {
            System.out.println("You need to sign in first. Use CREATE ACCOUNT or SIGN IN.");
            return false;
        }
        return true;
    }

    private int[] parseXY(String input) {
        try {
            String[] parts = input.trim().split("\\s+");
            if (parts.length < 2) return null;
            return new int[]{ Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) };
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int[] promptXY(String prompt) {
        System.out.print(prompt);
        int[] xy = parseXY(scanner.nextLine().trim());
        if (xy == null) {
            System.out.println("Error: Please enter coordinates as two integers separated by a space (e.g. 3 5).");
            return null;
        }
        return xy;
    }

    private void printHelp() {
        System.out.println(""" 
            EXERCISE TRACKER HELP
            
            *Account
              CREATE       Create account
              SIGN IN      Sign in
              SIGN OUT     Sign out
              UPDATE       Update profile
            
            *Social
              FEED         View activity feed
              FOLLOW       Follow user
            
            *Activities
              ADD ACT      Add activity
              SHOW ACT     View activities
              REMOVE ACT   Remove activity
            
            *Map
              ADD OBS      Add obstacle
              SHOW MAP     Display map
              SHOW OBS     List obstacles
              REMOVE OBS   Remove obstacle
              ROUTE        Find route
            
            *Other
              HELP         Show this menu
              EXIT         Quit program
                """);
    }

    private void printBanner() {
        System.out.println("""
            Exercise Tracker

            Run. Track. Improve.
            Type HELP to begin.
                """);
    }
}