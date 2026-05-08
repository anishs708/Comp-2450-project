package logic;
import ca.umanitoba.cs.comp2450.stack.Stack;
import com.google.common.base.Preconditions;

public class LinkedStack<T> implements ca.umanitoba.cs.comp2450.stack.Stack<T> {

    private static class Node<T> {
        private final T data;
        private Node<T> next;

        private Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> top;
    private int size;

    public LinkedStack() {
        this.top  = null;
        this.size = 0;
        checkInvariant();
    }

    private void checkInvariant() {
        if (size < 0)
            throw new IllegalStateException("size must be >= 0");
        if (size == 0 && top != null)
            throw new IllegalStateException("top must be null when size is 0");
        if (size > 0 && top == null)
            throw new IllegalStateException("top must not be null when size > 0");
    }

    @Override
    public void push(T item) {
        Preconditions.checkNotNull(item, "item must not be null");
        int oldSize = size;
        Node<T> node = new Node<>(item);
        node.next = top;
        top = node;
        size++;
        checkInvariant();
        assert size == oldSize + 1 : "postcondition failed: size did not increase by 1";
        assert peek() == item : "postcondition failed: peek does not return pushed item";
    }

    @Override
    public T pop() throws Stack.EmptyStackException {
        if (isEmpty()) throw new Stack.EmptyStackException("cannot pop from an empty stack");
        int oldSize = size;
        T data = top.data;
        top = top.next;
        size--;
        checkInvariant();
        assert size == oldSize - 1 : "postcondition failed: size did not decrease by 1";
        return data;
    }

    @Override
    public T peek() throws Stack.EmptyStackException {
        if (isEmpty()) throw new Stack.EmptyStackException("cannot peek at an empty stack");
        return top.data;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }
}