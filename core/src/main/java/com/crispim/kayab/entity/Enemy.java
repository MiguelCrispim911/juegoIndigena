package com.crispim.kayab.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;

public class Enemy {
    private static final float WIDTH = 16f;
    private static final float HEIGHT = 16f;
    private static final float PATROL_SPEED = 45f;
    private static final float DETECTION_RANGE = 80f;
    private static final float SHOOT_COOLDOWN = 1.25f;
    private static final int HP = 2;

    private final Texture texture;
    private final Texture arrowTexture;
    private final Rectangle bounds;
    private final float patrolLeft;
    private final float patrolRight;
    private final int worldWidth;
    private final int worldHeight;

    private float x;
    private float y;
    private float shootTimer = 0f;
    
    private boolean facingRight = true;
    private int currentHp = HP;
    private boolean alive = true;

    public Enemy(Texture texture, Texture arrowTexture, float startX, float startY, float patrolLeft, float patrolRight,
                 int worldWidth, int worldHeight) {
        this.texture = texture;
        this.arrowTexture = arrowTexture;
        this.x = startX;
        this.y = startY;
        this.patrolLeft = patrolLeft;
        this.patrolRight = patrolRight;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.bounds = new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public Arrow update(float delta, float playerCenterX, float playerCenterY) {
        if (!alive) {
            return null;
        }

        shootTimer -= delta;
        float distanceToPlayer = Math.abs(playerCenterX - getCenterX());
        if (distanceToPlayer <= DETECTION_RANGE) {
            if (playerCenterX >= getCenterX()) {
                facingRight = true;
            } else {
                facingRight = false;
            }

            if (shootTimer <= 0f) {
                shootTimer = SHOOT_COOLDOWN;
                return createArrow();
            }
            return null;
        }

        float movement = facingRight ? PATROL_SPEED * delta : -PATROL_SPEED * delta;
        x += movement;
        if (x <= patrolLeft) {
            x = patrolLeft;
            facingRight = true;
        }
        if (x >= patrolRight) {
            x = patrolRight;
            facingRight = false;
        }

        clampToWorld();
        bounds.setPosition(x, y);
        return null;
    }

    public void draw(Batch batch) {
        if (!alive) {
            return;
        }

        batch.draw(texture, x, y, WIDTH, HEIGHT);
    }

    public boolean isAlive() {
        return alive;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public int takeDamage() {
        if (!alive) {
            return 0;
        }

        currentHp--;
        if (currentHp <= 0) {
            alive = false;
            return 1;
        }
        return 0;
    }

    public float getCenterX() {
        return x + WIDTH * 0.5f;
    }

    public float getCenterY() {
        return y + HEIGHT * 0.5f;
    }

    private Arrow createArrow() {
        float originX = facingRight ? x + WIDTH - 2f : x - 10f;
        float originY = y + HEIGHT * 0.5f - 1f;
        float dirX = facingRight ? 1f : -1f;
        float dirY = 0f;
        return new Arrow(
            arrowTexture,
            originX,
            originY,
            dirX,
            dirY,
            worldWidth,
            worldHeight
        );
    }

    private void clampToWorld() {
        if (x < 0f) {
            x = 0f;
        }
        if (x > worldWidth - WIDTH) {
            x = worldWidth - WIDTH;
        }
    }
}