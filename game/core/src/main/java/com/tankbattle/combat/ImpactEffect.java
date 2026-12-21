package com.tankbattle.combat;

public class ImpactEffect {
    private static final float DURATION = 0.18f;

    private final float x;
    private final float y;
    private float remainingTime = DURATION;

    public ImpactEffect(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void update(float deltaTime) {
        remainingTime = Math.max(0f, remainingTime - deltaTime);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getProgress() {
        return 1f - remainingTime / DURATION;
    }

    public boolean isActive() {
        return remainingTime > 0f;
    }
}
