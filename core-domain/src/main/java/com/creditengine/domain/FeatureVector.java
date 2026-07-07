package com.creditengine.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Snapshot of the features computed for a customer at decision time.
 * Stored verbatim alongside the Decision for reproducibility — if a
 * regulator asks why a loan was declined eighteen months ago, this is
 * the exact input the model saw, not a re-derived approximation.
 */
public final class FeatureVector {

    private final Map<String, Double> values = new LinkedHashMap<>();

    public FeatureVector set(String name, double value) {
        values.put(name, value);
        return this;
    }

    public double get(String name) {
        Double v = values.get(name);
        if (v == null) {
            throw new IllegalArgumentException("Missing feature: " + name);
        }
        return v;
    }

    public double getOrDefault(String name, double fallback) {
        return values.getOrDefault(name, fallback);
    }

    public Map<String, Double> asMap() {
        return Map.copyOf(values);
    }

    /** Ordered array matching the trained model's weight vector. */
    public double[] asOrderedArray(String... order) {
        double[] out = new double[order.length];
        for (int i = 0; i < order.length; i++) {
            out[i] = get(order[i]);
        }
        return out;
    }
}
