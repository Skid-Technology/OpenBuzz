package org.stellardev.anticheat.data;

@FunctionalInterface
public interface PacketCallback<T> {
    void handle(T value);
}
