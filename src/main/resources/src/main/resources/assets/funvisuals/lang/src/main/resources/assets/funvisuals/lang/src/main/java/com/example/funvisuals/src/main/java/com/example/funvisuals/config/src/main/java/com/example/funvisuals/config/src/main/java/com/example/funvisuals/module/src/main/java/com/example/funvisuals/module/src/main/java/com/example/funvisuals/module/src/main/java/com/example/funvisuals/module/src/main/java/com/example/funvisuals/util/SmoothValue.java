package com.example.funvisuals.util;

/** Экспоненциальная интерполяция, не зависит от FPS. */
public final class SmoothValue {

    private float value;
    private long lastNanos = System.nanoTime();

    public void update(float target, float speed) {
        long now = System.nanoTime();
        float dt = Math.min((now - lastNanos) / 1_000_000_000f, 0.1f);
        lastNanos = now;

        float k = 1f - (float) Math.exp(-speed * dt);
        value += (target - value) * k;
    }

    public float get() {
        return value;
    }
}
