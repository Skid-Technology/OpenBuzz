package org.stellardev.anticheat.config;

public class ConfigValue<T> {
    private final String path;
    private T value;

    public Class<?> getType() {
        return this.value.getClass();
    }

    public T getValue() {
        return this.value;
    }

    public String getPath() {
        return this.path;
    }

    public ConfigValue(String path, T value) {
        this.path = path;
        this.value = value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
