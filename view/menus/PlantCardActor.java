package Ap.Sut.view.menus;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import pvz.libpvz.textures.TextureBank;

public class PlantCardActor extends Table {

    private final Plant plant;
    private final Skin skin;
    private final TextureBank textureBank;
    private final Runnable onBoostAction;
    private final Runnable onUpgradeAction;

    private TextButton boostButton;
    private TextButton upgradeButton;
    private boolean isSelected = false;
    private boolean isDisabled = false;
    private boolean isBoosted = false;

    // ============================================================
    // ✅ Texture طلایی مخصوص بوست (از Asset ها)
    // ============================================================
    private static final String BOOST_CARD_TEXTURE_KEY = "IMAGE_ZEN_GARDEN_BOOSTCARD_ANIM_BOOSTCARD_ANIM_350X215";

    // ============================================================
    // سازنده‌ها
    // ============================================================
    public PlantCardActor(Plant plant, Skin skin, TextureBank textureBank, Runnable onBoostAction) {
        this(plant, skin, textureBank, onBoostAction, null);
    }

    public PlantCardActor(Plant plant, Skin skin, TextureBank textureBank,
                          Runnable onBoostAction, Runnable onUpgradeAction) {
        this.plant = plant;
        this.skin = skin;
        this.textureBank = textureBank;
        this.onBoostAction = onBoostAction;
        this.onUpgradeAction = onUpgradeAction;
        this.isBoosted = (plant != null && plant.isBoosted());
        buildUI();
        setSize(95, 130);
    }

    // ============================================================
    // ✅ متد setBoosted
    // ============================================================
    public void setBoosted(boolean boosted) {
        if (this.isBoosted != boosted) {
            this.isBoosted = boosted;
            rebuildUI();
        }
    }

    // ============================================================
    // بازسازی UI
    // ============================================================
    private void rebuildUI() {
        this.clearChildren();
        buildUI();
    }

    // ============================================================
    // ساخت UI
    // ============================================================
    private void buildUI() {
        this.clear();
        this.setBackground(createCardBackground());

        Table content = new Table();
        content.setFillParent(true);
        content.pad(4);

        // تصویر گیاه
        Image plantImage = getPlantImage();
        content.add(plantImage).size(55, 55).colspan(2).padBottom(2).row();

        // هزینه خورشید
        Label costLabel = new Label(plant != null ? "☀" + plant.getSunCost() : "☀0", skin);
        costLabel.setColor(Color.YELLOW);
        costLabel.setFontScale(0.8f);
        content.add(costLabel).left().padLeft(9).expandX();

        // سطح گیاه
        Label levelLabel = new Label("Lv" + (plant != null ? plant.getLevel() : 1), skin);
        levelLabel.setColor(Color.CYAN);
        levelLabel.setFontScale(0.8f);
        content.add(levelLabel).right().padRight(9).row();

        // ========== دکمه BOOST ==========
        boostButton = new TextButton(isBoosted ? "★ BOOSTED" : "BOOST", skin);
        boostButton.getLabel().setFontScale(1f);
        if (isBoosted) {
            boostButton.setColor(Color.GOLD);
            boostButton.setDisabled(true);
        } else {
            boostButton.setColor(Color.LIME);
            boostButton.setDisabled(false);
        }
        boostButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
                if (onBoostAction != null) onBoostAction.run();
            }
        });

        // ========== دکمه UP (اختیاری) ==========
        Table buttonRow = new Table();
        buttonRow.add(boostButton).width(50).height(22).padRight(4);

        if (onUpgradeAction != null) {
            upgradeButton = new TextButton("UP", skin);
            upgradeButton.getLabel().setFontScale(1f);
            upgradeButton.setColor(Color.ORANGE);
            upgradeButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    event.stop();
                    if (onUpgradeAction != null) onUpgradeAction.run();
                }
            });
            buttonRow.add(upgradeButton).width(30).height(22);
        }

        content.add(buttonRow).colspan(2).fillX().padTop(2).row();
        this.addActor(content);
    }

    // ========== تصویر گیاه ==========
    private Image getPlantImage() {
        // اگر گیاه FirePeashooter است، از آیکون مخصوص استفاده کن
        if (plant != null && "FirePeashooter".equals(plant.getName())) {
            try {
                Texture texture = new Texture(Gdx.files.absolute(Constants.FIREPEASHOOTER_SEED_ICON));
                return new Image(texture);
            } catch (Exception e) {
                System.err.println("⚠️ خطا در بارگذاری آیکون FirePeashooter: " + e.getMessage());
                // اگر خطا بود، به حالت پیش‌فرض برگرد
            }
        }

        // تلاش برای گرفتن از TextureBank
        if (textureBank != null && plant != null) {
            String name = plant.getName();
            String key = "IMAGE_UI_PACKETS_" + name.toUpperCase();
            try {
                TextureRegion region = textureBank.region(key);
                if (region != null) return new Image(region);
            } catch (Exception ignored) {}

            String[] fallbacks = {name, name.toLowerCase(), name.toUpperCase(), "IMAGE_" + name.toUpperCase()};
            for (String k : fallbacks) {
                try {
                    TextureRegion region = textureBank.region(k);
                    if (region != null) return new Image(region);
                } catch (Exception ignored) {}
            }
        }
        // فالبک رنگی
        Texture fallbackTex = createColorTexture(Color.DARK_GRAY, Color.GRAY);
        return new Image(fallbackTex);
    }

    // ========== پس‌زمینه کارت (با Texture طلایی مخصوص) ==========
    private TextureRegionDrawable createCardBackground() {
        if (isBoosted) {
            TextureRegion boostTexture = textureBank.region(BOOST_CARD_TEXTURE_KEY);
            if (boostTexture != null) {
                return new TextureRegionDrawable(boostTexture);
            } else {
                System.out.println("⚠️ Boost texture not found: " + BOOST_CARD_TEXTURE_KEY);
                Color bg = new Color(0.4f, 0.35f, 0.1f, 0.95f);
                Color border = Color.GOLD;
                Texture texture = createColorTexture(bg, border);
                return new TextureRegionDrawable(new TextureRegion(texture));
            }
        } else {
            Color bg = new Color(0.18f, 0.18f, 0.18f, 0.95f);
            Color border = Color.GRAY;
            Texture texture = createColorTexture(bg, border);
            return new TextureRegionDrawable(new TextureRegion(texture));
        }
    }

    // ========== متدهای کمکی ==========
    private Texture createColorTexture(Color bgColor, Color borderColor) {
        Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pixmap.setColor(bgColor);
        pixmap.fill();
        pixmap.setColor(borderColor);
        pixmap.drawRectangle(0, 0, 64, 64);
        pixmap.drawRectangle(2, 2, 60, 60);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    // ========== متدهای عمومی ==========
    public void setSelected(boolean selected) {
        this.isSelected = selected;
        this.setColor(selected ? new Color(0.5f, 0.5f, 0.5f, 0.6f) : Color.WHITE);
    }

    public boolean isSelected() { return isSelected; }

    public void setDisabled(boolean disabled) {
        this.isDisabled = disabled;
        if (boostButton != null) boostButton.setDisabled(disabled);
        if (upgradeButton != null) upgradeButton.setDisabled(disabled);
    }

    public TextButton getBoostButton() { return boostButton; }
    public TextButton getUpgradeButton() { return upgradeButton; }
    public Plant getPlant() { return plant; }
}
