package com.example.demo;
public class QueueF<T> {
    public int front;
    public int back;
    public int count;
    private int capacity;
    private T[] my_list;

    public QueueF(int sizer) {
        front = 0;
        back = -1;
        count = 0;

        if (sizer < 2) {
            sizer = 2;
        }

        int findPow = 2;
        while (sizer > findPow) {
            findPow *= 2;
        }

        capacity = findPow;
        my_list =  (T[]) new Object[capacity];
    }

    public void push_b(T put) {
        if (count == capacity) {
            int newSize = capacity * 2;
            T[] newList = (T[]) new Object[newSize];

            for (int i = 0; i < count; i++) {
                newList[i] = my_list[(front + i) & (capacity - 1)];
            }
            my_list = null;
            my_list = newList;
            front = 0;
            back = count - 1;
            capacity = newSize;
        }

        back = (back + 1) & (capacity - 1);
        my_list[back] = put;
        count++;
    }

    public T get_h() {
        if (count < 1) {
            throw new IllegalArgumentException("Queue is empty");
        }

        T getVal = my_list[front];
        front = (front + 1) & (capacity - 1);
        count--;

        return getVal;
    }
    public boolean isEmpty(){
        return (count < 1);
    }
    public void reset(){
        back = -1;
        count = 0;
        front = 0;
    }
}