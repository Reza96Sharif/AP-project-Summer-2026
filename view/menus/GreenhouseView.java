package Ap.Sut.view.menus;

import Ap.Sut.model.greenhouse.GreenhousePot;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.view.TopBar;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.time.LocalDateTime;
import java.util.*;
import java.util.List;

public class GreenhouseView implements Screen {

    // ===== نگاشت مسیر انیمیشن‌های بیکار گیاهان =====
    private static final Map<String, String[]> GREENHOUSE_ANIM_MAP = new HashMap<>();

    static {
        // [0] = مسیر PAM, [1] = نام انیمیشن Idle
        GREENHOUSE_ANIM_MAP.put("Sunflower", new String[]{"768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("TwinSunflower", new String[]{"768/INITIAL/PLANT/SUNFLOWER_TWIN/SUNFLOWER_TWIN.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("SunShroom", new String[]{"768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM", "idle_stage1"});
        GREENHOUSE_ANIM_MAP.put("PrimalSunflower", new String[]{"768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("GoldBloom", new String[]{"768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM", "idle"});

        GREENHOUSE_ANIM_MAP.put("Peashooter", new String[]{"768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Repeater", new String[]{"768/INITIAL/PLANT/REPEATER/REPEATER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("SnowPea", new String[]{"768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("FirePea", new String[]{"768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("FirePeashooter", new String[]{"768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Threepeater", new String[]{"768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Rotobaga", new String[]{"768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("SplitPea", new String[]{"768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Citron", new String[]{"768/FULL/PLANT/CITRON/CITRON.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("BowlingBulb", new String[]{"768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("SeaShroom", new String[]{"768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("PuffShroom", new String[]{"768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM", "idle_stage1"});

        GREENHOUSE_ANIM_MAP.put("CabbagePult", new String[]{"768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("KernelPult", new String[]{"768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("MelonPult", new String[]{"768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("WinterMelon", new String[]{"768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("PepperPult", new String[]{"768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM", "idle"});

        GREENHOUSE_ANIM_MAP.put("PotatoMine", new String[]{"768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("PrimalPotatoMine", new String[]{"768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("CherryBomb", new String[]{"768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Squash", new String[]{"768/INITIAL/PLANT/SQUASH/SQUASH.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Jalapeno", new String[]{"768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("DoomShroom", new String[]{"768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM", "stage1_idle"});
        GREENHOUSE_ANIM_MAP.put("IcebergLettuce", new String[]{"768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("IceShroom", new String[]{"768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("GraveBuster", new String[]{"768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM", "water"});
        GREENHOUSE_ANIM_MAP.put("HotPotato", new String[]{"768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("TangleKelp", new String[]{"768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM", "idle"});

        GREENHOUSE_ANIM_MAP.put("Chomper", new String[]{"768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("BonkChoy", new String[]{"768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("PhatBeet", new String[]{"768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM", "idle"});

        GREENHOUSE_ANIM_MAP.put("WallNut", new String[]{"768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("TallNut", new String[]{"768/FULL/PLANT/TALLNUT/TALLNUT.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Endurian", new String[]{"768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Garlic", new String[]{"768/FULL/PLANT/GARLIC/GARLIC.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Pumpkin", new String[]{"768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("SunBean", new String[]{"768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM", "idle"});

        GREENHOUSE_ANIM_MAP.put("Torchwood", new String[]{"768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("MagnetShroom", new String[]{"768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("LilyPad", new String[]{"768/FULL/PLANT/LILYPAD/LILYPAD.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Imitater", new String[]{"768/INITIAL/PLANT/IMITATER/IMITATER.PAM", "idle"});

        GREENHOUSE_ANIM_MAP.put("AppeaseMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("ArmaMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("BombardMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("EnchantMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("EnforceMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("EnlightenMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("PierceMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/SPEARMINT/SPEARMINT.PAM", "loop"});
        GREENHOUSE_ANIM_MAP.put("ReinforceMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM", "loop"});

        GREENHOUSE_ANIM_MAP.put("Cactus", new String[]{"768/INITIAL/PLANT/CACTUS/CACTUS.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("FumeShroom", new String[]{"768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM", "idle"});
        GREENHOUSE_ANIM_MAP.put("Marigold", new String[]{"768/INITIAL/PLANT/MARIGOLD/MARIGOLD.PAM", "idle"});
    }

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank;
    private final PamPlayer pamPlayer;

    private SpriteBatch batch;
    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private TopBar topBar;
    private Table gridTable;
    private Label messageLabel;

    private static final int COLS = 4;
    private static final int ROWS = 3;
    private static final int POT_UNLOCK_COST = 2000;

    private final Random random = new Random();
    private float refreshTimer = 0f;

    public GreenhouseView(Game game, Map<String, User> users, User currentUser,
                          TextureBank textureBank, PamPlayer pamPlayer) {
        this.game = game;
        this.users = users;
        this.currentUser = currentUser;
        this.textureBank = textureBank;
        this.pamPlayer = pamPlayer;
        ensureUserPotsInitialized();
    }

    private void ensureUserPotsInitialized() {
        List<GreenhousePot> userPots = currentUser.getGreenhousePots();
        if (userPots == null || userPots.isEmpty()) {
            userPots = new ArrayList<>();
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    userPots.add(new GreenhousePot(r, c));
                }
            }
            currentUser.setGreenhousePots(userPots);
            DataSaver.saveUsers();
        }
        for (GreenhousePot pot : userPots) {
            pot.checkGrowthStatus();
        }
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport, batch);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);
        topBar.getTable().toFront();

        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.top().padTop(70);

        messageLabel = new Label("", skin);
        messageLabel.setFontScale(1.0f);
        messageLabel.setColor(Color.GREEN);
        messageLabel.setAlignment(Align.center);
        rootTable.add(messageLabel).padBottom(5).row();

        gridTable = new Table();
        rootTable.add(gridTable).padTop(145).center().row();

        Table bottomBar = new Table();
        bottomBar.setFillParent(true);
        bottomBar.bottom().padBottom(20).padLeft(30).padRight(30);

        TextButton shopButton = new TextButton("🛒 SHOP", skin);
        shopButton.getLabel().setFontScale(1.1f);
        shopButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new ShopView(game, users, currentUser, textureBank));
            }
        });

        TextButton backButton = new TextButton("🔙 MAIN MENU", skin);
        backButton.getLabel().setFontScale(1.1f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });

        bottomBar.add(shopButton).width(150).height(45).left();
        bottomBar.add().expandX();
        bottomBar.add(backButton).width(150).height(45).right();

        stage.addActor(rootTable);
        stage.addActor(bottomBar);

        rebuildGridUI();
    }

    private void rebuildGridUI() {
        gridTable.clearChildren();
        List<GreenhousePot> pots = currentUser.getGreenhousePots();
        int index = 0;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (index < pots.size()) {
                    GreenhousePot pot = pots.get(index);
                    Table potCard = createPotCard(pot);

                    float padLeft = (c == 2) ? 14f : 3f;
                    float padRight = (c == 1) ? 14f : 3f;

                    gridTable.add(potCard).width(110).height(125)
                        .padLeft(padLeft).padRight(padRight).padBottom(18);
                }
                index++;
            }
            gridTable.row();
        }
    }

    private Table createPotCard(GreenhousePot pot) {
        Table card = new Table();

        // ویجت انیمیشن یا تصویر گلدان
        Actor potVisual = getPotVisual(pot);
        card.add(potVisual).size(78, 62).padBottom(4).row();

        if (!pot.isUnlocked()) {
            TextButton unlockBtn = new TextButton("Unlock (2000)", skin);
            unlockBtn.getLabel().setFontScale(0.65f);
            unlockBtn.setColor(Color.ORANGE);
            unlockBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleUnlockPot(pot);
                }
            });
            card.add(unlockBtn).width(95).height(24);

        } else if (pot.isEmpty()) {
            TextButton plantBtn = new TextButton("🌱 Plant", skin);
            plantBtn.getLabel().setFontScale(0.7f);
            plantBtn.setColor(Color.GREEN);
            plantBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handlePlantSeed(pot);
                }
            });
            card.add(plantBtn).width(85).height(24);

        } else if (pot.isReady()) {
            TextButton harvestBtn = new TextButton("COLLECT", skin);
            harvestBtn.getLabel().setFontScale(0.75f);
            harvestBtn.setColor(Color.LIME);
            harvestBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleHarvest(pot);
                }
            });
            card.add(harvestBtn).width(85).height(24);

        } else if (pot.isGrowing()) {
            // ===== کادر تایمر با فونت بزرگ‌تر و نمایش ثانیه =====
            Table timerTable = new Table();
            TextureRegion timerBg = textureBank.region("IMAGE_ZEN_GARDEN_FINISH_TIMER_BACKGROUND");
            if (timerBg != null) {
                timerTable.setBackground(new TextureRegionDrawable(timerBg));
            }
            timerTable.pad(2, 6, 2, 6);

            Label timeLbl = new Label(pot.getTimeRemainingText(), skin);
            timeLbl.setFontScale(0.85f); // افزایش اندازه فونت
            timeLbl.setColor(Color.WHITE);
            timerTable.add(timeLbl);
            card.add(timerTable).padBottom(3).row();

            // ===== دکمه تسریع رشد با پس‌زمینه اختصاصی و تعداد الماس =====
            int diamondCost = pot.getSpeedUpDiamondCost();
            TextButton.TextButtonStyle speedBtnStyle = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));

            TextureRegion unlockActiveBg = textureBank.region("IMAGE_ZEN_GARDEN_BUTTON_UNLOCK_ACTIVE");
            if (unlockActiveBg != null) {
                speedBtnStyle.up = new TextureRegionDrawable(unlockActiveBg);
                speedBtnStyle.down = new TextureRegionDrawable(unlockActiveBg);
            }

            TextButton speedBtn = new TextButton(diamondCost + " 💎", speedBtnStyle);
            speedBtn.getLabel().setFontScale(0.85f);
            speedBtn.getLabel().setColor(Color.CYAN);
            speedBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleSpeedUp(pot);
                }
            });
            card.add(speedBtn).width(85).height(26);
        }

        return card;
    }

    // ==================== ایجاد انیمیشن یا تصویر برای گلدان ====================
    private Actor getPotVisual(GreenhousePot pot) {
        if (!pot.isUnlocked()) {
            TextureRegion region = textureBank.region("IMAGE_ZEN_GARDEN_LOCKED_POT_ICON");
            return (region != null) ? new Image(region) : new Image();
        }

        if (pot.isEmpty()) {
            TextureRegion region = textureBank.region("IMAGE_ZEN_GARDEN_GROWING_PLANT_SLOT_GROWING_PLANT_SLOT_184X161");
            return (region != null) ? new Image(region) : new Image();
        }

        // اگر گیاه در حال رشد یا آماده برداشت باشد -> پخش انیمیشن Idle با PamAnimationActor
        String plantName = pot.getPlantName();
        String[] animData = GREENHOUSE_ANIM_MAP.getOrDefault(plantName, new String[]{"768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM", "idle"});
        String pamPath = animData[0];
        String animName = animData[1];

        if (pamPath != null && !pamPath.isEmpty()) {
            pamPlayer.loadSync(pamPath);
            PamAnimationActor animActor = new PamAnimationActor(
                pamPlayer,
                pamPath,
                animName,
                true
            );
            animActor.setScale(0.55f);
            animActor.setOffset(0, -6);
            return animActor;
        }

        // فال‌بک تصویری در صورت نبود PAM
        String plantKey = "IMAGE_UI_PACKETS_" + plantName.toUpperCase();
        TextureRegion plantRegion = textureBank.region(plantKey);
        if (plantRegion != null) {
            return new Image(plantRegion);
        }

        TextureRegion fallback = textureBank.region("IMAGE_ZEN_GARDEN_GROWING_PLANT_SLOT_GROWING_PLANT_SLOT_184X161_2");
        return fallback != null ? new Image(fallback) : new Image();
    }

    private void handleUnlockPot(GreenhousePot pot) {
        if (currentUser.getCoins() < POT_UNLOCK_COST) {
            showError("Not enough coins! Need " + POT_UNLOCK_COST + " coins.");
            return;
        }
        showConfirmDialog("Unlock this pot for " + POT_UNLOCK_COST + " coins?", () -> {
            currentUser.spendCoins(POT_UNLOCK_COST);
            pot.setUnlocked(true);
            DataSaver.saveUsers();
            topBar.updateLabels();
            showMessage("Pot unlocked!");
            rebuildGridUI();
        });
    }

    private void handlePlantSeed(GreenhousePot pot) {
        List<String> unlocked = currentUser.getUnlockedPlants();
        if (unlocked == null || unlocked.isEmpty()) {
            showError("No unlocked plants available!");
            return;
        }

        boolean isMarigold = random.nextBoolean();
        String chosenPlant;
        int durationHours;

        if (isMarigold) {
            chosenPlant = "Marigold";
            durationHours = 2;
        } else {
            chosenPlant = unlocked.get(random.nextInt(unlocked.size()));
            durationHours = 8;
        }

        pot.setPlantName(chosenPlant);
        pot.setPlantTime(LocalDateTime.now());
        pot.setGrowDurationHours(durationHours);
        pot.setReadyToHarvest(false);

        DataSaver.saveUsers();
        showMessage("Planted " + chosenPlant + "!");
        rebuildGridUI();
    }

    private void handleSpeedUp(GreenhousePot pot) {
        int diamondCost = pot.getSpeedUpDiamondCost();
        if (currentUser.getDiamonds() < diamondCost) {
            showError("Not enough diamonds! Need " + diamondCost + " 💎.");
            return;
        }

        showConfirmDialog("Speed up for " + diamondCost + " diamonds?", () -> {
            currentUser.spendDiamonds(diamondCost);
            pot.setReadyToHarvest(true);
            pot.setPlantTime(null);
            DataSaver.saveUsers();
            topBar.updateLabels();
            showMessage("Growth completed!");
            rebuildGridUI();
        });
    }

    private void handleHarvest(GreenhousePot pot) {
        String plantName = pot.getPlantName();
        String rewardText;

        if ("Marigold".equalsIgnoreCase(plantName)) {
            currentUser.addCoins(500);
            rewardText = "💰 You earned 500 Coins!";
        } else {
            if (currentUser.hasBoost(plantName)) {
                rewardText = "⚠️ Boost already active for " + plantName + "!";
            } else {
                currentUser.addBoost(plantName);
                rewardText = "🌟 Acquired Boost for " + plantName + "!";
            }
        }

        pot.setPlantName(null);
        pot.setPlantTime(null);
        pot.setGrowDurationHours(0);
        pot.setReadyToHarvest(false);

        DataSaver.saveUsers();
        topBar.updateLabels();
        rebuildGridUI();
        showRewardDialog(rewardText);
    }

    private void showRewardDialog(String msg) {
        Dialog dialog = new Dialog("REWARD", skin);
        dialog.setModal(true);
        dialog.getContentTable().pad(20);

        Label label = new Label(msg, skin);
        label.setFontScale(1.1f);
        label.setAlignment(Align.center);
        dialog.getContentTable().add(label).padBottom(15).row();

        TextButton okBtn = new TextButton("OK", skin);
        okBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });
        dialog.getButtonTable().add(okBtn).width(100).height(35);
        dialog.show(stage);
    }

    private void showConfirmDialog(String msg, Runnable onConfirm) {
        Dialog dialog = new Dialog("Confirm", skin);
        dialog.setModal(true);
        dialog.getContentTable().pad(20);

        Label label = new Label(msg, skin);
        label.setFontScale(1.1f);
        label.setAlignment(Align.center);
        dialog.getContentTable().add(label).padBottom(15).row();

        TextButton yesBtn = new TextButton("Yes", skin);
        TextButton noBtn = new TextButton("Cancel", skin);

        yesBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
                onConfirm.run();
            }
        });

        noBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });

        dialog.getButtonTable().add(yesBtn).width(80).height(35).padRight(10);
        dialog.getButtonTable().add(noBtn).width(80).height(35);
        dialog.show(stage);
    }

    private void showMessage(String msg) {
        messageLabel.setText("✅ " + msg);
        messageLabel.setColor(Color.GREEN);
    }

    private void showError(String msg) {
        messageLabel.setText("❌ " + msg);
        messageLabel.setColor(Color.RED);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        TextureRegion bgRegion = textureBank.region("IMAGE_BACKGROUNDS_ZEN_GARDEN");
        if (bgRegion != null) {
            batch.draw(bgRegion, 0, 0, 1280, 720);
        }
        batch.end();

        // آپدیت وضعیت و ثانیه‌شمار تایمر هر ۱ ثانیه
        refreshTimer += delta;
        if (refreshTimer >= 1.0f) {
            refreshTimer = 0f;
            for (GreenhousePot pot : currentUser.getGreenhousePots()) {
                pot.checkGrowthStatus();
            }
            rebuildGridUI();
        }

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
    }
}
