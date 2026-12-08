package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();

    // Screen dimensions
    private static final float WIDTH = 360;
    private static final float HEIGHT = 640;
    private static final float GROUND = 600;

    // Bird settings
    private static final float BIRD_X = 90;
    private static final float RADIUS = 14;

    private float birdY = 300;
    private float velocity = 0;

    // Physics settings
    private static final float GRAVITY = 900;
    private static final float JUMP = -320;

    // Pipe settings
    private static final float PIPE_WIDTH = 65;
    private static final float PIPE_GAP = 185;
    private static final float PIPE_SPEED = 125;
    private static final float PIPE_DISTANCE = 220;

    private final ArrayList<Pipe> pipes = new ArrayList<>();

    private int score = 0;
    private int bestScore = 0;

    // Game states
    private static final int READY = 0;
    private static final int PLAYING = 1;
    private static final int GAME_OVER = 2;

    private int state = READY;
    private long lastTime = 0;

    // Represents a pair of pipes
    private static class Pipe {

        float x;
        float gapTop;
        boolean scored = false;

        Pipe(float x, float gapTop) {
            this.x = x;
            this.gapTop = gapTop;
        }
    }

    public GameView(Context context) {
        super(context);
        resetGame();
    }

    // Reset the game
    private void resetGame() {

        birdY = 300;
        velocity = 0;
        score = 0;
        state = READY;
        lastTime = 0;

        pipes.clear();

        addPipe(390);
        addPipe(610);
    }

    // Generate a pipe with a random gap
    private void addPipe(float x) {

        float gapTop = 90 + random.nextFloat() * 230;

        pipes.add(new Pipe(x, gapTop));
    }

    // Update game logic
    private void update(float dt) {

        if (state != PLAYING) {
            return;
        }

        // Apply gravity using GameRules
        velocity = GameRules.updateVelocity(
                velocity, GRAVITY, dt
        );

        birdY = GameRules.updatePosition(
                birdY, velocity, dt
        );

        // Check ground and ceiling collision
        if (GameRules.boundaryCollision(
                birdY, RADIUS, GROUND)) {

            gameOver();
            return;
        }

        // Update pipes
        for (Pipe pipe : pipes) {

            pipe.x -= PIPE_SPEED * dt;

            // Check pipe collision
            if (GameRules.pipeCollision(
                    BIRD_X,
                    birdY,
                    RADIUS,
                    pipe.x,
                    PIPE_WIDTH,
                    pipe.gapTop,
                    PIPE_GAP)) {

                gameOver();
                return;
            }

            // Check if the bird passed the pipe
            if (GameRules.shouldScore(
                    pipe.x,
                    PIPE_WIDTH,
                    BIRD_X,
                    RADIUS,
                    pipe.scored)) {

                pipe.scored = true;
                score++;

                bestScore = Math.max(bestScore, score);
            }
        }

        // Remove pipes outside the screen
        if (!pipes.isEmpty() &&
                pipes.get(0).x + PIPE_WIDTH < 0) {

            pipes.remove(0);
        }

        // Generate new pipes
        if (pipes.isEmpty()) {

            addPipe(WIDTH);

        } else {

            Pipe last = pipes.get(pipes.size() - 1);

            if (last.x < WIDTH - PIPE_DISTANCE) {

                addPipe(last.x + PIPE_DISTANCE);
            }
        }
    }

    // End the game
    private void gameOver() {

        state = GAME_OVER;
        bestScore = Math.max(bestScore, score);
    }

    // Main rendering loop
    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        long now = System.nanoTime();

        float dt = lastTime == 0 ? 0 :
                Math.min(
                        (now - lastTime) / 1000000000f,
                        0.033f
                );

        lastTime = now;

        update(dt);

        canvas.save();

        canvas.scale(
                getWidth() / WIDTH,
                getHeight() / HEIGHT
        );

        drawBackground(canvas);
        drawPipes(canvas);
        drawGround(canvas);
        drawBird(canvas);

        // Display current score
        drawText(canvas, String.valueOf(score), 70, 38);

        // Start screen
        if (state == READY) {

            drawText(canvas, "FLAPPY BIRD", 210, 32);
            drawText(canvas, "Tap to Start", 250, 20);
        }

        // Game over screen
        if (state == GAME_OVER) {

            drawGameOver(canvas);
        }

        canvas.restore();

        // Request the next frame
        if (state == PLAYING) {

            postInvalidateOnAnimation();
        }
    }

    // Draw background
    private void drawBackground(Canvas canvas) {

        canvas.drawColor(Color.rgb(118, 203, 213));

        // Clouds
        paint.setColor(Color.rgb(230, 247, 250));

        canvas.drawOval(20, 100, 85, 125, paint);
        canvas.drawOval(45, 85, 105, 125, paint);
        canvas.drawOval(75, 105, 135, 125, paint);

        canvas.drawOval(230, 160, 290, 185, paint);
        canvas.drawOval(255, 145, 315, 185, paint);
        canvas.drawOval(285, 165, 345, 185, paint);
    }

    // Draw pipes
    private void drawPipes(Canvas canvas) {

        for (Pipe pipe : pipes) {

            paint.setColor(Color.rgb(65, 170, 55));

            // Upper pipe
            canvas.drawRect(
                    pipe.x,
                    0,
                    pipe.x + PIPE_WIDTH,
                    pipe.gapTop,
                    paint
            );

            // Lower pipe
            canvas.drawRect(
                    pipe.x,
                    pipe.gapTop + PIPE_GAP,
                    pipe.x + PIPE_WIDTH,
                    GROUND,
                    paint
            );

            // Pipe edges
            paint.setColor(Color.rgb(40, 120, 35));

            canvas.drawRect(
                    pipe.x,
                    pipe.gapTop - 12,
                    pipe.x + PIPE_WIDTH,
                    pipe.gapTop,
                    paint
            );

            canvas.drawRect(
                    pipe.x,
                    pipe.gapTop + PIPE_GAP,
                    pipe.x + PIPE_WIDTH,
                    pipe.gapTop + PIPE_GAP + 12,
                    paint
            );
        }
    }

    // Draw ground
    private void drawGround(Canvas canvas) {

        paint.setColor(Color.rgb(220, 195, 130));

        canvas.drawRect(
                0, GROUND, WIDTH, HEIGHT, paint
        );

        paint.setColor(Color.rgb(90, 180, 65));

        canvas.drawRect(
                0, GROUND, WIDTH, GROUND + 6, paint
        );
    }

    // Draw bird
    private void drawBird(Canvas canvas) {

        canvas.save();

        // Rotate the bird according to its velocity
        float rotation = Math.max(
                -25,
                Math.min(75, velocity * 0.1f)
        );

        canvas.rotate(rotation, BIRD_X, birdY);

        // Bird outline
        paint.setColor(Color.rgb(180, 120, 20));

        canvas.drawCircle(
                BIRD_X, birdY, RADIUS + 1, paint
        );

        // Bird body
        paint.setColor(Color.YELLOW);

        canvas.drawCircle(
                BIRD_X, birdY, RADIUS, paint
        );

        // Wing
        paint.setColor(Color.rgb(255, 180, 30));

        canvas.drawOval(
                BIRD_X - 12,
                birdY - 2,
                BIRD_X + 2,
                birdY + 8,
                paint
        );

        // Eye
        paint.setColor(Color.WHITE);

        canvas.drawCircle(
                BIRD_X + 6,
                birdY - 5,
                5,
                paint
        );

        // Pupil
        paint.setColor(Color.BLACK);

        canvas.drawCircle(
                BIRD_X + 8,
                birdY - 5,
                2,
                paint
        );

        // Beak
        paint.setColor(Color.rgb(255, 140, 0));

        canvas.drawRect(
                BIRD_X + 10,
                birdY,
                BIRD_X + 18,
                birdY + 5,
                paint
        );

        canvas.restore();
    }

    // Draw game over screen
    private void drawGameOver(Canvas canvas) {

        paint.setColor(Color.argb(150, 0, 0, 0));

        canvas.drawRect(
                0, 0, WIDTH, HEIGHT, paint
        );

        drawText(canvas, "GAME OVER", 230, 32);

        drawText(
                canvas,
                "Score: " + score,
                280,
                24
        );

        drawText(
                canvas,
                "Best: " + bestScore,
                315,
                24
        );

        drawText(canvas, "Tap to Restart", 370, 20);
    }

    // Draw centered text
    private void drawText(
            Canvas canvas,
            String text,
            float y,
            float size) {

        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);

        // Text shadow
        paint.setColor(Color.BLACK);

        canvas.drawText(
                text, WIDTH / 2 + 1, y + 2, paint
        );

        // Main text
        paint.setColor(Color.WHITE);

        canvas.drawText(
                text, WIDTH / 2, y, paint
        );

        paint.setFakeBoldText(false);
    }

    // Handle player input
    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_DOWN) {

            if (state == GAME_OVER) {

                resetGame();
            }

            if (state == READY) {

                state = PLAYING;
                lastTime = 0;
            }

            // Make the bird jump
            velocity = JUMP;

            performClick();
            invalidate();

            return true;
        }

        return true;
    }

    @Override
    public boolean performClick() {

        super.performClick();
        return true;
    }
}