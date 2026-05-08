package tests;

import model.User;
import model.Running;
import model.Route;
import model.Coordinate;

import java.time.LocalDateTime;
import java.util.List;

public class UserTests implements TestSuite {

    @Override
    public String name() {
        return "User Tests";
    }

    @Override
    public TestResults runTests() {
        TestResults results = new TestResults();
        runTest(() -> testUsername(results));
        runTest(() -> testGetName(results));
        runTest(() -> testGetVo2Max(results));
        runTest(() -> testUpdateProfile(results));
        runTest(() -> testFollowUser(results));
        runTest(() -> testFollowSelf(results));
        runTest(() -> testUnfollowUser(results));
        runTest(() -> testAddActivity(results));
        runTest(() -> testRemoveActivity(results));
        runTest(() -> testFindActivityById(results));
        runTest(() -> testFindActivityByName(results));
        runTest(() -> testGetFeed(results));
        return results;
    }

    private User makeUser(String name, String username) {
        return new User(name, username, "password123", 45.0);
    }

    private Route makeRoute() {
        List<Coordinate> path = List.of(
                new Coordinate(0, 0),
                new Coordinate(0, 1),
                new Coordinate(0, 2)
        );
        return new Route(path);
    }

    private Running makeActivity(String name) {
        return new Running(name, 5.0, LocalDateTime.now(), makeRoute());
    }

    private void testUsername(TestResults results) {
        User user = makeUser("Alice", "alice");
        if (user.getUsername().equals("alice")) {
            results.pass("username should be alice");
        } else {
            results.fail("username should be alice but got " + user.getUsername());
        }
    }

    private void testGetName(TestResults results) {
        User user = makeUser("Alice", "alice");
        if (user.getName().equals("Alice")) {
            results.pass("name should be Alice");
        } else {
            results.fail("name should be Alice but got " + user.getName());
        }
    }

    private void testGetVo2Max(TestResults results) {
        User user = makeUser("Alice", "alice");
        if (user.getVo2Max() == 45.0) {
            results.pass("vo2Max should be 45.0");
        } else {
            results.fail("vo2Max should be 45.0 but got " + user.getVo2Max());
        }
    }

    private void testUpdateProfile(TestResults results) {
        User user = makeUser("Alice", "alice");
        user.updateProfile("Alice Updated", "newpassword", 50.0);
        if (user.getName().equals("Alice Updated")
                && user.getPassword().equals("newpassword")
                && user.getVo2Max() == 50.0) {
            results.pass("updateProfile should update name, password and vo2Max");
        } else {
            results.fail("updateProfile did not update correctly");
        }
    }

    private void testFollowUser(TestResults results) {
        User alice = makeUser("Alice", "alice");
        User bob = makeUser("Bob", "bob");
        alice.follow(bob);
        if (alice.getFollowing().contains(bob)) {
            results.pass("alice should be following bob");
        } else {
            results.fail("alice should be following bob but is not");
        }
    }

    private void testFollowSelf(TestResults results) {
        User alice = makeUser("Alice", "alice");
        try {
            alice.follow(alice);
            results.fail("following self should throw an exception");
        } catch (Exception e) {
            results.pass("correctly threw exception when following self");
        }
    }

    private void testUnfollowUser(TestResults results) {
        User alice = makeUser("Alice", "alice");
        User bob = makeUser("Bob", "bob");
        alice.follow(bob);
        alice.unfollow(bob);
        if (!alice.getFollowing().contains(bob)) {
            results.pass("alice should not be following bob after unfollow");
        } else {
            results.fail("alice is still following bob after unfollow");
        }
    }

    private void testAddActivity(TestResults results) {
        User alice = makeUser("Alice", "alice");
        alice.addActivity(makeActivity("Morning Run"));
        if (alice.getActivities().size() == 1) {
            results.pass("addActivity should add the activity");
        } else {
            results.fail("addActivity did not add the activity");
        }
    }

    private void testRemoveActivity(TestResults results) {
        Running.resetIdCounter();
        User alice = makeUser("Alice", "alice");
        alice.addActivity(makeActivity("Morning Run"));
        boolean removed = alice.removeActivity(1);
        if (removed && alice.getActivities().isEmpty()) {
            results.pass("removeActivity should remove the activity");
        } else {
            results.fail("removeActivity did not remove the activity");
        }
    }

    private void testFindActivityById(TestResults results) {
        Running.resetIdCounter();
        User alice = makeUser("Alice", "alice");
        alice.addActivity(makeActivity("Morning Run"));
        Running found = alice.findActivityById(1);
        if (found != null && found.getName().equals("Morning Run")) {
            results.pass("findActivityById should return the correct activity");
        } else {
            results.fail("findActivityById returned wrong or null activity");
        }
    }

    private void testFindActivityByName(TestResults results) {
        User alice = makeUser("Alice", "alice");
        alice.addActivity(makeActivity("Morning Run"));
        Running found = alice.findActivityByName("Morning Run");
        if (found != null && found.getName().equals("Morning Run")) {
            results.pass("findActivityByName should return the correct activity");
        } else {
            results.fail("findActivityByName returned wrong or null activity");
        }
    }

    private void testGetFeed(TestResults results) {
        User alice = makeUser("Alice", "alice");
        User bob = makeUser("Bob", "bob");
        bob.addActivity(makeActivity("Bob's Run"));
        alice.follow(bob);
        if (alice.getFeed().size() == 1) {
            results.pass("getFeed should include followed user's activities");
        } else {
            results.fail("getFeed should have 1 activity but got " + alice.getFeed().size());
        }
    }

    private void runTest(Runnable test) {
        try {
            test.run();
        } catch (Exception e) {
            System.out.println("  CRASH: " + e.getMessage());
        }
    }
}