package Ap.Sut.view.menus;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.user.User;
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

public class CollectionPlantCard extends Table {

    private final Plant plant;
    private final User user;
    private final TextureBank textureBank;
    private final Skin skin;
    private final Runnable onClick;
    private final Runnable onUpgradeAction;

    private boolean isSelected = false;

    public CollectionPlantCard(Plant plant, User user, TextureBank textureBank, Skin skin,
                               Runnable onClick, Runnable onUpgradeAction) {
        this.plant = plant;
        this.user = user;
        this.textureBank = textureBank;
        this.skin = skin;
        this.onClick = onClick;
        this.onUpgradeAction = onUpgradeAction;
        buildUI();
        setSize(180, 220);
    }

    private void buildUI() {
        clear();
        setBackground(new TextureRegionDrawable(createCardBackground()));

        Table content = new Table();
        content.setFillParent(true);
        content.pad(8);
        content.defaults().pad(2);

        String plantName = plant.getName();
        boolean isUnlocked = user.isPlantUnlocked(plantName);
        int level = user.getPlantLevel(plantName);
        int userSeeds = user.getSeedPackets(plantName);
        int requiredSeeds = 5 + (level - 1) * 2;

        // ===== تصویر =====
        Image icon = getPlantImage(plantName);
        content.add(icon).size(70, 70).colspan(2).padBottom(5).row();

        // ===== نام =====
        Label nameLabel = new Label(plantName, skin);
        nameLabel.setFontScale(1.1f);
        nameLabel.setColor(Color.WHITE);
        nameLabel.setAlignment(Align.center);
        content.add(nameLabel).colspan(2).padBottom(3).row();

        // ===== سطح و قفل =====
        Table infoRow = new Table();
        Label levelLabel = new Label("Lv" + level, skin);
        levelLabel.setFontScale(0.9f);
        levelLabel.setColor(Color.CYAN);
        infoRow.add(levelLabel).left();

        if (!isUnlocked) {
            Label lockLabel = new Label("🔒", skin);
            lockLabel.setFontScale(1.5f);
            lockLabel.setColor(Color.RED);
            infoRow.add(lockLabel).right().expandX();
        }
        content.add(infoRow).colspan(2).fillX().row();

        // ===== بذر و ارتقا (فقط اگر آنلاک باشد) =====
        if (isUnlocked) {
            Table seedRow = new Table();
            seedRow.add(new Label("Seeds:", skin)).left().padRight(5);
            ProgressBar seedBar = new ProgressBar(0, requiredSeeds, 1, false, skin);
            seedBar.setValue(Math.min(userSeeds, requiredSeeds));
            seedBar.setColor(Color.GOLD);
            seedRow.add(seedBar).width(80).height(12);
            seedRow.add(new Label(userSeeds + "/" + requiredSeeds, skin)).left().padLeft(5);
            content.add(seedRow).colspan(2).fillX().row();

            boolean canUpgrade = userSeeds >= requiredSeeds && user.getCoins() >= 100 * level;
            if (canUpgrade) {
                TextButton upgradeBtn = new TextButton("⬆ UP", skin);
                upgradeBtn.getLabel().setFontScale(0.8f);
                upgradeBtn.setColor(Color.ORANGE);
                upgradeBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (onUpgradeAction != null) onUpgradeAction.run();
                    }
                });
                content.add(upgradeBtn).colspan(2).width(80).height(25).row();
            } else {
                Label needLabel = new Label("Need " + (requiredSeeds - userSeeds) + " seeds", skin);
                needLabel.setFontScale(0.7f);
                needLabel.setColor(Color.LIGHT_GRAY);
                content.add(needLabel).colspan(2).row();
            }
        } else {
            // دکمه خرید
            TextButton buyBtn = new TextButton("BUY 2000", skin);
            buyBtn.getLabel().setFontScale(0.9f);
            buyBtn.setColor(Color.GREEN);
            buyBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (onClick != null) onClick.run();
                }
            });
            content.add(buyBtn).colspan(2).width(100).height(30).row();
        }

        addActor(content);

        // ===== کلیک روی کارت =====
        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (onClick != null) onClick.run();
            }
        });
    }

    private Image getPlantImage(String plantName) {
        String key = "IMAGE_UI_PACKETS_" + plantName.toUpperCase();
        TextureRegion region = textureBank.region(key);
        if (region != null) {
            return new Image(region);
        }
        return createFallbackImage(plantName);
    }

    private Image createFallbackImage(String name) {
        Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        pixmap.setColor(Color.WHITE);
        pixmap.drawRectangle(0, 0, 64, 64);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new Image(texture);
    }

    private TextureRegionDrawable createCardBackground() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.18f, 0.18f, 0.22f, 0.95f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        setColor(selected ? Color.YELLOW : Color.WHITE);
    }
}
