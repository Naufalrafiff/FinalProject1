package com.groupf.towerdefense.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.assets.GameAssetManager;

public class GameMap {
    private static final float WORLD_WIDTH = 960f;
    private static final float WORLD_HEIGHT = 540f;
    private static final int PATH_SAMPLE_STEP = 4;
    private static final int BUILD_SAMPLE_RADIUS = 6;

    private final Texture background;
    private final Pixmap mapData;
    private final float scale;
    private final float offsetX;
    private final float offsetY;
    private final Rectangle mapBounds;
    private final List<Vector2> path;
    private final Color tempColor = new Color();

    public GameMap() {
        this.background = GameAssetManager.getInstance().getTexture("map.png");
        this.mapData = new Pixmap(Gdx.files.internal("map.png"));
        float widthRatio = WORLD_WIDTH / mapData.getWidth();
        float heightRatio = WORLD_HEIGHT / mapData.getHeight();
        this.scale = Math.min(widthRatio, heightRatio);
        float scaledWidth = mapData.getWidth() * scale;
        float scaledHeight = mapData.getHeight() * scale;
        this.offsetX = (WORLD_WIDTH - scaledWidth) / 2f;
        this.offsetY = (WORLD_HEIGHT - scaledHeight) / 2f;
        this.mapBounds = new Rectangle(offsetX, offsetY, scaledWidth, scaledHeight);
        this.path = Collections.unmodifiableList(generatePath());
    }

    public void render(SpriteBatch batch) {
        batch.draw(background, offsetX, offsetY, mapBounds.width, mapBounds.height);
    }

    public List<Vector2> getPath() {
        return path;
    }

    public boolean isInsideBounds(Vector2 position) {
        return mapBounds.contains(position);
    }

    public boolean isBuildable(Vector2 position) {
        if (!mapBounds.contains(position)) {
            return false;
        }
        int pixelX = MathUtils.clamp(Math.round((position.x - offsetX) / scale), 0, mapData.getWidth() - 1);
        int pixelY = MathUtils.clamp(Math.round((mapBounds.y + mapBounds.height - position.y) / scale), 0, mapData.getHeight() - 1);

        int greenSamples = 0;
        int totalSamples = 0;
        for (int dy = -BUILD_SAMPLE_RADIUS; dy <= BUILD_SAMPLE_RADIUS; dy++) {
            for (int dx = -BUILD_SAMPLE_RADIUS; dx <= BUILD_SAMPLE_RADIUS; dx++) {
                int sampleX = MathUtils.clamp(pixelX + dx, 0, mapData.getWidth() - 1);
                int sampleY = MathUtils.clamp(pixelY + dy, 0, mapData.getHeight() - 1);
                Color.rgba8888ToColor(tempColor, mapData.getPixel(sampleX, sampleY));
                if (isPathColor(tempColor)) {
                    return false;
                }
                totalSamples++;
                if (isBuildableColor(tempColor)) {
                    greenSamples++;
                }
            }
        }
        return greenSamples >= totalSamples * 0.35f;
    }

    public float getWidth() {
        return WORLD_WIDTH;
    }

    public float getHeight() {
        return WORLD_HEIGHT;
    }

    public float getOffsetX() {
        return offsetX;
    }

    public float getOffsetY() {
        return offsetY;
    }

    public Rectangle getMapBounds() {
        return mapBounds;
    }

    public void dispose() {
        mapData.dispose();
    }

    private List<Vector2> generatePath() {
        List<Vector2> manualPath = buildManualPath();
        if (manualPath.size() >= 2) {
            return manualPath;
        }
        return samplePathFromMap();
    }

    private List<Vector2> buildManualPath() {
        float[][] points = new float[][] {
            {0.3815f, 0.9852f},
            {0.3914f, 0.6648f},
            {0.7007f, 0.6444f},
            {0.7040f, 0.5259f},
            {0.7995f, 0.5037f},
            {0.8028f, 0.0833f},
            {0.4704f, 0.0741f},
            {0.4704f, 0.0148f}
        };

        List<Vector2> pathPoints = new ArrayList<>(points.length + 2);
        for (float[] point : points) {
            float worldX = offsetX + point[0] * mapBounds.width;
            float worldY = offsetY + point[1] * mapBounds.height;
            pathPoints.add(new Vector2(worldX, worldY));
        }

        if (pathPoints.size() >= 2) {
            Vector2 first = pathPoints.get(0);
            pathPoints.add(0, new Vector2(first.x, first.y + 120f));
            Vector2 last = pathPoints.get(pathPoints.size() - 1);
            pathPoints.add(new Vector2(last.x, last.y - 160f));
        }

        return pathPoints;
    }

    private List<Vector2> samplePathFromMap() {
        List<Vector2> samples = new ArrayList<>();
        for (int py = 0; py < mapData.getHeight(); py += PATH_SAMPLE_STEP) {
            float sumX = 0f;
            int count = 0;
            for (int px = 0; px < mapData.getWidth(); px++) {
                Color.rgba8888ToColor(tempColor, mapData.getPixel(px, py));
                if (isPathColor(tempColor)) {
                    sumX += px;
                    count++;
                }
            }
            if (count > 0) {
                float avgPx = sumX / count;
                float worldX = offsetX + avgPx * scale;
                float worldY = offsetY + (mapData.getHeight() - py) * scale;
                Vector2 point = new Vector2(worldX, worldY);
                if (samples.isEmpty()) {
                    samples.add(point);
                } else {
                    Vector2 last = samples.get(samples.size() - 1);
                    if (last.dst2(point) >= 36f) {
                        samples.add(point);
                    } else {
                        samples.set(samples.size() - 1, point);
                    }
                }
            }
        }

        if (samples.size() < 2) {
            samples.clear();
            samples.add(new Vector2(offsetX + mapBounds.width * 0.75f, WORLD_HEIGHT + 80f));
            samples.add(new Vector2(offsetX + mapBounds.width * 0.7f, offsetY + mapBounds.height * 0.6f));
            samples.add(new Vector2(offsetX + mapBounds.width * 0.5f, offsetY - 80f));
        } else {
            Vector2 first = samples.get(0);
            samples.add(0, new Vector2(first.x, first.y + 120f));
            Vector2 last = samples.get(samples.size() - 1);
            samples.add(new Vector2(last.x, last.y - 160f));
        }
        return samples;
    }

    private boolean isPathColor(Color color) {
        float r = color.r;
        float g = color.g;
        float b = color.b;
        return (r - Math.max(g, b)) > 0.2f && r > 0.35f;
    }

    private boolean isBuildableColor(Color color) {
        float r = color.r;
        float g = color.g;
        float b = color.b;
        return g > r + 0.1f && g > b + 0.1f;
    }
}
