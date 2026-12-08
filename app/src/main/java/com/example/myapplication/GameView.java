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

    // Screen
    private static final float WIDTH = 360;
    private static final float HEIGHT = 640;
    private static final float GROUND = 600;

    // Bird
    private static final float BIRD_X = 90;
    private static final float RADIUS = 14;

    private float birdY = 300;
    private float velocity = 0;

    // Physics
    private static final float GRAVITY = 900;
    private static final float JUMP = -320;

    // Pipes
    private static final float PIPE_WIDTH = 65;
    private static final float PIPE_GAP = 185;
    private static final float PIPE_SPEED = 125;
    private static final float PIPE_DISTANCE = 220;

    private final ArrayList<Pipe> pipes = new ArrayList<>();

    private int score = 0;
    private int bestScore = 0;

    // 0 = Ready, 1 = Playing, 2 = Game Over
    private int state = 0;
    private long lastTime = 0;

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

    private void resetGame() {

        birdY = 300;
        velocity = 0;
        score = 0;
        state = 0;
        lastTime = 0;

        pipes.clear();

        addPipe(390);
        addPipe(610);
    }

    private void addPipe(float x) {

        float gapTop = 90 + random.nextFloat() * 230;

        pipes.add(new Pipe(x, gapTop));
    }

    private void update(float dt) {

        if (state != 1) {
            return;
        }

        // Gravity
        velocity += GRAVITY * dt;
        birdY += velocity * dt;

        // Ground and ceiling collision
        if (birdY - RADIUS <= 0 ||
                birdY + RADIUS >= GROUND) {

            gameOver();
            return;
        }

        // Move pipes
        for (Pipe pipe : pipes) {

            pipe.x -= PIPE_SPEED * dt;

            boolean horizontalCollision =
                    BIRD_X + RADIUS > pipe.x &&
                            BIRD_X - RADIUS < pipe.x + PIPE_WIDTH;

            boolean verticalCollision =
                    birdY - RADIUS < pipe.gapTop ||
                            birdY + RADIUS > pipe.gapTop + PIPE_GAP;

            if (horizontalCollision && verticalCollision) {

                gameOver();
                return;
            }

            // Score
            if (!pipe.scored &&
                    pipe.x + PIPE_WIDTH < BIRD_X - RADIUS) {

                pipe.scored = true;
                score++;
                bestScore = Math.max(bestScore, score);
            }
        }

        // Remove old pipes
        if (!pipes.isEmpty() &&
                pipes.get(0).x + PIPE_WIDTH < 0) {

            pipes.remove(0);
        }

        // Create new pipes
        if (pipes.isEmpty()) {

            addPipe(WIDTH);

        } else {

            Pipe last = pipes.get(pipes.size() - 1);

            if (last.x < WIDTH - PIPE_DISTANCE) {

                addPipe(last.x + PIPE_DISTANCE);
            }
        }
    }

    private void gameOver() {

        state = 2;
        bestScore = Math.max(bestScore, score);
    }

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

        // Sky
        canvas.drawColor(Color.rgb(118, 203, 213));

        // Pipes
        for (Pipe pipe : pipes) {

            paint.setColor(Color.rgb(65, 170, 55));

            canvas.drawRect(
                    pipe.x,
                    0,
                    pipe.x + PIPE_WIDTH,
                    pipe.gapTop,
                    paint
            );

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
                    pipe.x - 4,
                    pipe.gapTop - 12,
                    pipe.x + PIPE_WIDTH + 4,
                    pipe.gapTop,
                    paint
            );

            canvas.drawRect(
                    pipe.x - 4,
                    pipe.gapTop + PIPE_GAP,
                    pipe.x + PIPE_WIDTH + 4,
                    pipe.gapTop + PIPE_GAP + 12,
                    paint
            );
        }

        // Ground
        paint.setColor(Color.rgb(220, 195, 130));

        canvas.drawRect(
                0, GROUND, WIDTH, HEIGHT, paint
        );

        paint.setColor(Color.rgb(90, 180, 65));

        canvas.drawRect(
                0, GROUND, WIDTH, GROUND + 6, paint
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
                BIRD_X + 6, birdY - 5, 5, paint
        );

        paint.setColor(Color.BLACK);

        canvas.drawCircle(
                BIRD_X + 8, birdY - 5, 2, paint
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

        // Score
        drawText(canvas, String.valueOf(score), 70, 38);

        // Start screen
        if (state == 0) {

            drawText(canvas, "FLAPPY BIRD", 210, 32);
            drawText(canvas, "Tap to Start", 250, 20);
        }

        // Game over screen
        if (state == 2) {

            paint.setColor(Color.argb(150, 0, 0, 0));

            canvas.drawRect(
                    0, 0, WIDTH, HEIGHT, paint
            );

            drawText(canvas, "GAME OVER", 230, 32);
            drawText(canvas, "Score: " + score, 280, 24);
            drawText(canvas, "Best: " + bestScore, 315, 24);
            drawText(canvas, "Tap to Restart", 370, 20);
        }

        canvas.restore();

        if (state == 1) {
            postInvalidateOnAnimation();
        }
    }

    private void drawText(
            Canvas canvas,
            String text,
            float y,
            float size) {

        paint.setColor(Color.WHITE);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);

        canvas.drawText(
                text, WIDTH / 2, y, paint
        );

        paint.setFakeBoldText(false);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_DOWN) {

            if (state == 2) {
                resetGame();
            }

            if (state == 0) {

                state = 1;
                lastTime = 0;
            }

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