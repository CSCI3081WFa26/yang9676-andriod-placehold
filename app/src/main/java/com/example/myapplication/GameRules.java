package com.example.myapplication;

public class GameRules {

    public static float updateVelocity(
            float velocity, float gravity, float dt) {
        return velocity + gravity * dt;
    }

    public static float updatePosition(
            float position, float velocity, float dt) {
        return position + velocity * dt;
    }

    public static boolean boundaryCollision(
            float birdY, float radius, float ground) {
        return birdY - radius <= 0 ||
                birdY + radius >= ground;
    }

    public static boolean pipeCollision(
            float birdX, float birdY, float radius,
            float pipeX, float pipeWidth,
            float gapTop, float gapSize) {

        boolean horizontalCollision =
                birdX + radius > pipeX &&
                        birdX - radius < pipeX + pipeWidth;

        boolean verticalCollision =
                birdY - radius < gapTop ||
                        birdY + radius > gapTop + gapSize;

        return horizontalCollision && verticalCollision;
    }

    public static boolean shouldScore(
            float pipeX, float pipeWidth,
            float birdX, float radius, boolean scored) {

        return !scored &&
                pipeX + pipeWidth < birdX - radius;
    }
}