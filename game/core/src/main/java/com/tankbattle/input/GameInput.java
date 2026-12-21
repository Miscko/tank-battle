package com.tankbattle.input;

public record GameInput(
    float movementX,
    float movementY,
    boolean shooting,
    boolean pausePressed,
    boolean restartPressed
) {
}
