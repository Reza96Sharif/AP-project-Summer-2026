package Ap.Sut.util;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;

import static Ap.Sut.util.Constants.*;

public class TileUtils {

    public static float getTileX(int col) {
        if (col == 0) return START_X;
        return START_X + BASE_W + (col - 1) * TILE_W;
    }

    public static float getTileY(int row) {
        return START_Y - row * TILE_H;
    }

    public static float getTileWidth(int col) {
        return (col == 0) ? BASE_W : TILE_W;
    }

    public static float getTileCenterX(int col) {
        return getTileX(col) + getTileWidth(col) / 2;
    }

    public static float getTileCenterY(int row) {
        return getTileY(row) - TILE_H / 2;
    }

    public static int getCol(float x) {
        if (x < START_X) return -1;
        if (x <= START_X + BASE_W) return 0;
        return 1 + (int) ((x - (START_X + BASE_W)) / TILE_W);
    }

    public static int getRow(float y) {
        int row = (int) ((START_Y - y) / TILE_H);
        if (row < 0 || row >= ROWS) return -1;
        return row;
    }

    // متد برای مینی‌گیم گردو (با آفست +97)
    public static int[] getTileFromClick(float screenX, float screenY, Viewport viewport) {
        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        viewport.unproject(worldPos);
        float wx = worldPos.x;
        float wy = worldPos.y + 97;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                float tileX = getTileX(col);
                float tileY = getTileY(row);
                float tileW = getTileWidth(col);
                if (wx >= tileX && wx <= tileX + tileW &&
                    wy <= tileY && wy >= tileY - TILE_H) {
                    return new int[]{col, row};
                }
            }
        }
        return null;
    }

    // ===== متد جدید برای مینی‌گیم کوزه‌شکنی (با آفست +97) =====
    public static int[] getTileFromClickNoOffset(float screenX, float screenY, Viewport viewport) {
        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        viewport.unproject(worldPos);
        float wx = worldPos.x;
        float wy = worldPos.y + 97; // موس باید یک کاشی پایین‌تر کلیک کند
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                float tileX = getTileX(col);
                float tileY = getTileY(row);
                float tileW = getTileWidth(col);
                if (wx >= tileX && wx <= tileX + tileW &&
                    wy <= tileY && wy >= tileY - TILE_H) {
                    return new int[]{col, row};
                }
            }
        }
        return null;
    }
}