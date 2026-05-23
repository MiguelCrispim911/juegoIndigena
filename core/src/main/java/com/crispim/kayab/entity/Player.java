package com.crispim.kayab.entity;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class Player {
    private static final float WIDTH = 32f;
    private static final float HEIGHT = 32f;
    private static final float SPEED = 150f;
    private static final float JUMP_VELOCITY = 330f;
    private static final float DOUBLE_JUMP_VELOCITY = 300f;
    private static final float GRAVITY = -900f;

    private final TextureRegion textureRegion;
    private final List<Rectangle> solidTiles;
    private final Rectangle bounds;
    private final int worldWidth;
    private final int worldHeight;

    private float x;
    private float y;
    private float velocityX;
    private float velocityY;
    private boolean onGround = false;
    private int jumpsUsed = 0;
    private boolean facingRight = true;
    private boolean touchLeftHeld = false;
    private boolean touchRightHeld = false;
    private boolean touchJumpJustPressed = false;

    private int hp = 3;
    private float invulnerableTimer = 0f;
    private static final float INVULNERABLE_DURATION = 1.0f; // seconds

    public Player(TextureRegion textureRegion, Vector2 spawn, List<Rectangle> solidTiles, int worldWidth, int worldHeight) {
        this.textureRegion = textureRegion;
        this.solidTiles = solidTiles;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.x = spawn.x;
        this.y = spawn.y;
        this.bounds = new Rectangle(x, y, WIDTH, HEIGHT);

        // Keep TMX spawn as source of truth and only snap to the closest floor under that spawn.
        // This avoids jumping to a higher platform in the same X column.
        float spawnLeft = this.x;
        float spawnRight = this.x + WIDTH;
        float bestOverlapTop = Float.NEGATIVE_INFINITY;
        float bestBelowTop = Float.NEGATIVE_INFINITY;
        float maxTopAtOrBelowSpawn = this.y + 2f;

        for (Rectangle tile : solidTiles) {
            boolean overlapsHorizontally = tile.x < spawnRight && tile.x + tile.width > spawnLeft;
            if (!overlapsHorizontally) {
                continue;
            }

            float top = tile.y + tile.height;
            if (top <= maxTopAtOrBelowSpawn && top > bestBelowTop) {
                bestBelowTop = top;
            }
            if (bounds.overlaps(tile) && top > bestOverlapTop) {
                bestOverlapTop = top;
            }
        }

        if (bestOverlapTop != Float.NEGATIVE_INFINITY) {
            this.y = bestOverlapTop;
            this.onGround = true;
            this.jumpsUsed = 0;
        } else if (bestBelowTop != Float.NEGATIVE_INFINITY) {
            this.y = bestBelowTop;
            this.onGround = true;
            this.jumpsUsed = 0;
        }

        this.velocityY = 0f;
        this.bounds.setPosition(x, y);
    }

    public void update(float delta) {
        handleInput();

        if (invulnerableTimer > 0f) {
            invulnerableTimer -= delta;
        }

        velocityY += GRAVITY * delta;

        x += velocityX * delta;
        resolveHorizontalCollisions();

        y += velocityY * delta;
        resolveVerticalCollisions();

        clampToWorld();

        bounds.setPosition(x, y);
    }

    private void handleInput() {
        float horizontalInput = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            horizontalInput -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            horizontalInput += 1f;
        }

        if (touchLeftHeld) {
            horizontalInput -= 1f;
        }
        if (touchRightHeld) {
            horizontalInput += 1f;
        }

        horizontalInput = Math.max(-1f, Math.min(1f, horizontalInput));

        if (horizontalInput > 0f) {
            facingRight = true;
        } else if (horizontalInput < 0f) {
            facingRight = false;
        }

        velocityX = horizontalInput * SPEED;
    }

    // Attempt to jump based on input; returns true if a jump occurred
    public boolean tryJump() {
        boolean pressed = Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.UP)
            || Gdx.input.isKeyJustPressed(Input.Keys.W)
            || touchJumpJustPressed;
        touchJumpJustPressed = false;
        if (pressed) {
            return jump();
        }
        return false;
    }

    public void setTouchInput(boolean leftHeld, boolean rightHeld, boolean jumpJustPressed) {
        this.touchLeftHeld = leftHeld;
        this.touchRightHeld = rightHeld;
        if (jumpJustPressed) {
            this.touchJumpJustPressed = true;
        }
    }

    private boolean jump() {
        if (onGround) {
            velocityY = JUMP_VELOCITY;
            onGround = false;
            jumpsUsed = 1;
            return true;
        }

        if (jumpsUsed < 2) {
            velocityY = DOUBLE_JUMP_VELOCITY;
            jumpsUsed++;
            return true;
        }
        return false;
    }

    public void draw(Batch batch) {
        Color prev = batch.getColor();
        if (invulnerableTimer > 0f) {
            float phase = invulnerableTimer * 20f;
            float blink = (float)((Math.sin(phase) + 1.0) * 0.5);
            float alpha = 0.5f + 0.5f * blink;
            batch.setColor(1f, 1f, 1f, alpha);
        }
        batch.draw(textureRegion, x, y, WIDTH, HEIGHT);
        batch.setColor(prev);
    }

    public void dispose() {
        // Player uses textures owned by Main.
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getCenterX() {
        return x + WIDTH * 0.5f;
    }

    public float getCenterY() {
        return y + HEIGHT * 0.5f;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public float getShootOriginX() {
        return facingRight ? x + WIDTH - 2f : x - 10f;
    }

    public float getShootOriginY() {
        return y + HEIGHT * 0.5f - 1f;
    }

    public int getHp() {
        return hp;
    }

    public void takeDamage() {
        if (hp <= 0) {
            return;
        }

        if (invulnerableTimer > 0f) {
            return;
        }

        hp = Math.max(0, hp - 1);
        invulnerableTimer = INVULNERABLE_DURATION;
    }

    public boolean isInvulnerable() {
        return invulnerableTimer > 0f;
    }

    public float getInvulnerableTimer() {
        return invulnerableTimer;
    }

    private void resolveHorizontalCollisions() {
        bounds.setPosition(x, y);
        for (Rectangle tile : solidTiles) {
            if (!bounds.overlaps(tile)) {
                continue;
            }

            if (velocityX > 0f) {
                x = tile.x - WIDTH;
            } else if (velocityX < 0f) {
                x = tile.x + tile.width;
            }

            bounds.setPosition(x, y);
        }
    }

    private void resolveVerticalCollisions() {
        bounds.setPosition(x, y);
        onGround = false;
        for (Rectangle tile : solidTiles) {
            if (!bounds.overlaps(tile)) {
                continue;
            }

            if (velocityY > 0f) {
                y = tile.y - HEIGHT;
            } else if (velocityY <= 0f) {
                y = tile.y + tile.height;
                onGround = true;
                jumpsUsed = 0;
            }

            velocityY = 0f;
            bounds.setPosition(x, y);
        }
    }

    private void clampToWorld() {
        if (x < 0f) {
            x = 0f;
        }
        if (x > worldWidth - WIDTH) {
            x = worldWidth - WIDTH;
        }

        if (y < 0f) {
            y = 0f;
            velocityY = 0f;
            onGround = true;
            jumpsUsed = 0;
        }
        if (y > worldHeight - HEIGHT) {
            y = worldHeight - HEIGHT;
            velocityY = 0f;
        }
    }
}