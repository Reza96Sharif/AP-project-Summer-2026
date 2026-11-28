package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;

import java.util.Random;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class Vase {
    private int col, row;
    private float x, y;
    private boolean broken = false;
    private boolean breaking = false; // در حال پخش انیمیشن شکستن
    private float breakTimer = 0;
    private boolean dropping = true;
    private float dropTimer = 0;
    private float stateTime = 0;
    private String vasePamPath;
    private VaseContent content;
    private PamPlayer pamPlayer;
    private Random random = new Random();

    public Vase(int col, int row, PamPlayer pamPlayer) {
        this.col = col;
        this.row = row;
        this.x = TileUtils.getTileCenterX(col);
        this.y = TileUtils.getTileCenterY(row);
        this.pamPlayer = pamPlayer;

        float r = random.nextFloat();
        if (r < 0.3f) {
            vasePamPath = Constants.VASE_GREEN_PAM;
            content = VaseContent.SEED_PACKET;
        } else if (r < 0.5f) {
            vasePamPath = Constants.VASE_GARGANTUAR_PAM;
            content = VaseContent.GARGANTUAR;
        } else {
            vasePamPath = Constants.VASE_BROWN_PAM;
            float r2 = random.nextFloat();
            if (r2 < 0.5f) {
                content = VaseContent.ZOMBIE;
            } else if (r2 < 0.9f) {
                content = VaseContent.SEED_PACKET;
            } else {
                content = VaseContent.GARGANTUAR;
            }
        }

        pamPlayer.loadSync(vasePamPath);
        dropTimer = 0;
        dropping = true;
    }

    public int getCol() { return col; }
    public int getRow() { return row; }

    public void update(float delta) {
        if (broken) return;
        stateTime += delta;
        if (dropping) {
            dropTimer += delta;
            if (dropTimer > 1.0f) {
                dropping = false;
            }
        }
        if (breaking) {
            breakTimer += delta;
            // فرض می‌کنیم انیمیشن break حدود ۰.۵ ثانیه طول می‌کشد
            if (breakTimer > 0.5f) {
                breaking = false;
                broken = true; // کوزه کاملاً ناپدید می‌شود
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (broken) return;
        String clip;
        if (breaking) {
            clip = "break"; // نام کلیپ break در PAM
        } else if (dropping) {
            clip = "drop";
        } else {
            clip = "idle";
        }
        // آفست x+4 و y-40 (طبق تنظیمات قبلی)
        pamPlayer.draw(batch, vasePamPath, clip, stateTime, x + 4, y - 40, true, null);
    }

    public boolean containsPoint(float screenX, float screenY, Viewport viewport) {
        // ===== تغییر مهم: اگر کوزه در حال شکستن است، قابل کلیک نباشد =====
        if (broken || breaking) return false;
        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        viewport.unproject(worldPos);
        float tileX = TileUtils.getTileX(col);
        float tileY = TileUtils.getTileY(row);
        float tileW = TileUtils.getTileWidth(col);
        float tileH = Constants.TILE_H;
        return worldPos.x >= tileX && worldPos.x <= tileX + tileW &&
                worldPos.y <= tileY && worldPos.y >= tileY - tileH;
    }

    public void breakVase() {
        // اگر در حال شکستن یا شکسته شده، کاری نکن
        if (broken || breaking) return;
        breaking = true;
        breakTimer = 0;
        // محتوا در خارج از کوزه تولید می‌شود (در VaseBreakerGame)
    }

    public boolean isBroken() { return broken; }
    public VaseContent getContent() { return content; }
}

enum VaseContent {
    SEED_PACKET,
    ZOMBIE,
    GARGANTUAR
}