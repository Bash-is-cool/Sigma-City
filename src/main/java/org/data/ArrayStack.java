package org.data;

/**
 * A generic implementation of a Stack data structure using an underlying array.
 * This implementation provides Last-In-First-Out (LIFO) functionality and
 * automatically resizes the internal array when capacity is reached.
 *
 * @param <T> the type of elements held in this stack
 */
public class ArrayStack<T> implements StackInterface<T> {

    /** Index of the top element in the stack. Initialized to -1 for an empty stack. */
    private int top = -1;

    /** Internal array storage for stack elements. */
    private T[] stack = (T[]) new Object[15];

    /**
     * Constructs an empty ArrayStack with an initial capacity of 15.
     */
    public ArrayStack() {
    }

    /**
     * Returns the number of elements currently in the stack.
     * @return the number of elements
     */
    public int size() {
        return top + 1;
    }

    /**
     * Checks if the stack is empty.
     * @return true if the stack contains no elements, false otherwise
     */
    public boolean empty() {
        return (top == -1);
    }

    /**
     * Looks at the object at the top of this stack without removing it.
     * @return the object at the top of the stack
     * @throws StackUnderflowException if the stack is empty
     */
    public T peek() throws StackUnderflowException {
        if (empty()) {
            throw new StackUnderflowException();
        }
        return stack[top];
    }

    /**
     * Removes the object at the top of this stack and returns that object.
     * To prevent memory leaks, the reference in the internal array is set to null.
     * @return the object at the top of the stack
     * @throws StackUnderflowException if the stack is empty
     */
    public T pop() throws StackUnderflowException {
        if (empty()) {
            throw new StackUnderflowException();
        }
        T item = stack[top];
        stack[top] = null; // Help Garbage Collector
        top--;
        return item;
    }

    /**
     * Pushes an item onto the top of this stack.
     * If the internal array is full, it automatically resizes to double its current length.
     * @param item the item to be pushed onto the stack
     * @return the item argument
     */
    public T push(T item) {
        if (top == stack.length - 1) {
            resizeArray();
        }
        stack[++top] = item;
        return item;
    }

    /**
     * Removes all elements from the stack.
     * Iteratively nullifies references to ensure proper memory management.
     */
    public void clear() {
        while (top >= 0) {
            stack[top] = null;
            top--;
        }
    }

    /**
     * Returns the 1-based position where an object is on this stack.
     * If the object occurs as an item in this stack, this method returns the
     * distance from the top of the stack of the occurrence nearest the top.
     * @param o the desired object
     * @return the 1-based position from the top of the stack, or -1 if not found
     */
    public int search(Object o) {
        for (int i = top; i >= 0; i--) {
            if (stack[i] == null) {
                if (o == null) {
                    return top - i + 1;
                }
            } else if (stack[i].equals(o)) {
                return top - i + 1;
            }
        }
        return -1;
    }

    /**
     * Doubles the size of the internal array when capacity is reached.
     * This ensures the stack can grow dynamically to accommodate more elements.
     */
    private void resizeArray() {
        T[] newArray = (T[]) new Object[stack.length * 2];
        System.arraycopy(stack, 0, newArray, 0, stack.length);
        stack = newArray;
    }
}