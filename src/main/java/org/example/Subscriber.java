package org.example;

@FunctionalInterface
interface Subscriber<T> {
    void onEvent(T event);
}
