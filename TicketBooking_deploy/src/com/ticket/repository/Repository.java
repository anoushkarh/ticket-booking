package com.ticket.repository;

/** Generic array-backed store that acts as the "database". */
public class Repository<T> {
    private Object[] items = new Object[4];
    private int size;

    public void add(T item) {
        if (size == items.length) {
            Object[] bigger = new Object[size * 2];
            for (var i = 0; i < size; i++) bigger[i] = items[i];
            items = bigger;
        }
        items[size++] = item;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) { return (T) items[index]; }

    public void remove(T item) {
        for (var i = 0; i < size; i++) {
            if (items[i] == item) {
                for (var j = i; j < size - 1; j++) items[j] = items[j + 1];
                items[--size] = null;
                return;
            }
        }
    }

    public int size() { return size; }
}
