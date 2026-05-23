package com.crispim.kayab;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.ScreenUtils;
import com.crispim.kayab.entity.Arrow;
import com.crispim.kayab.entity.Enemy;
import com.crispim.kayab.entity.Player;
import com.crispim.kayab.world.LevelLoader;
import com.crispim.kayab.world.LevelLoader.LevelDefinition;
import com.crispim.kayab.ui.HUD;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture playerTexture;
    private Texture playerSpritesheet;
    private TextureRegion playerTextureRegion;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private OrthographicCamera uiCamera;
    private FitViewport uiViewport;
    private LevelDefinition level;
    private Player player;
    private Texture arrowTexture;
    private Texture enemyTexture;
    private Texture enemyArrowTexture;
    private Enemy enemy;
    private final Array<Arrow> arrows = new Array<>();
    private final Array<Arrow> enemyArrows = new Array<>();
    private float shootCooldown = 0f;
    private int score = 0;
    private HUD hud;
    private boolean gameOver = false;
    private Sound jumpSound;
    private Sound shootSound;
    private Sound hitSound;
    private Sound gameOverSound;
    private TextureAtlas uiAtlas;
    private TextureRegion uiButtonUp;
    private TextureRegion uiButtonDown;
    private Texture uiLeftIcon;
    private Texture uiRightIcon;
    private Texture uiJumpIcon;
    private Texture uiShootIcon;
    private Texture bgFar;
    private Texture bgMid;
    private Texture bgNear;
    private Music ambientMusic;
    private final Rectangle leftControl = new Rectangle();
    private final Rectangle rightControl = new Rectangle();
    private final Rectangle jumpControl = new Rectangle();
    private final Rectangle shootControl = new Rectangle();
    private final Vector3 touchPoint = new Vector3();
    private boolean touchLeftHeld = false;
    private boolean touchRightHeld = false;
    private boolean touchJumpHeld = false;
    private boolean touchShootHeld = false;
    private boolean touchJumpJustPressed = false;
    private boolean touchShootJustPressed = false;
    private float touchButtonSize = 42f;
    private float touchIconSize = 18f;

    @Override
    public void create() {
        batch = new SpriteBatch();
        playerTextureRegion = createPlayerTextureRegion();
        arrowTexture = createArrowTexture();
        enemyTexture = createEnemyTexture();
        enemyArrowTexture = createEnemyArrowTexture();
        camera = new OrthographicCamera();
        viewport = new FitViewport(320f, 180f, camera);
        viewport.apply();
        uiCamera = new OrthographicCamera();
        uiViewport = new FitViewport(320f, 180f, uiCamera);
        uiViewport.apply();

        level = LevelLoader.load("levels/level1.tmx");
        player = new Player(
            playerTextureRegion,
            level.getPlayerSpawn(),
            level.getSolidTiles(),
            level.getMapWidth(),
            level.getMapHeight()
        );

        enemy = new Enemy(
            enemyTexture,
            enemyArrowTexture,
            150f,
            16f,
            120f,
            180f,
            level.getMapWidth(),
            level.getMapHeight()
        );

        camera.position.set(viewport.getWorldWidth() * 0.5f, viewport.getWorldHeight() * 0.5f, 0f);
        camera.update();
        uiCamera.position.set(uiViewport.getWorldWidth() * 0.5f, uiViewport.getWorldHeight() * 0.5f, 0f);
        uiCamera.update();

        setupTouchControls();
        loadTouchControlResources();

        hud = new HUD(camera, viewport);
        jumpSound = loadSoundOptional("sfx/jump.wav");
        shootSound = loadSoundOptional("sfx/shoot.wav");
        hitSound = loadSoundOptional("sfx/hit.wav");
        gameOverSound = loadSoundOptional("sfx/gameover.wav");

        loadBackgrounds();
        loadAmbientMusic();
    }

    private void loadBackgrounds() {
        bgFar = loadOrCreateBackground("backgrounds/jungle_far.png", new Color(0.08f, 0.2f, 0.07f, 1f));
        bgMid = loadOrCreateBackground("backgrounds/jungle_mid.png", new Color(0.12f, 0.28f, 0.09f, 1f));
        bgNear = loadOrCreateBackground("backgrounds/jungle_near.png", new Color(0.16f, 0.34f, 0.11f, 1f));
    }

    private Texture loadOrCreateBackground(String path, Color tint) {
        try {
            if (Gdx.files.internal(path).exists()) {
                return new Texture(path);
            }
        } catch (Exception ignored) {
        }

        int w = 512;
        int h = 256;
        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pixmap.setColor(tint);
        pixmap.fill();
        // simple stripes for depth illusion
        pixmap.setColor(tint.cpy().mul(1.1f));
        for (int i = 0; i < 6; i++) {
            pixmap.fillRectangle(i * 40, (i % 2) * 16, 200, 8);
        }
        Texture t = new Texture(pixmap);
        pixmap.dispose();
        return t;
    }

    private void loadAmbientMusic() {
        try {
            String path = "sfx/ambient_jungle.ogg";
            if (Gdx.files.internal(path).exists()) {
                ambientMusic = Gdx.audio.newMusic(Gdx.files.internal(path));
                ambientMusic.setLooping(true);
                ambientMusic.setVolume(0.45f);
                ambientMusic.play();
            }
        } catch (Exception e) {
            Gdx.app.log("Kayab", "Ambient music not found or failed to load");
        }
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float delta = Gdx.graphics.getDeltaTime();
        shootCooldown -= delta;

        if (!gameOver) {
            pollTouchControls();
            player.setTouchInput(touchLeftHeld, touchRightHeld, touchJumpJustPressed);
            player.update(delta);
            handleShooting();
            updateEnemy(delta);
            updateArrows(delta);
            updateEnemyArrows(delta);
        }

        // Parallax background layers (draw before tiled map)
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float vw = viewport.getWorldWidth();
        float vh = viewport.getWorldHeight();
        float camLeft = camera.position.x - vw * 0.5f;
        // far (moves least)
        float farX = camLeft * 0.2f;
        batch.draw(bgFar, farX, 0f, vw, vh);
        // mid
        float midX = camLeft * 0.5f;
        batch.draw(bgMid, midX, 0f, vw, vh);
        // near
        float nearX = camLeft * 0.8f;
        batch.draw(bgNear, nearX, 0f, vw, vh);
        batch.end();

        level.getRenderer().setView(camera);
        level.getRenderer().render();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        player.draw(batch);
        enemy.draw(batch);
        for (Arrow arrow : arrows) {
            arrow.draw(batch);
        }
        for (Arrow arrow : enemyArrows) {
            arrow.draw(batch);
        }
        batch.end();

        hud.update(player.getHp(), score, gameOver);
        hud.draw(batch);
        drawTouchControls();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera.update();
        uiViewport.update(width, height, true);
        uiCamera.update();
        setupTouchControls();
    }

    @Override
    public void dispose() {
        batch.dispose();
        player.dispose();
        if (playerTexture != null) playerTexture.dispose();
        if (playerSpritesheet != null) playerSpritesheet.dispose();
        arrowTexture.dispose();
        enemyTexture.dispose();
        enemyArrowTexture.dispose();
        if (uiAtlas != null) uiAtlas.dispose();
        if (uiLeftIcon != null) uiLeftIcon.dispose();
        if (uiRightIcon != null) uiRightIcon.dispose();
        if (uiJumpIcon != null) uiJumpIcon.dispose();
        if (uiShootIcon != null) uiShootIcon.dispose();
        level.dispose();
        hud.dispose();
        if (jumpSound != null) jumpSound.dispose();
        if (shootSound != null) shootSound.dispose();
        if (hitSound != null) hitSound.dispose();
        if (gameOverSound != null) gameOverSound.dispose();
        if (bgFar != null) bgFar.dispose();
        if (bgMid != null) bgMid.dispose();
        if (bgNear != null) bgNear.dispose();
        if (ambientMusic != null) ambientMusic.dispose();
    }

    private void handleShooting() {
        boolean firePressed = Gdx.input.isKeyJustPressed(Input.Keys.X) || touchShootJustPressed;
        touchShootJustPressed = false;
        if (!firePressed || shootCooldown > 0f) {
            return;
        }

        float dirX = player.isFacingRight() ? 1f : -1f;
        float dirY = 0f;
        arrows.add(new com.crispim.kayab.entity.Arrow(
            arrowTexture,
            player.getShootOriginX(),
            player.getShootOriginY(),
            dirX,
            dirY,
            level.getMapWidth(),
            level.getMapHeight()
        ));
        Gdx.app.log("Kayab", "Arrow fired");
        shootCooldown = 0.35f;
        if (shootSound != null) shootSound.play(0.9f);
    }

    private void updateArrows(float delta) {
        for (int index = arrows.size - 1; index >= 0; index--) {
            Arrow arrow = arrows.get(index);
            arrow.update(delta);

            if (enemy.isAlive() && arrow.getBounds().overlaps(enemy.getBounds())) {
                arrow.deactivate();
                if (enemy.takeDamage() > 0) {
                    score += 25;
                    Gdx.app.log("Kayab", "Enemy defeated. Score: " + score);
                }
            }

            if (!arrow.isActive()) {
                arrows.removeIndex(index);
            }
        }
    }

    private void updateEnemy(float delta) {
        Arrow enemyArrow = enemy.update(delta, player.getCenterX(), player.getCenterY());
        if (enemyArrow != null) {
            enemyArrows.add(enemyArrow);
            Gdx.app.log("Kayab", "Enemy attack");
        }
        
        // handle player jump input and optional sound
        if (!gameOver && player.tryJump()) {
            if (jumpSound != null) jumpSound.play(0.9f);
        }
    }

    private void updateEnemyArrows(float delta) {
        for (int index = enemyArrows.size - 1; index >= 0; index--) {
            Arrow arrow = enemyArrows.get(index);
            arrow.update(delta);
            if (!gameOver && arrow.getBounds().overlaps(player.getBounds())) {
                arrow.deactivate();
                player.takeDamage();
                Gdx.app.log("Kayab", "Player hit. HP: " + player.getHp());
                if (player.getHp() <= 0) {
                    gameOver = true;
                    Gdx.app.log("Kayab", "Game Over");
                    if (gameOverSound != null) gameOverSound.play(1f);
                }
                if (hitSound != null) hitSound.play(1f);
            }

            if (!arrow.isActive()) {
                enemyArrows.removeIndex(index);
            }
        }
    }

    private Texture createArrowTexture() {
        Pixmap pixmap = new Pixmap(24, 8, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.ORANGE);
        pixmap.fillRectangle(0, 2, 24, 4);
        pixmap.setColor(Color.YELLOW);
        pixmap.fillRectangle(18, 1, 6, 6);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Texture createEnemyTexture() {
        Pixmap pixmap = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.FIREBRICK);
        pixmap.fillRectangle(0, 0, 16, 16);
        pixmap.setColor(Color.BLACK);
        pixmap.fillRectangle(3, 10, 3, 3);
        pixmap.fillRectangle(10, 10, 3, 3);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Texture createEnemyArrowTexture() {
        Pixmap pixmap = new Pixmap(18, 6, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.SCARLET);
        pixmap.fillRectangle(0, 2, 18, 2);
        pixmap.setColor(Color.PINK);
        pixmap.fillRectangle(14, 1, 4, 4);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Sound loadSoundOptional(String path) {
        try {
            return Gdx.audio.newSound(Gdx.files.internal(path));
        } catch (Exception e) {
            Gdx.app.log("Kayab", "Sound not found: " + path);
            return null;
        }
    }

    private TextureRegion createPlayerTextureRegion() {
        // Prefer dedicated Kayab sprite if present in assets.
        String kayabPath = "characters/kayab_idle.png";
        if (Gdx.files.internal(kayabPath).exists()) {
            playerTexture = new Texture(kayabPath);
            return new TextureRegion(playerTexture);
        }

        // Fallback to current sheet to keep game runnable even if kayab_idle.png is missing.
        playerSpritesheet = new Texture("characters/spritesheet_characters.png");
        // Frame from spritesheet_characters.xml: manBlue_stand (x=426, y=132, w=33, h=43)
        Gdx.app.log("Kayab", "Missing characters/kayab_idle.png, using fallback frame from spritesheet.");
        return new TextureRegion(playerSpritesheet, 426, 132, 33, 43);
    }

    private void setupTouchControls() {
        float width = uiViewport.getWorldWidth();
        float margin = 8f;
        float bottomPadding = 6f;
        leftControl.set(margin, bottomPadding, touchButtonSize, touchButtonSize);
        rightControl.set(margin + touchButtonSize + 8f, bottomPadding, touchButtonSize, touchButtonSize);
        jumpControl.set(width - margin - touchButtonSize, bottomPadding, touchButtonSize, touchButtonSize);
        shootControl.set(width - margin - (touchButtonSize * 2f) - 8f, bottomPadding, touchButtonSize, touchButtonSize);
    }

    private void loadTouchControlResources() {
        uiAtlas = new TextureAtlas(Gdx.files.internal("ui/uiskin.atlas"));
        uiButtonUp = uiAtlas.findRegion("button-normal");
        uiButtonDown = uiAtlas.findRegion("button-normal-pressed");
        if (uiButtonDown == null) {
            uiButtonDown = uiButtonUp;
        }

        uiLeftIcon = createArrowIcon(false);
        uiRightIcon = createArrowIcon(true);
        uiJumpIcon = createJumpIcon();
        uiShootIcon = createShootIcon();
    }

    private void pollTouchControls() {
        boolean leftHeld = false;
        boolean rightHeld = false;
        boolean jumpHeld = false;
        boolean shootHeld = false;

        for (int pointer = 0; pointer < 5; pointer++) {
            if (!Gdx.input.isTouched(pointer)) {
                continue;
            }

            touchPoint.set(Gdx.input.getX(pointer), Gdx.input.getY(pointer), 0f);
            uiViewport.unproject(touchPoint);

            float tx = touchPoint.x;
            float ty = touchPoint.y;
            if (leftControl.contains(tx, ty)) leftHeld = true;
            if (rightControl.contains(tx, ty)) rightHeld = true;
            if (jumpControl.contains(tx, ty)) jumpHeld = true;
            if (shootControl.contains(tx, ty)) shootHeld = true;
        }

        touchJumpJustPressed = jumpHeld && !touchJumpHeld;
        touchShootJustPressed = shootHeld && !touchShootHeld;
        touchJumpHeld = jumpHeld;
        touchShootHeld = shootHeld;
        touchLeftHeld = leftHeld;
        touchRightHeld = rightHeld;
    }

    private void drawTouchControls() {
        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();
        drawControl(leftControl, touchLeftHeld, uiLeftIcon);
        drawControl(rightControl, touchRightHeld, uiRightIcon);
        drawControl(shootControl, touchShootHeld, uiShootIcon);
        drawControl(jumpControl, touchJumpHeld, uiJumpIcon);
        batch.end();
    }

    private void drawControl(Rectangle rect, boolean active, Texture icon) {
        TextureRegion bg = active ? uiButtonDown : uiButtonUp;
        batch.setColor(1f, 1f, 1f, active ? 0.95f : 0.8f);
        batch.draw(bg, rect.x, rect.y, rect.width, rect.height);

        float iconX = rect.x + (rect.width - touchIconSize) * 0.5f;
        float iconY = rect.y + (rect.height - touchIconSize) * 0.5f;
        batch.setColor(1f, 1f, 1f, active ? 1f : 0.92f);
        batch.draw(icon, iconX, iconY, touchIconSize, touchIconSize);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private Texture createArrowIcon(boolean right) {
        Pixmap pixmap = new Pixmap(24, 24, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        if (right) {
            pixmap.fillTriangle(6, 5, 6, 19, 18, 12);
        } else {
            pixmap.fillTriangle(18, 5, 18, 19, 6, 12);
        }
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Texture createJumpIcon() {
        Pixmap pixmap = new Pixmap(24, 24, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fillTriangle(12, 19, 5, 10, 19, 10);
        pixmap.fillRectangle(10, 5, 4, 8);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private Texture createShootIcon() {
        Pixmap pixmap = new Pixmap(24, 24, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fillCircle(12, 12, 8);
        pixmap.setColor(new Color(0f, 0f, 0f, 0f));
        pixmap.fillCircle(12, 12, 4);
        pixmap.setColor(Color.WHITE);
        pixmap.fillRectangle(11, 2, 2, 5);
        pixmap.fillRectangle(11, 17, 2, 5);
        pixmap.fillRectangle(2, 11, 5, 2);
        pixmap.fillRectangle(17, 11, 5, 2);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

}
