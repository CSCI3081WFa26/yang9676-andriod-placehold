package com.example.myapplication;

import org.junit.Test;

import static org.junit.Assert.*;

public class GameRulesTest {

    @Test
    public void testGravity() {
        float result =
                GameRules.updateVelocity(0, 900, 0.1f);

        assertEquals(90f, result, 0.001f);
    }

    @Test
    public void testBirdMovesUp() {
        float result =
                GameRules.updatePosition(300, -320, 0.1f);

        assertEquals(268f, result, 0.001f);
    }

    @Test
    public void testBirdMovesDown() {
        float result =
                GameRules.updatePosition(300, 100, 0.1f);

        assertEquals(310f, result, 0.001f);
    }

    @Test
    public void testGroundCollision() {
        assertTrue(
                GameRules.boundaryCollision(590, 14, 600)
        );
    }

    @Test
    public void testCeilingCollision() {
        assertTrue(
                GameRules.boundaryCollision(10, 14, 600)
        );
    }

    @Test
    public void testNoBoundaryCollision() {
        assertFalse(
                GameRules.boundaryCollision(300, 14, 600)
        );
    }

    @Test
    public void testUpperPipeCollision() {
        assertTrue(
                GameRules.pipeCollision(
                        90, 80, 14,
                        85, 65, 150, 185)
        );
    }

    @Test
    public void testLowerPipeCollision() {
        assertTrue(
                GameRules.pipeCollision(
                        90, 400, 14,
                        85, 65, 150, 185)
        );
    }

    @Test
    public void testSafePassThroughPipe() {
        assertFalse(
                GameRules.pipeCollision(
                        90, 240, 14,
                        85, 65, 150, 185)
        );
    }

    @Test
    public void testPipeFarAway() {
        assertFalse(
                GameRules.pipeCollision(
                        90, 80, 14,
                        300, 65, 150, 185)
        );
    }

    @Test
    public void testScoreAfterPassingPipe() {
        assertTrue(
                GameRules.shouldScore(
                        0, 65, 90, 14, false)
        );
    }

    @Test
    public void testNoDuplicateScore() {
        assertFalse(
                GameRules.shouldScore(
                        0, 65, 90, 14, true)
        );
    }

    @Test
    public void testNoScoreBeforePassingPipe() {
        assertFalse(
                GameRules.shouldScore(
                        80, 65, 90, 14, false)
        );
    }
}