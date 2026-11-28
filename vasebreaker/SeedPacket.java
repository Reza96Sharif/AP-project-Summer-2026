package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class SeedPacket {
    private int col, row;
    private float x, y;
    private Texture icon;
    private float lifeTime = 0;
    private static final float MAX_LIFE = 10.0f;
    private boolean shouldDisappear = false;
    private String plantType; // نوع گیاه ("Peashooter" یا "Repeater")

    public SeedPacket(int col, int row, Texture icon, PamPlayer pamPlayer, String plantType) {
        this.col = col;
        this.row = row;
        this.x = TileUtils.getTileCenterX(col);
        this.y = TileUtils.getTileCenterY(row);
        this.icon = icon;
        this.plantType = plantType;
    }

    public void update(float delta) {
        lifeTime += delta;
        if (lifeTime > MAX_LIFE) {
            shouldDisappear = true;
        }
    }

    public void render(SpriteBatch batch) {
        if (shouldDisappear) return;
        batch.draw(icon, x - icon.getWidth()/2f, y - icon.getHeight()/2f);
    }

    public boolean containsPoint(float screenX, float screenY, Viewport viewport) {
        if (shouldDisappear) return false;
        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        viewport.unproject(worldPos);
        float tileX = TileUtils.getTileX(col);
        float tileY = TileUtils.getTileY(row);
        float tileW = TileUtils.getTileWidth(col);
        float tileH = Constants.TILE_H;
        return worldPos.x >= tileX && worldPos.x <= tileX + tileW &&
               worldPos.y <= tileY && worldPos.y >= tileY - tileH;
    }

    public boolean shouldDisappear() { return shouldDisappear; }
    public Texture getIcon() { return icon; }
    public int getRow() { return row; }
    public String getPlantType() { return plantType; }
}