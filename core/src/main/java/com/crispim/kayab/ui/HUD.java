package com.crispim.kayab.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class HUD {
    private final BitmapFont font;
    private final Texture heartTexture;
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private int hp = 0;
    private int score = 0;
    private boolean gameOver = false;

    public HUD(OrthographicCamera camera, FitViewport viewport) {
        this.camera = camera;
        this.viewport = viewport;
        this.font = new BitmapFont();
        this.font.setColor(Color.WHITE);
        this.heartTexture = createHeartTexture();
    }

    private Texture createHeartTexture() {
        Pixmap pixmap = new Pixmap(8, 8, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.RED);
        pixmap.fillRectangle(0, 2, 8, 6);
        pixmap.setColor(Color.FIREBRICK);
        pixmap.fillRectangle(1, 0, 6, 2);
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    public void update(int hp, int score, boolean gameOver) {
        this.hp = hp;
        this.score = score;
        this.gameOver = gameOver;
    }

    public void draw(SpriteBatch batch) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float left = camera.position.x - viewport.getWorldWidth() * 0.5f + 8f;
        float top = camera.position.y + viewport.getWorldHeight() * 0.5f - 8f;
        final float heartSize = 8f;
        for (int i = 0; i < Math.max(0, hp); i++) {
            batch.draw(heartTexture, left + i * (heartSize + 4f), top - heartSize, heartSize, heartSize);
        }
        font.draw(batch, "Score: " + score, left, top - heartSize - 6f);

        if (gameOver) {
            String msg = "GAME OVER";
            GlyphLayout layout = new GlyphLayout(font, msg);
            float cx = camera.position.x - layout.width * 0.5f;
            float cy = camera.position.y + layout.height * 0.5f;
            font.draw(batch, layout, cx, cy);
        }
        batch.end();
    }

    public void dispose() {
        font.dispose();
        heartTexture.dispose();
    }
}
