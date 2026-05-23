package com.crispim.kayab.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;

public class Arrow {
    private static final float SPEED = 140f;
    private static final float WIDTH = 24f;
    private static final float HEIGHT = 8f;

    private final Texture texture;
    private final TextureRegion region;
    private final int worldWidth;
    private final int worldHeight;

    private float x;
    private float y;
    private float velocityX;
    private float velocityY;
    private float distanceTraveled;
    private boolean active = true;

    public Arrow(Texture texture, float x, float y, float dirX, float dirY, int worldWidth, int worldHeight) {
        this.texture = texture;
        this.region = new TextureRegion(texture);
        this.x = x - WIDTH * 0.5f;
        this.y = y - HEIGHT * 0.5f;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        float len = (float)Math.sqrt(dirX * dirX + dirY * dirY);
        if (len == 0f) {
            this.velocityX = SPEED;
            this.velocityY = 0f;
        } else {
            this.velocityX = (dirX / len) * SPEED;
            this.velocityY = (dirY / len) * SPEED;
        }
    }

    public void update(float delta) {
        x += velocityX * delta;
        y += velocityY * delta;
        distanceTraveled += Math.sqrt(velocityX * velocityX + velocityY * velocityY) * delta;

        if (x < -WIDTH || x > worldWidth + WIDTH || y < -HEIGHT || y > worldHeight + HEIGHT) {
            active = false;
        }

        if (distanceTraveled > worldWidth) {
            active = false;
        }
    }

    public void draw(Batch batch) {
        float angle = (float)Math.toDegrees(Math.atan2(velocityY, velocityX));
        batch.draw(region, x, y, WIDTH * 0.5f, HEIGHT * 0.5f, WIDTH, HEIGHT, 1f, 1f, angle);
    }

    public boolean isActive() {
        return active;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public void deactivate() {
        active = false;
    }
}