package tests;

import ca.umanitoba.cs.comp2450.stack.Stack;
import ca.umanitoba.cs.comp2450.stack.impl.*;

public class StackTests implements TestSuite {
    @Override
    public String name() {
        return "Stack Tests";
    }

    @Override
    public TestResults runTests() {
        TestResults results = new TestResults();
        runAllTests(() -> new BadStack1<>(), results);
        runAllTests(() -> new BadStack2<>(), results);
        runAllTests(() -> new BadStack3<>(), results);
        runAllTests(() -> new BadStack4<>(), results);
        runAllTests(() -> new BadStack5<>(), results);
        return results;
    }

    private void runAllTests(StackFactory factory) {
        TestResults results = new TestResults();
        runAllTests(factory, results);
        System.out.println("Passed: " + results.successes() + " / " + results.totalTests());
    }

    private void runAllTests(StackFactory factory, TestResults results) {
        runTest(() -> testIsEmptyOnNewStack(factory, results));
        runTest(() -> testSizeOnNewStack(factory, results));
        runTest(() -> testPushOneItem(factory, results));
        runTest(() -> testPushMultipleItems(factory, results));
        runTest(() -> testPopOneItem(factory, results));
        runTest(() -> testPopMultipleItems(factory, results));
        runTest(() -> testPopEmptyStack(factory, results));
        runTest(() -> testPeekOneItem(factory, results));
        runTest(() -> testPeekEmptyStack(factory, results));
        runTest(() -> testPeekDoesNotRemove(factory, results));
        runTest(() -> testSizeAfterPush(factory, results));
        runTest(() -> testSizeAfterPop(factory, results));
        runTest(() -> testIsEmptyAfterPush(factory, results));
        runTest(() -> testIsEmptyAfterPopAll(factory, results));
        runTest(() -> testPushPopOrder(factory, results));
    }

    private void runTest(Runnable test) {
        try {
            test.run();
        } catch (Exception e) {
            System.out.println("  CRASH: " + e.getMessage());
        }
    }

    private void testIsEmptyOnNewStack(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        assertTrue("isEmpty on new stack should return true", stack.isEmpty(), results);
    }

    private void testIsEmptyAfterPush(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("hello");
        assertFalse("isEmpty after push should return false", stack.isEmpty(), results);
    }

    private void testIsEmptyAfterPopAll(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("hello");
        stack.pop();
        assertTrue("isEmpty after popping all items should return true", stack.isEmpty(), results);
    }

    private void testSizeOnNewStack(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        assertEquals("size on new stack should be 0", 0, stack.size(), results);
    }

    private void testSizeAfterPush(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("a");
        stack.push("b");
        stack.push("c");
        assertEquals("size after 3 pushes should be 3", 3, stack.size(), results);
    }

    private void testSizeAfterPop(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("a");
        stack.push("b");
        stack.pop();
        assertEquals("size after 2 pushes and 1 pop should be 1", 1, stack.size(), results);
    }

    private void testPushOneItem(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("hello");
        assertEquals("after pushing hello, size should be 1", 1, stack.size(), results);
        assertFalse("after pushing hello, isEmpty should be false", stack.isEmpty(), results);
        assertEquals("after pushing hello, peek should return hello", "hello", stack.peek(), results);
    }

    private void testPushMultipleItems(StackFactory factory, TestResults results) {
        Stack<Integer> stack = factory.create();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        assertEquals("after pushing 3 items size should be 3", 3, stack.size(), results);
        assertEquals("peek should return last pushed item 3", 3, (int) stack.peek(), results);
    }

    private void testPopOneItem(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("hello");
        String result = stack.pop();
        assertEquals("pop should return hello", "hello", result, results);
        assertEquals("size after pop should be 0", 0, stack.size(), results);
        assertTrue("isEmpty after pop should be true", stack.isEmpty(), results);
    }

    private void testPopMultipleItems(StackFactory factory, TestResults results) {
        Stack<Integer> stack = factory.create();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        assertEquals("first pop should return 3", 3, (int) stack.pop(), results);
        assertEquals("second pop should return 2", 2, (int) stack.pop(), results);
        assertEquals("third pop should return 1", 1, (int) stack.pop(), results);
        assertTrue("stack should be empty after popping all", stack.isEmpty(), results);
    }

    private void testPopEmptyStack(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        try {
            stack.pop();
            results.fail("pop on empty stack should throw EmptyStackException");
        } catch (Stack.EmptyStackException e) {
            results.pass("pop on empty stack correctly threw EmptyStackException");
        }
    }

    private void testPeekOneItem(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("hello");
        String result = stack.peek();
        assertEquals("peek should return hello", "hello", result, results);
        assertEquals("size should still be 1 after peek", 1, stack.size(), results);
    }

    private void testPeekEmptyStack(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        try {
            stack.peek();
            results.fail("peek on empty stack should throw EmptyStackException");
        } catch (Stack.EmptyStackException e) {
            results.pass("peek on empty stack correctly threw EmptyStackException");
        }
    }

    private void testPeekDoesNotRemove(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("hello");
        stack.peek();
        stack.peek();
        assertEquals("size should still be 1 after two peeks", 1, stack.size(), results);
        assertFalse("isEmpty should be false after two peeks", stack.isEmpty(), results);
    }

    private void testPushPopOrder(StackFactory factory, TestResults results) {
        Stack<String> stack = factory.create();
        stack.push("first");
        stack.push("second");
        stack.push("third");
        assertEquals("pop should return third (LIFO)", "third", stack.pop(), results);
        assertEquals("pop should return second (LIFO)", "second", stack.pop(), results);
        assertEquals("pop should return first (LIFO)", "first", stack.pop(), results);
    }

    private void assertTrue(String message, boolean condition, TestResults results) {
        if (condition) {
            results.pass(message);
        } else {
            results.fail(message + " — expected true but got false");
        }
    }

    private void assertFalse(String message, boolean condition, TestResults results) {
        if (!condition) {
            results.pass(message);
        } else {
            results.fail(message + " — expected false but got true");
        }
    }

    private void assertEquals(String message, Object expected, Object actual, TestResults results) {
        if (expected.equals(actual)) {
            results.pass(message);
        } else {
            results.fail(message + " — expected " + expected + " but got " + actual);
        }
    }

    interface StackFactory {
        Stack create();
    }
}