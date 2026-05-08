package tests;

public class TestHarness {
    public static void main(String[] args) {
        TestSuite[] suites = {
                new StackTests(),
                new AccountManagerTests(),
                new UserTests()
        };

        boolean failures = false;

        for (var suite : suites) {
            System.out.println(suite.name() + " --------");
            TestResults results = suite.runTests();

            System.out.printf("Suite tests: %d\n", results.totalTests());
            System.out.printf("\tSuccesses: %d\n", results.successes());
            System.out.printf("\tFailures: %d\n", results.failures());

            if (results.failures() > 0) {
                System.out.println("There were test failures.");
            } else {
                System.out.println("All tests passed!");
            }

            failures = failures || results.failures() > 0;
        }

        System.out.println("Overall Results ------------");
        if (failures) {
            System.out.println("There were test failures.");
        } else {
            System.out.println("All tests passed!");
        }
    }
}