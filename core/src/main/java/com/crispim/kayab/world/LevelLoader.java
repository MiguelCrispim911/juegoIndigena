package com.crispim.kayab.world;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public final class LevelLoader {
    private LevelLoader() {
    }

    public static LevelDefinition load(String tmxPath) {
        TiledMap map = new TmxMapLoader().load(tmxPath);
        MapProperties properties = map.getProperties();

        int tileWidth = properties.get("tilewidth", Integer.class);
        int tileHeight = properties.get("tileheight", Integer.class);
        int mapWidth = properties.get("width", Integer.class) * tileWidth;
        int mapHeight = properties.get("height", Integer.class) * tileHeight;

        Vector2 playerSpawn = readPlayerSpawn(map, mapHeight);
        List<Rectangle> solidTiles = readSolidTiles(map, tileWidth, tileHeight, mapHeight);

        return new LevelDefinition(
            map,
            new OrthogonalTiledMapRenderer(map, 1f),
            playerSpawn,
            solidTiles,
            mapWidth,
            mapHeight
        );
    }

    private static Vector2 readPlayerSpawn(TiledMap map, int mapHeight) {
        MapLayer objectLayer = map.getLayers().get("objects");
        if (objectLayer == null) {
            return new Vector2(32f, 16f);
        }

        MapObjects objects = objectLayer.getObjects();
        for (MapObject object : objects) {
            if (!(object instanceof RectangleMapObject)) {
                continue;
            }

            RectangleMapObject rectangleObject = (RectangleMapObject) object;
            String name = rectangleObject.getName();
            if (name == null || !name.equalsIgnoreCase("player_spawn")) {
                continue;
            }

            Rectangle rectangle = rectangleObject.getRectangle();
            return new Vector2(rectangle.x, mapHeight - rectangle.y - rectangle.height);
        }

        return new Vector2(32f, 16f);
    }

    private static List<Rectangle> readSolidTiles(TiledMap map, int tileWidth, int tileHeight, int mapHeight) {
        List<Rectangle> solidTiles = new ArrayList<>();
        MapLayer groundLayer = map.getLayers().get("ground");
        if (!(groundLayer instanceof TiledMapTileLayer)) {
            return solidTiles;
        }

        TiledMapTileLayer tileLayer = (TiledMapTileLayer) groundLayer;
        for (int row = 0; row < tileLayer.getHeight(); row++) {
            for (int column = 0; column < tileLayer.getWidth(); column++) {
                TiledMapTileLayer.Cell cell = tileLayer.getCell(column, row);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                float x = column * tileWidth;
                float y = mapHeight - ((row + 1) * tileHeight);
                solidTiles.add(new Rectangle(x, y, tileWidth, tileHeight));
            }
        }

        return solidTiles;
    }

    public static final class LevelDefinition {
        private final TiledMap map;
        private final OrthogonalTiledMapRenderer renderer;
        private final Vector2 playerSpawn;
        private final List<Rectangle> solidTiles;
        private final int mapWidth;
        private final int mapHeight;

        private LevelDefinition(TiledMap map, OrthogonalTiledMapRenderer renderer, Vector2 playerSpawn,
                                List<Rectangle> solidTiles, int mapWidth, int mapHeight) {
            this.map = map;
            this.renderer = renderer;
            this.playerSpawn = playerSpawn;
            this.solidTiles = solidTiles;
            this.mapWidth = mapWidth;
            this.mapHeight = mapHeight;
        }

        public TiledMap getMap() {
            return map;
        }

        public OrthogonalTiledMapRenderer getRenderer() {
            return renderer;
        }

        public Vector2 getPlayerSpawn() {
            return playerSpawn;
        }

        public List<Rectangle> getSolidTiles() {
            return solidTiles;
        }

        public int getMapWidth() {
            return mapWidth;
        }

        public int getMapHeight() {
            return mapHeight;
        }

        public void dispose() {
            renderer.dispose();
            map.dispose();
        }
    }
}