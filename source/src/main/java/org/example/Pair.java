package org.example;

public class Pair<T> implements Comparable<Pair<T>> {
    private double key;
    private T value;

    public Pair(double key, T value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public int compareTo(Pair<T> other) {
        return Double.compare(other.key, this.key);
    }

    public double getKey() {
        return key;
    }

    public T getValue() {
        return value;
    }
}
