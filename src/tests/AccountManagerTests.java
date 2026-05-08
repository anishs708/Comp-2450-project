package tests;

import logic.AccountManager;
import model.User;
import exceptions.DuplicateUsernameException;
import exceptions.UserNotFoundException;

public class AccountManagerTests implements TestSuite {

    @Override
    public String name() {
        return "AccountManager Tests";
    }

    @Override
    public TestResults runTests() {
        TestResults results = new TestResults();
        runTest(() -> testAddUser(results));
        runTest(() -> testDuplicateUsername(results));
        runTest(() -> testFindByUsername(results));
        runTest(() -> testFindByUsernameNotFound(results));
        runTest(() -> testAuthenticate(results));
        runTest(() -> testAuthenticateWrongPassword(results));
        runTest(() -> testAuthenticateUserNotFound(results));
        runTest(() -> testGetAllUsers(results));
        return results;
    }

    private void testAddUser(TestResults results) {
        AccountManager manager = new AccountManager();
        User user = new User("Alice", "alice", "password123", 45.0);
        manager.addUser(user);
        results.pass("adding a user should not throw");
    }

    private void testDuplicateUsername(TestResults results) {
        AccountManager manager = new AccountManager();
        User user1 = new User("Alice", "alice", "password123", 45.0);
        User user2 = new User("Alice Two", "alice", "password456", 50.0);
        try {
            manager.addUser(user1);
            manager.addUser(user2);
            results.fail("duplicate username should throw DuplicateUsernameException");
        } catch (DuplicateUsernameException e) {
            results.pass("correctly threw DuplicateUsernameException for duplicate username");
        }
    }

    private void testFindByUsername(TestResults results) {
        AccountManager manager = new AccountManager();
        User user = new User("Alice", "alice", "password123", 45.0);
        manager.addUser(user);
        User found = manager.findByUsername("alice");
        if (found != null && found.getUsername().equalsIgnoreCase("alice")) {
            results.pass("findByUsername should return the correct user");
        } else {
            results.fail("findByUsername returned wrong or null user");
        }
    }

    private void testFindByUsernameNotFound(TestResults results) {
        AccountManager manager = new AccountManager();
        User found = manager.findByUsername("nobody");
        if (found == null) {
            results.pass("findByUsername should return null for non-existent user");
        } else {
            results.fail("findByUsername should return null but returned a user");
        }
    }

    private void testAuthenticate(TestResults results) {
        AccountManager manager = new AccountManager();
        User user = new User("Alice", "alice", "password123", 45.0);
        manager.addUser(user);
        User authenticated = manager.authenticate("alice", "password123");
        if (authenticated != null && authenticated.getUsername().equalsIgnoreCase("alice")) {
            results.pass("authenticate should return the correct user");
        } else {
            results.fail("authenticate returned wrong or null user");
        }
    }

    private void testAuthenticateWrongPassword(TestResults results) {
        AccountManager manager = new AccountManager();
        User user = new User("Alice", "alice", "password123", 45.0);
        manager.addUser(user);
        try {
            manager.authenticate("alice", "wrongpassword");
            results.fail("wrong password should throw UserNotFoundException");
        } catch (UserNotFoundException e) {
            results.pass("correctly threw UserNotFoundException for wrong password");
        }
    }

    private void testAuthenticateUserNotFound(TestResults results) {
        AccountManager manager = new AccountManager();
        try {
            manager.authenticate("nobody", "password123");
            results.fail("non-existent user should throw UserNotFoundException");
        } catch (UserNotFoundException e) {
            results.pass("correctly threw UserNotFoundException for non-existent user");
        }
    }

    private void testGetAllUsers(TestResults results) {
        AccountManager manager = new AccountManager();
        User user1 = new User("Alice", "alice", "password123", 45.0);
        User user2 = new User("Bob", "bob", "password456", 50.0);
        manager.addUser(user1);
        manager.addUser(user2);
        if (manager.getAllUsers().size() == 2) {
            results.pass("getAllUsers should return 2 users");
        } else {
            results.fail("getAllUsers should return 2 but got " + manager.getAllUsers().size());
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