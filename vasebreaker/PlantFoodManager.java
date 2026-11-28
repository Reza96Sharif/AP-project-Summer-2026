package Ap.Sut.vasebreaker;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;

import Ap.Sut.util.Constants;

public class PlantFoodManager {
    private Texture icon;
    private Rectangle buttonRect;
    private boolean active = false;

    public PlantFoodManager(Texture icon) {
        this.icon = icon;
        this.buttonRect = new Rectangle(Constants.WORLD_WIDTH - 60, 10, 50, 50);
    }

    public void render(SpriteBatch batch) {
        batch.draw(icon, buttonRect.x, buttonRect.y, buttonRect.width, buttonRect.height);
    }

    // رسم آیکون به جای موس با استفاده از مختصات جهان
    public void renderCursor(SpriteBatch batch, float mouseX, float mouseY, Viewport viewport) {
        if (active) {
            Vector3 worldPos = new Vector3(mouseX, mouseY, 0);
            viewport.unproject(worldPos);
            batch.draw(icon, worldPos.x - icon.getWidth() / 2f, worldPos.y - icon.getHeight() / 2f);
        }
    }

    public boolean isButtonClicked(float screenX, float screenY, Viewport viewport) {
        Vector3 pos = new Vector3(screenX, screenY, 0);
        viewport.unproject(pos);
        return buttonRect.contains(pos.x, pos.y);
    }

    public void toggle() {
        active = !active;
    }

    public boolean isActive() { return active; }
    public void deactivate() { active = false; }
    public void reset() { active = false; }
    public void dispose() { if (icon != null) icon.dispose(); }
}