package Ap.Sut.view.game;

import Ap.Sut.model.chapters.Chapter;
import Ap.Sut.model.chapters.ChapterManager;
import Ap.Sut.model.game.*;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.game.RocketEffect;
import Ap.Sut.model.repository.DataLoader;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.stages.special.ConveyorBeltStage;
import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.user.User;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.special.RaZombie;
import Ap.Sut.model.zombies.special.TombRaiserZombie;
import Ap.Sut.model.zombies.special.ZombossZombie;
import Ap.Sut.util.Constants;
import Ap.Sut.view.TopBar;
import Ap.Sut.view.animation.ConveyorBeltRenderer;
import Ap.Sut.view.menus.MainMenuView;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.*;

public class GamePlayView extends ScreenAdapter {
    private final Game game;
    private final TextureBank textureBank;
    private final PamPlayer pamPlayer;
    private final com.badlogic.gdx.Game app;
    private final Ap.Sut.model.stages.Stage currentStage;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;

    // ===== Error Message System =====
    private float errorTimer = 0f;
    private String errorMessage = "";

    // ===== Tornado Message System =====
    private float tornadoDisplayTimer = 0f;
    private String tornadoMessage = "";
    private boolean showTornadoMessage = false;
    private static final float TORNADO_MESSAGE_DURATION = 3.0f;
    // ===== فیلدهای جدید =====
    private Label speedLabel;
    private float currentSpeedMultiplier = 1f;
    // ===== Constants =====
    private static final String LAWN_MOWER_PAM_PATH = "768/INITIAL/MOWERS/MOWER_EGYPT/MOWER_EGYPT.PAM";
    private static final float LAWN_MOWER_SCALE = 0.6f;
    public static final float VIRTUAL_WIDTH = 1280f;
    public static final float VIRTUAL_HEIGHT = 720f;
    public static final int ROWS = 5;
    public static final int COLS = 9;
    public static final float CELL_WIDTH = 82f;
    public static final float CELL_HEIGHT = 94f;
    public static final float GRID_START_X = 530f;
    public static final float GRID_START_Y = 80f;
    private static final float GRAVE_SCALE = 0.52f;
    private static final String GRAVE_PAM_PATH = "768/INITIAL/GRAVESTONES/EGYPT_HIEROGLYPH/EGYPT_HIEROGLYPH.PAM";
    private static final String SUN_PAM_PATH = "768/INITIAL/EFFECTS/SUN/SUN.PAM";
    private static final String SUN_BOMB_PAM_PATH = "768/FULL/EFFECTS/SUN_BOMB/SUN_BOMB.PAM";
    private static final float SUN_PAM_SCALE = 0.6f;
    private static final String SNOW_PEA_PROJECTILE_PAM_PATH = "768/INITIAL/EFFECTS/T_SNOW_PEA/T_SNOW_PEA.PAM";
    private static final float SNOW_PEA_PROJECTILE_SCALE = 0.6f;
    private ConveyorBeltRenderer conveyorRenderer;
    // ===== Mission Start Menu =====
    private Table missionMenuTable;
    private String missionText = "";
    private boolean missionMenuVisible = true; // در ابتدا نمایش داده شود
    private TextButton continueButton;
    // ===== UI =====
    private Stage uiStage;
    private Skin skin;
    private boolean isPaused = false;
    private Table pauseMenuTable;

    // ===== Game Over Menu Buttons =====
    private TextButton restartButton;
    private TextButton exitButton;

    // ===== Game State =====
    private float stateTime = 0f;
    private float waveAnnounceTimer = 0f;
    private String waveAnnounceText = "";
    private boolean showWaveAnnounce = false;
    private int lastWaveIndex = -1;
    private float startDelay = 5.0f;
    private boolean gameStarted = false;

    private final ChapterManager chapterManager;

    private Table gameOverMenuTable;
    private boolean isGameOverMenuVisible = false;

    // ===== Grid =====
    private float gridStartX;
    private float gridStartY;
    private float cellWidth;
    private float cellHeight;
    private TextureRegion peaRegion;
    private TextureBank textures;

    // ===== Selection =====
    private String selectedPlantForPlacement = null;
    private boolean isShovelSelected = false;

    // ===== Pause Button =====
    private final Map<Integer, LawnMowerState> lawnMowerStates = new HashMap<>();

    private BitmapFont font;
    private BitmapFont sunFont;
    private final List<Grave> graves = new ArrayList<>();
    private final Map<String, String> plantPamPaths = new HashMap<>();

    // ===== Fire Peashooter Icon =====
    private Texture firePeashooterIcon;

    // ===== Zomboss Icon and Dialogue =====
    private Texture zombossIcon;
    private String bossDialogue = "You will never defeat me!";

    // ===== Rocket Texture =====
    private Texture rocketTexture;
    // ===== فیلدهای جدید برای سرعت و شبکه =====

    private Texture whitePixel; // ← برای رسم خطوط شبکه
    // ===== Lawn Mower =====
    private static class LawnMowerState {
        boolean isTransitioning = false;
        float transitionStartTime = 0f;
        boolean isFinished = false;
    }

    // ===== Constructor =====
    public GamePlayView(com.badlogic.gdx.Game app, Game game,
                        Ap.Sut.model.stages.Stage currentStage,
                        ChapterManager chapterManager,
                        TextureBank textureBank,
                        PamPlayer pamPlayer) {
        this.app = app;
        this.game = game;
        this.currentStage = currentStage;
        this.chapterManager = chapterManager;
        this.textureBank = textureBank;
        this.pamPlayer = pamPlayer;
        this.textures = textureBank;
    }

    // ============================================================
    // SHOW
    // ============================================================
    @Override
    public void show() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera);
        viewport.apply();
        camera.position.set(VIRTUAL_WIDTH / 2f, VIRTUAL_HEIGHT / 2f, 0);

        font = new BitmapFont();
        sunFont = new BitmapFont();
        sunFont.getData().setScale(1.8f);
        sunFont.setColor(Color.WHITE);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        uiStage = new Stage(viewport);
        Gdx.input.setInputProcessor(uiStage);

        // ===== TopBar جدید با textureBank =====
        User currentUser = game.getCurrentUser();
//        TopBar topBar = TopBar.createAndAdd(currentUser, skin, uiStage, textureBank);

        // ===== whitePixel برای خطوط شبکه =====
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

        // ===== برچسب سرعت =====
        int gameSpeed = (currentUser != null) ? currentUser.getGameSpeed() : 1;
        speedLabel = new Label("Speed: x" + gameSpeed, skin);
        speedLabel.setFontScale(1.2f);
        speedLabel.setColor(Color.CYAN);
        speedLabel.setPosition(VIRTUAL_WIDTH - 180f, VIRTUAL_HEIGHT - 50f);
        uiStage.addActor(speedLabel);

        // ===== Load PAMs =====
        pamPlayer.loadAsync(LAWN_MOWER_PAM_PATH, null);
        pamPlayer.loadAsync(SNOW_PEA_PROJECTILE_PAM_PATH, null);
        pamPlayer.loadAsync("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM", null);
        pamPlayer.loadAsync("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM", null);
        pamPlayer.loadAsync("768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM", null);
        pamPlayer.loadAsync("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM", null);
        pamPlayer.loadAsync("768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_ZOMBOSS/ZOMBIE_EGYPT_ZOMBOSS.PAM", null);
        pamPlayer.loadAsync(GRAVE_PAM_PATH, null);
        pamPlayer.loadAsync(SUN_PAM_PATH, null);
        pamPlayer.loadAsync(SUN_BOMB_PAM_PATH, null);
        pamPlayer.loadAsync(Constants.FIRE_PEA_PROJECTILE_PAM, null);

        initPlantPamPaths();
        firePeashooterIcon = new Texture(Gdx.files.absolute(Constants.FIREPEASHOOTER_SEED_ICON));
        zombossIcon = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/zomboss.png.jpeg"));
        rocketTexture = new Texture(Gdx.files.absolute(Constants.ASSETS_PATH + "/rocket.png.jpeg"));

        ZombossZombie boss = game.getBossZombie();
        if (boss != null) {
            boss.setRocketTexture(rocketTexture);
        }

        for (int i = 0; i < ROWS; i++) {
            lawnMowerStates.put(i, new LawnMowerState());
        }

        calculateGridDimensions();
        if (game.isConveyorBelt()) {
            conveyorRenderer = new ConveyorBeltRenderer(
                30f, VIRTUAL_HEIGHT - 115f, 550f, game
            );
            conveyorRenderer.updateCards(game.getAvailablePlants(), textureBank);
        }
        peaRegion = textureBank.region("IMAGE_NPC_PEASHOOTER_PEASHOOTER_325X295");

        spawnGrave(1, 6, 500);
        spawnGrave(3, 7, 300);
        spawnGrave(2, 8, 100);

        createPauseButton();
        createPauseMenu();
        createGameOverMenu();

        createMissionMenu();
        TopBar topBar = TopBar.createAndAdd(currentUser, skin, uiStage, textureBank);
        topBar.getTable().right().padRight(180);
    }

    // ============================================================
    // INIT PLANT PAM PATHS
    // ============================================================
    private void initPlantPamPaths() {
        plantPamPaths.put("SUNFLOWER", "768/FULL/NPC/SUNFLOWER/SUNFLOWER.PAM");
        plantPamPaths.put("PEASHOOTER", "768/FULL/NPC/PEASHOOTER/PEASHOOTER.PAM");
        plantPamPaths.put("WALLNUT", "768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM");
        plantPamPaths.put("SNOWPEA", "768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM");
        plantPamPaths.put("REPEATER", "768/INITIAL/PLANT/REPEATER/REPEATER.PAM");
        plantPamPaths.put("FIREPEASHOOTER", "768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM");
        for (String path : plantPamPaths.values()) {
            pamPlayer.loadAsync(path, null);
        }
    }

    // ============================================================
    // UI - PAUSE
    // ============================================================
    private void createPauseButton() {
        TextureRegion pauseTexture = textureBank.region("IMAGE_UI_HUD_INGAME_PAUSE_BUTTON");
        if (pauseTexture == null) return;

        ImageButton pauseButton = new ImageButton(new TextureRegionDrawable(pauseTexture));
        pauseButton.setSize(70, 70);
        pauseButton.setPosition(110f, 20f);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePause();
            }
        });
        uiStage.addActor(pauseButton);
    }
    // ============================================================
// رسم خطوط شبکه‌بندی قرمز
// ============================================================

    private void drawGridLines(SpriteBatch batch) {
        float lineWidth = 2f;
        batch.setColor(Color.RED);

        // ===== خطوط افقی (بین ردیف‌ها) =====
        for (int r = 0; r <= ROWS; r++) {
            float y = GRID_START_Y + (r * CELL_HEIGHT) -10f;
            batch.draw(whitePixel, GRID_START_X, y, COLS * CELL_WIDTH, lineWidth);
        }

        // ===== خطوط عمودی (بین ستون‌ها) =====
        for (int c = 0; c <= COLS; c++) {
            float x = GRID_START_X + (c * CELL_WIDTH);
            batch.draw(whitePixel, x, GRID_START_Y, lineWidth, ROWS * CELL_HEIGHT);
        }

        batch.setColor(Color.WHITE);
    }
    private void createGameOverMenu() {
        gameOverMenuTable = new Table();
        gameOverMenuTable.setFillParent(true);
        gameOverMenuTable.center();

        TextureRegionDrawable bgDrawable = new TextureRegionDrawable(createSolidColorTexture(0f, 0f, 0f, 0.8f));
        gameOverMenuTable.setBackground(bgDrawable);

        Label title = new Label("", skin);
        title.setFontScale(3.5f);

        restartButton = new TextButton("🔄 RESTART", skin);
        exitButton = new TextButton("🚪 EXIT", skin);

        for (TextButton btn : new TextButton[]{restartButton, exitButton}) {
            btn.getLabel().setFontScale(2f);
            btn.setSize(300, 70);
        }

        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartGame();
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                saveAndExit();
            }
        });

        gameOverMenuTable.add(title).padBottom(40).row();
        gameOverMenuTable.add(restartButton).width(300).height(70).padBottom(15).row();
        gameOverMenuTable.add(exitButton).width(300).height(70).row();

        gameOverMenuTable.setVisible(false);
        uiStage.addActor(gameOverMenuTable);
    }
    private String getPlantForStage(String stageId) {
        // حذف فاصله‌ها برای تطابق با کیس‌های تعریف‌شده
        String cleanId = stageId.replace(" ", "");

        return switch (cleanId) {
            // ===== مصر باستان =====
            case "AncientEgypt_0" -> "CabbagePult";
            case "AncientEgypt_1" -> "SnowPea";
            case "AncientEgypt_2" -> "Repeater";
            case "AncientEgypt_3" -> "CherryBomb";

            // ===== غارهای یخی =====
            case "FrostbiteCaves_0" -> "BonkChoy";
            case "FrostbiteCaves_1" -> "Chomper";
            case "FrostbiteCaves_2" -> "TallNut";
            case "FrostbiteCaves_3" -> "Jalapeno";

            // ===== ساحل موج بزرگ =====
            case "BigWaveBeach_0" -> "LilyPad";
            case "BigWaveBeach_1" -> "Torchwood";
            case "BigWaveBeach_2" -> "Threepeater";
            case "BigWaveBeach_3" -> "MelonPult";

            // ===== قرون وسطی =====
            case "DarkAges_0" -> "SunShroom";
            case "DarkAges_1" -> "MagnetShroom";
            case "DarkAges_2" -> "PotatoMine";
            case "DarkAges_3" -> "WinterMelon";

            default -> {
                System.out.println("⚠️ Unknown stage ID (after cleaning): '" + cleanId + "' (original: '" + stageId + "')");
                yield null;
            }
        };
    }
    private void showGameOverMenu(boolean isWin) {
        isGameOverMenuVisible = true;
        gameOverMenuTable.setVisible(true);

        User user = game.getCurrentUser();
        if (user != null) {
            user.incrementGamesPlayed();

            if (isWin) {
                user.addCoins(game.getCoinsEarned());
                user.addDiamonds(game.getDiamondsEarned());
                int earnedPoints = game.getMewoPointsEarned();
                if (earnedPoints > user.getMaxMewoPoint()) {
                    user.setMaxMewoPoint(earnedPoints);
                }

                if (currentStage != null) {
                    currentStage.complete();
                }

                // 1. پیدا کردن فصل و ایندکس مرحله بدون وابستگی به Reference
                String chapterName = game.getChapterName();
                int stageIndex = 0;

                if (chapterManager != null) {
                    Chapter ch = chapterManager.getChapterByName(chapterName);
                    if (ch == null && !chapterManager.getChapters().isEmpty()) {
                        ch = chapterManager.getChapter(0);
                    }
                    if (ch != null && currentStage != null) {
                        for (int i = 0; i < ch.getTotalStages(); i++) {
                            if (ch.getStage(i).getName().equalsIgnoreCase(currentStage.getName())) {
                                stageIndex = i;
                                break;
                            }
                        }
                    }
                }

                // 2. ساخت کلید یکپارچه و ثبت آن در دیتای کاربر
                String uniqueId = chapterName + "_" + stageIndex;
                user.addCompletedStage(uniqueId);
                if (chapterManager != null) {
                    chapterManager.completeStage(chapterName, stageIndex);
                }

                // 3. آنلاک گیاه متناظر مرحله
                String unlockedPlant = getPlantForStage(uniqueId);
                if (unlockedPlant != null && !user.isPlantUnlocked(unlockedPlant)) {
                    user.addUnlockedPlant(unlockedPlant);
                    user.getPlantLevels().putIfAbsent(unlockedPlant, 1);
                    user.addSeedPackets(unlockedPlant, 5);

                    Ap.Sut.model.news.News news = new Ap.Sut.model.news.News(
                        "plant_" + unlockedPlant,
                        "🌱 New Plant Unlocked!",
                        "You unlocked " + unlockedPlant + "! Available now in seed selection.",
                        java.time.LocalDateTime.now()
                    );
                    user.addNews(news);
                    System.out.println("✅ Plant unlocked: " + unlockedPlant + " for stage: " + uniqueId);
                }
            }

            DataSaver.saveAll();
            System.out.println("✅ Stage completion and user progress saved successfully!");
        }

        Label title = (Label) gameOverMenuTable.getChildren().get(0);
        if (isWin) {
            title.setText("🎉 YOU WIN! 🎉");
            title.setColor(Color.GREEN);
            restartButton.setVisible(false);
        } else {
            title.setText("💀 GAME OVER! 💀");
            title.setColor(Color.RED);
            restartButton.setVisible(true);
        }
        exitButton.setVisible(true);
    }


    private Chapter findChapterByStage(Ap.Sut.model.stages.Stage stage) {
        if (chapterManager == null) return null;
        for (Chapter ch : chapterManager.getChapters()) {
            if (ch.getStages().contains(stage)) {
                return ch;
            }
        }
        return null;
    }

    private void createPauseMenu() {
        pauseMenuTable = new Table();
        pauseMenuTable.setFillParent(true);
        pauseMenuTable.center();

        TextureRegionDrawable bgDrawable = new TextureRegionDrawable(createSolidColorTexture(0.1f, 0.1f, 0.1f, 0.85f));
        pauseMenuTable.setBackground(bgDrawable);

        Label title = new Label("PAUSED", skin);
        title.setFontScale(2.8f);
        title.setColor(Color.GOLD);
        pauseMenuTable.add(title).padBottom(40).row();

        TextButton resumeBtn = new TextButton("RESUME", skin);
        TextButton restartBtn = new TextButton("RESTART", skin);
        TextButton saveExitBtn = new TextButton("SAVE & EXIT", skin);

        for (TextButton btn : new TextButton[]{resumeBtn, restartBtn, saveExitBtn}) {
            btn.getLabel().setFontScale(1.8f);
            btn.setSize(300, 60);
        }

        resumeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePause();
            }
        });

        restartBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartGame();
            }
        });

        saveExitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                saveAndExit();
            }
        });

        pauseMenuTable.add(resumeBtn).width(300).height(60).padBottom(15).row();
        pauseMenuTable.add(restartBtn).width(300).height(60).padBottom(15).row();
        pauseMenuTable.add(saveExitBtn).width(300).height(60).row();

        pauseMenuTable.setVisible(false);
        uiStage.addActor(pauseMenuTable);
    }

    private TextureRegion createSolidColorTexture(float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegion(texture);
    }

    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            pauseMenuTable.setVisible(true);
            System.out.println("⏸️ Game Paused");
        } else {
            pauseMenuTable.setVisible(false);
            System.out.println("▶️ Game Resumed");
        }
    }

    private void restartGame() {
        String chapterName = game.getChapterName();
        int difficulty = game.getDifficulty();
        User user = game.getCurrentUser();
        List<String> plants = game.getAvailablePlants();
        List<String> boosted = game.getBoostedPlants();

        Game newGame = new Game(difficulty);
        newGame.setUser(user);
        newGame.setChapter(chapterName);
        newGame.setAvailablePlants(plants);
        newGame.setBoostedPlants(boosted);

        if (currentStage != null) {
            currentStage.setupGame(newGame);
        }
//C:/Users/ASUS/Desktop/sd/Assets
        PamPlayer newPamPlayer = new PamPlayer(textureBank, Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets"));
        GamePlayView newView = new GamePlayView(app, newGame, currentStage, chapterManager, textureBank, newPamPlayer);
        app.setScreen(newView);
        dispose();
    }

    private void saveAndExit() {
        DataSaver.saveAll();
        Map<String, User> users = DataLoader.getUsers();
        User currentUser = game.getCurrentUser();
        app.setScreen(new MainMenuView(app, users, currentUser, textureBank));
        dispose();
    }

    // ============================================================
    // UI - WAVE ANNOUNCEMENT
    // ============================================================
    private void checkAndTriggerWaveAnnounce() {
        int currentWaveIdx = game.getCurrentWave();
        if (currentWaveIdx != lastWaveIndex) {
            lastWaveIndex = currentWaveIdx;
            if (currentWaveIdx == game.getTotalWaves() - 1) {
                showWaveAnnounce("⚡ THE FINAL WAVE HAS COME! ⚡");
            } else {
                showWaveAnnounce("🌊 Wave " + (currentWaveIdx + 1) + " started!");
            }
        }
    }

    private void showWaveAnnounce(String text) {
        waveAnnounceText = text;
        waveAnnounceTimer = 0f;
        showWaveAnnounce = true;
    }

    private void drawWaveAnnouncement() {
        if (!showWaveAnnounce) return;

        float alpha = 1f;
        if (waveAnnounceTimer < 0.5f) {
            alpha = waveAnnounceTimer / 0.5f;
        } else if (waveAnnounceTimer > 2.5f) {
            alpha = 1f - ((waveAnnounceTimer - 2.5f) / 0.5f);
        }
        alpha = Math.max(0f, Math.min(1f, alpha));

        if (font != null) {
            font.setColor(1f, 0.2f, 0.2f, alpha);
            font.getData().setScale(2f);
            font.draw(batch, waveAnnounceText, VIRTUAL_WIDTH / 2f - 180f, VIRTUAL_HEIGHT / 2f + 40f);
            font.getData().setScale(1f);
            font.setColor(Color.WHITE);
        }

        if (!isPaused) {
            waveAnnounceTimer += Gdx.graphics.getDeltaTime();
            if (waveAnnounceTimer > 3f) {
                showWaveAnnounce = false;
            }
        }
    }

    // ============================================================
    // UI - TORNADO MESSAGE
    // ============================================================
    private void showTornadoMessage(int column, int lane) {
        tornadoMessage = "🌪️ TORNADO! A zombie emerged at column " + (column + 1) + "!";
        tornadoDisplayTimer = 0f;
        showTornadoMessage = true;
    }

    private void drawTornadoMessage() {
        if (!showTornadoMessage) return;

        float alpha = 1f;
        if (tornadoDisplayTimer < 0.5f) {
            alpha = tornadoDisplayTimer / 0.5f;
        } else if (tornadoDisplayTimer > TORNADO_MESSAGE_DURATION - 0.5f) {
            alpha = 1f - ((tornadoDisplayTimer - (TORNADO_MESSAGE_DURATION - 0.5f)) / 0.5f);
        }
        alpha = Math.max(0f, Math.min(1f, alpha));

        batch.setColor(1f, 0.7f, 0.2f, 0.8f * alpha);
        batch.draw(createSolidColorTexture(1f, 0.7f, 0.2f, 0.8f),
                VIRTUAL_WIDTH / 2f - 220f,
                VIRTUAL_HEIGHT - 140f,
                440f, 70f);
        batch.setColor(Color.WHITE);

        if (font != null) {
            font.setColor(1f, 1f, 1f, alpha);
            font.getData().setScale(1.8f);
            font.draw(batch, tornadoMessage, VIRTUAL_WIDTH / 2f - 200f, VIRTUAL_HEIGHT - 100f);
            font.getData().setScale(1f);
            font.setColor(Color.WHITE);
        }

        tornadoDisplayTimer += Gdx.graphics.getDeltaTime();
        if (tornadoDisplayTimer > TORNADO_MESSAGE_DURATION) {
            showTornadoMessage = false;
        }
    }

    // ============================================================
    // WAVE PROGRESS BAR
    // ============================================================
    private void drawWaveProgressBar() {
        TextureRegion progressBg = textureBank.region("IMAGE_UI_HUD_INGAME_PROGRESS_METER");
        TextureRegion progressFill = textureBank.region("IMAGE_UI_GENERIC_VTB");
        TextureRegion zombieIcon = textureBank.region("IMAGE_UI_HUD_LOD_LOD_IMP_WEEK");
        TextureRegion flagIcon = textureBank.region("IMAGE_ZOMBIE_ZOMBIE_TUTORIAL_FLAG_ZOMBIE_TUTORIAL_FLAG_123X95");

        if (progressBg == null || progressFill == null) return;

        float barWidth = 420f;
        float barHeight = 32f;
        float barX = (VIRTUAL_WIDTH - barWidth) / 2f;
        float barY = 25f;

        float progress = Math.min(1.0f, Math.max(0.0f, game.getZombieProgress()));

        batch.draw(progressBg, barX, barY, barWidth, barHeight);

        float fillWidth = (barWidth - 8f) * progress;
        if (fillWidth > 2f) {
            int srcWidth = (int) (progressFill.getRegionWidth() * progress);
            if (srcWidth > 0) {
                TextureRegion croppedFill = new TextureRegion(
                        progressFill,
                        progressFill.getRegionWidth() - srcWidth,
                        0,
                        srcWidth,
                        progressFill.getRegionHeight()
                );
                batch.draw(croppedFill, (barX + barWidth - 4f) - fillWidth, barY + 4f, fillWidth, barHeight - 8f);
            }
        }

        int totalWaves = game.getTotalWaves();
        if (totalWaves > 0 && flagIcon != null) {
            for (int i = 1; i <= totalWaves; i++) {
                float waveRatio = (float) i / totalWaves;
                float flagX = (barX + barWidth - 4f) - ((barWidth - 8f) * waveRatio);
                boolean waveReached = progress >= waveRatio;
                float flagY = waveReached ? (barY + barHeight + 2f) : (barY + barHeight - 8f);
                batch.draw(flagIcon, flagX - 12f, flagY, 28f, 22f);
            }
        }

        if (zombieIcon != null) {
            float iconSize = 44f;
            float iconX = (barX + barWidth - 4f) - fillWidth - (iconSize / 2f);
            float iconY = barY + (barHeight / 2f) - (iconSize / 2f) + 2f;
            batch.draw(zombieIcon, iconX, iconY, iconSize, iconSize);
        }
    }

    // ===== رسم نوار جان باس (Zomboss) =====
    private void drawBossHealthBar() {
        ZombossZombie boss = game.getBossZombie();
        if (boss == null || !boss.isAlive()) return;

        float barWidth = 420f;
        float barHeight = 32f;
        float barX = (VIRTUAL_WIDTH - barWidth) / 2f;
        float barY = 25f;

        batch.setColor(0.2f, 0.2f, 0.2f, 1f);
        batch.draw(createSolidColorTexture(0.2f, 0.2f, 0.2f, 1f), barX, barY, barWidth, barHeight);

        int segments = boss.getCurrentSegment();
        float segmentWidth = (barWidth - 8f) / 3f;
        for (int i = 0; i < segments; i++) {
            float segX = barX + 4f + i * segmentWidth;
            batch.setColor(1f, 0.2f, 0.2f, 1f);
            batch.draw(createSolidColorTexture(1f, 0.2f, 0.2f, 1f), segX, barY + 4f, segmentWidth - 4f, barHeight - 8f);
        }

        if (zombossIcon != null) {
            batch.draw(zombossIcon, barX - 50, barY - 10, 55, 55);
        }
        batch.setColor(Color.WHITE);
    }

    private void drawBossDialogue() {
        ZombossZombie boss = game.getBossZombie();
        if (boss == null || boss.getCurrentState() != ZombossZombie.State.DIE_TALK) return;

        // موقعیت بالای سر زامباس (سمت راست زمین)
        float bossX = GRID_START_X + 8.0f * CELL_WIDTH;
        float bossY = GRID_START_Y + (boss.getTopRow() * CELL_HEIGHT) + CELL_HEIGHT + 30f;

        // ابعاد باکس
        float boxWidth = 350f;
        float boxHeight = 70f;
        float boxX = bossX - boxWidth / 2f;
        float boxY = bossY;

        // پس‌زمینه باکس (نه کل صفحه)
        batch.setColor(0.1f, 0.1f, 0.1f, 0.85f);
        batch.draw(createSolidColorTexture(0.1f, 0.1f, 0.1f, 0.85f), boxX, boxY, boxWidth, boxHeight);

        // حاشیه طلایی
        batch.setColor(Color.GOLD);
        batch.draw(createSolidColorTexture(1f, 0.84f, 0f, 0.8f), boxX, boxY, boxWidth, 3f);
        batch.draw(createSolidColorTexture(1f, 0.84f, 0f, 0.8f), boxX, boxY + boxHeight - 3f, boxWidth, 3f);

        // متن
        if (font != null) {
            font.setColor(Color.GOLD);
            font.getData().setScale(1.2f);
            font.draw(batch, bossDialogue, boxX + 20f, boxY + boxHeight / 2f + 10f);
            font.getData().setScale(1f);
            font.setColor(Color.WHITE);
        }
    }
    private void handleConveyorInput() {
        if (conveyorRenderer == null) return;

        Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(touchPos);

        if (Gdx.input.justTouched()) {
            for (ConveyorBeltRenderer.ConveyorCard card : conveyorRenderer.getCards()) {
                float cardWidth = 70f;
                float cardHeight = 95f;
                boolean isInside = (touchPos.x >= card.x) && (touchPos.x <= card.x + cardWidth) &&
                        (touchPos.y >= card.y) && (touchPos.y <= card.y + cardHeight);
                if (isInside) {
                    if (card.plantName.equals(selectedPlantForPlacement)) {
                        selectedPlantForPlacement = null;
                        System.out.println("Deselected plant: " + card.plantName);
                    } else {
                        selectedPlantForPlacement = card.plantName;
                        System.out.println("Ready to plant: " + card.plantName);
                    }
                    return;
                }
            }
        }
    }

    // ============================================================
    // DRAW METHODS
    // ============================================================
    private void drawBackground() {
        TextureRegion bgLeft = textureBank.region("IMAGE_BACKGROUNDS_EGYPT_TEXTURE_LEFT");
        TextureRegion bgCenter = textureBank.region("IMAGE_BACKGROUNDS_EGYPT_TEXTURE");
        float leftWidth = (bgLeft != null) ? bgLeft.getRegionWidth() : 280f;
        if (bgLeft != null) {
            batch.draw(bgLeft, 0, 0, leftWidth, VIRTUAL_HEIGHT);
        }
        if (bgCenter != null) {
            batch.draw(bgCenter, leftWidth, 0, bgCenter.getRegionWidth(), VIRTUAL_HEIGHT);
        }
    }

    private void drawLawnMowers() {
        for (LawnMower mower : game.getLawnMowers()) {
            if (mower.isUsed()) continue;
            float worldX = GRID_START_X + (mower.getPositionX() * CELL_WIDTH);
            float worldY = GRID_START_Y + (mower.getRow() * CELL_HEIGHT) + (CELL_HEIGHT / 2f);
            String clip = mower.isTriggered() ? "transition" : "idle";
            drawLawnMowerAnimation(worldX, worldY, clip, stateTime, true, LAWN_MOWER_SCALE);
        }
    }

    private void drawLawnMowerAnimation(float x, float y, String animName, float animTime, boolean loop, float scale) {
        batch.end();
        Matrix4 oldTransform = batch.getTransformMatrix().cpy();
        Matrix4 newTransform = oldTransform.cpy();
        newTransform.scale(scale, scale, 1.0f);
        batch.setTransformMatrix(newTransform);
        batch.begin();

        pamPlayer.draw(batch, LAWN_MOWER_PAM_PATH, animName, animTime, x / scale, y / scale, loop);

        batch.end();
        batch.setTransformMatrix(oldTransform);
        batch.begin();
    }

    private void drawGravesFromModel() {
        Tile[][] grid = game.getGrid();
        if (grid == null) {
            drawGraves();
            return;
        }

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Tile tile = grid[r][c];
                if (tile instanceof Ap.Sut.model.tiles.GraveTile) {
                    Ap.Sut.model.tiles.GraveTile graveTile = (Ap.Sut.model.tiles.GraveTile) tile;
                    if (graveTile.isDestroyed()) continue;

                    float cellCenterX = GRID_START_X + (c * CELL_WIDTH) + (CELL_WIDTH / 2f);
                    float cellBaseY = GRID_START_Y + (r * CELL_HEIGHT) + (CELL_HEIGHT / 2f);

                    float ratio = (float) graveTile.getHealth() / graveTile.getMaxHealth();
                    String animName = "undamaged";
                    if (ratio <= 0.2f) animName = "damage4";
                    else if (ratio <= 0.4f) animName = "damage3";
                    else if (ratio <= 0.6f) animName = "damage2";
                    else if (ratio <= 0.8f) animName = "damage1";

                    batch.end();
                    batch.getTransformMatrix().idt();
                    batch.getTransformMatrix().translate(cellCenterX, cellBaseY, 0);
                    batch.getTransformMatrix().scale(GRAVE_SCALE, GRAVE_SCALE, 1f);
                    batch.getTransformMatrix().translate(-cellCenterX, -cellBaseY, 0);
                    batch.begin();

                    pamPlayer.draw(batch, GRAVE_PAM_PATH, animName, stateTime, cellCenterX, cellBaseY, true);

                    batch.end();
                    batch.getTransformMatrix().idt();
                    batch.begin();
                }
            }
        }
    }

    private void drawGraves() {
        for (Grave grave : graves) {
            if (grave.isDestroyed()) continue;
            float cellCenterX = GRID_START_X + (grave.col * CELL_WIDTH) + (CELL_WIDTH / 2f);
            float cellBaseY = GRID_START_Y + (grave.row * CELL_HEIGHT) + (CELL_HEIGHT / 2f);
            String animName = grave.getAnimationName();

            batch.end();
            batch.getTransformMatrix().idt();
            batch.getTransformMatrix().translate(cellCenterX, cellBaseY, 0);
            batch.getTransformMatrix().scale(GRAVE_SCALE, GRAVE_SCALE, 1f);
            batch.getTransformMatrix().translate(-cellCenterX, -cellBaseY, 0);
            batch.begin();

            pamPlayer.draw(batch, GRAVE_PAM_PATH, animName, stateTime, cellCenterX, cellBaseY, true);

            batch.end();
            batch.getTransformMatrix().idt();
            batch.begin();
        }
    }

    private void drawPlacedPlants() {
        Tile[][] grid = game.getGrid();
        if (grid == null) return;

        float plantScale = 0.13f;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Tile tile = grid[r][c];
                if (tile == null || tile.getPlant() == null) continue;

                Plant plant = tile.getPlant();
                if (!plant.isAlive()) continue;

                if (plant.getName().equals("WallNut")) {
                    plantScale = 0.45f;
                } else if (plant.getName().equals("SnowPea") || plant.getName().equals("Repeater") || plant.getName().equals("FirePeashooter")) {
                    plantScale = 0.6f;
                } else {
                    plantScale = 0.13f;
                }

                String plantNameUpper = plant.getName().toUpperCase();
                String pamPath = plantPamPaths.get(plantNameUpper);
                if (pamPath == null) continue;

                float cellCenterX = GRID_START_X + (c * CELL_WIDTH) + (CELL_WIDTH / 2f);
                float cellBaseY = GRID_START_Y + (r * CELL_HEIGHT) + 60f;

                String animName = plant.getCurrentAnimation();

                batch.end();
                Matrix4 oldTransform = batch.getTransformMatrix().cpy();
                batch.getTransformMatrix().translate(cellCenterX, cellBaseY, 0);
                batch.getTransformMatrix().scale(plantScale, plantScale, 1f);
                batch.getTransformMatrix().translate(-cellCenterX, -cellBaseY, 0);
                batch.begin();

                pamPlayer.draw(batch, pamPath, animName, stateTime, cellCenterX, cellBaseY, true);

                batch.end();
                batch.setTransformMatrix(oldTransform);
                batch.begin();
            }
        }
    }

    private void drawZombies() {
        List<Zombie> allZombies = new ArrayList<>();
        allZombies.addAll(game.getActiveZombies());
        allZombies.addAll(game.getDyingZombies());

        // رسم زامبی‌های معمولی
        if (!allZombies.isEmpty()) {
            allZombies.sort(Comparator.comparingInt(Zombie::getLane));
            float zombieScale = 0.588f;

            for (Zombie zombie : allZombies) {
                boolean isEating = game.getPlantInFront(zombie) != null;
                boolean isAlive = zombie.isAlive();

                float renderX = GRID_START_X + ((float) zombie.getPositionX() * CELL_WIDTH);
                float renderY = GRID_START_Y + (zombie.getLane() * CELL_HEIGHT) + (CELL_HEIGHT / 2f);

                if (isAlive) {
                    String animName = zombie.getCurrentAnimation(isEating);
                    float animTime = stateTime * 2f;
                    drawZombieAnimation(zombie, animName, animTime, renderX, renderY, true, zombieScale);
                } else {
                    float deathTime = zombie.getDeathTimer() * 0.05f;
                    for (String animName : zombie.getDeathAnimations()) {
                        drawZombieAnimation(zombie, animName, deathTime, renderX, renderY, false, zombieScale);
                    }
                }
            }
        }

        /// رسم زامباس
        if (game.isBossStage() && game.getBossZombie() != null) {
            ZombossZombie boss = game.getBossZombie();
            if (boss.isAlive() || !boss.isDeathAnimationFinished()) {
                String animName = boss.getCurrentAnimation(false);
                float animTime = stateTime * 2f;
                float renderX = GRID_START_X + ((float) boss.getPositionX() * CELL_WIDTH); // ✅ تغییر
                float renderY = GRID_START_Y + (boss.getTopRow() * CELL_HEIGHT) + CELL_HEIGHT / 2f;
                drawZombieAnimation(boss, animName, animTime, renderX, renderY, true, 0.8f);
            }
        }
    }

    private void drawBones() {
        for (Zombie zombie : game.getActiveZombies()) {
            if (zombie instanceof TombRaiserZombie) {
                TombRaiserZombie tr = (TombRaiserZombie) zombie;
                // در صورت نیاز استخوان‌ها را رسم کنید
            }
        }
    }

    private void drawBoneAt(int row, int col) {
        float x = GRID_START_X + (col * CELL_WIDTH) + CELL_WIDTH/2f;
        float y = GRID_START_Y + (row * CELL_HEIGHT) + CELL_HEIGHT/2f;
        batch.setColor(Color.WHITE);
        batch.draw(createSolidColorTexture(1f,1f,1f,1f), x-10, y-10, 20, 20);
        batch.setColor(Color.WHITE);
    }

    private void drawSeedBank() {
        List<String> availablePlants = game.getAvailablePlants();
        if (availablePlants == null || availablePlants.isEmpty()) return;

        boolean isConveyor = game.isConveyorBelt();

        if (isConveyor) {
            float beltX = 10f;
            float beltY = VIRTUAL_HEIGHT - 130f;
            float beltWidth = 570f;
            float beltHeight = 95f;

            batch.setColor(0.3f, 0.22f, 0.15f, 0.95f);
            batch.draw(createSolidColorTexture(0.3f, 0.22f, 0.15f, 0.95f), beltX, beltY, beltWidth, beltHeight);

            batch.setColor(0.8f, 0.65f, 0.25f, 0.7f);
            batch.draw(createSolidColorTexture(0.8f, 0.65f, 0.25f, 0.7f), beltX, beltY, beltWidth, 2f);
            batch.draw(createSolidColorTexture(0.8f, 0.65f, 0.25f, 0.7f), beltX, beltY + beltHeight - 2f, beltWidth, 2f);

            batch.setColor(0.2f, 0.15f, 0.1f, 0.4f);
            for (float x = beltX + 25f; x < beltX + beltWidth - 15f; x += 35f) {
                batch.draw(createSolidColorTexture(0.2f, 0.15f, 0.1f, 0.4f), x, beltY + 8f, 3f, beltHeight - 16f);
            }

            if (font != null) {
                font.setColor(0f, 0f, 0f, 0.4f);
                font.getData().setScale(0.9f);
                font.draw(batch, "⚙ CONVEYOR BELT", beltX + 12f, beltY + beltHeight - 8f);
                font.setColor(0.9f, 0.8f, 0.4f, 1f);
                font.draw(batch, "⚙ CONVEYOR BELT", beltX + 10f, beltY + beltHeight - 6f);
                font.setColor(Color.WHITE);
                font.getData().setScale(1f);
            }

            batch.setColor(Color.WHITE);
            return;
        }

        int currentSun = game.getSunManager().getCurrentSun();
        TextureRegion cardBg = textureBank.region("IMAGE_UI_HUD_WORLDMAP_LEVEL_COUNTER");
        TextureRegion selectHighlight = textureBank.region("IMAGE_UI_PACKETS_SELECT");
        TextureRegion goldBg = textureBank.region("IMAGE_BACKGROUNDS_GOLDTILE_GOLDTILE_207X230");

        float startX = 20f;
        float startY = VIRTUAL_HEIGHT - 110f;
        float cardWidth = 70f;
        float cardHeight = 95f;
        float padding = 10f;

        Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(touchPos);

        for (int i = 0; i < availablePlants.size(); i++) {
            String plantName = availablePlants.get(i);
            float x = startX + i * (cardWidth + padding);

            Plant plantModel = PlantFactory.createPlant(plantName);
            int sunCost = (plantModel != null) ? plantModel.getSunCost() : 0;
            boolean canAfford = currentSun >= sunCost;

            boolean isReady = game.isPlantReady(plantName);
            float cooldownRemaining = game.getPlantCooldownRemaining(plantName);
            boolean isBoosted = game.isPlantBoosted(plantName);

            if (isBoosted && goldBg != null) {
                batch.setColor(1f, 0.85f, 0.1f, 0.85f);
                float extraSize = 30f;
                float drawX = x - 2f - extraSize/2;
                float drawY = startY - 2f - extraSize/2;
                float drawWidth = cardWidth + 4f + extraSize;
                float drawHeight = cardHeight + 4f + extraSize;
                batch.draw(goldBg, drawX, drawY, drawWidth, drawHeight);
                batch.setColor(Color.WHITE);
            }

            if (!isReady) {
                batch.setColor(0.3f, 0.3f, 0.3f, 0.8f);
            } else if (isBoosted) {
                batch.setColor(canAfford ? new Color(1f, 1f, 1f, 0.5f) : new Color(0.4f, 0.4f, 0.4f, 0.35f));
            } else {
                batch.setColor(canAfford ? Color.WHITE : new Color(0.4f, 0.4f, 0.4f, 0.7f));
            }
            if (cardBg != null) {
                batch.draw(cardBg, x, startY, cardWidth, cardHeight);
            }

            batch.setColor(Color.WHITE);
            if (plantName.equals("FirePeashooter")) {
                if (firePeashooterIcon != null) {
                    batch.draw(firePeashooterIcon, x + 5f, startY + 25f, 60f, 60f);
                }
            } else {
                String textureKey = "IMAGE_UI_PACKETS_" + plantName.toUpperCase();
                TextureRegion plantRegion = textureBank.region(textureKey);
                if (plantRegion != null) {
                    batch.draw(plantRegion, x + 5f, startY + 25f, 60f, 60f);
                }
            }

            if (font != null) {
                font.setColor(isReady ? (canAfford ? Color.YELLOW : Color.RED) : Color.GRAY);
                font.draw(batch, "☀" + sunCost, x + 15f, startY + 20f);

                if (!isReady) {
                    font.setColor(Color.RED);
                    font.getData().setScale(0.7f);
                    String timeText = String.format("%.1f", cooldownRemaining) + "s";
                    font.draw(batch, timeText, x + 18f, startY + 5f);
                    font.getData().setScale(1f);
                }

                font.setColor(Color.WHITE);
            }

            if (plantName.equals(selectedPlantForPlacement) && selectHighlight != null) {
                batch.setColor(1f, 1f, 1f, 1f);
                batch.draw(selectHighlight, x - 2f, startY - 2f, cardWidth + 4f, cardHeight + 4f);
            }

            batch.setColor(Color.WHITE);

            boolean isInsideCard = (touchPos.x >= x) && (touchPos.x <= x + cardWidth) &&
                    (touchPos.y >= startY) && (touchPos.y <= startY + cardHeight);

            if (isInsideCard && Gdx.input.justTouched() && isReady) {
                if (canAfford) {
                    if (plantName.equals(selectedPlantForPlacement)) {
                        selectedPlantForPlacement = null;
                        System.out.println("Deselected plant: " + plantName);
                    } else {
                        selectedPlantForPlacement = plantName;
                        System.out.println("Ready to plant: " + plantName);
                    }
                } else {
                    errorMessage = "❌ Not enough sun! Need " + sunCost;
                    errorTimer = 2.0f;
                    System.out.println("Not enough sun for: " + plantName + " (Needs: " + sunCost + ")");
                }
            }
        }
    }

    private void drawDeadLine() {
        if (!(currentStage instanceof Ap.Sut.model.stages.special.DeadLineStage)) {
            return;
        }

        Ap.Sut.model.stages.special.DeadLineStage deadLineStage =
                (Ap.Sut.model.stages.special.DeadLineStage) currentStage;

        int deadLineCol = deadLineStage.getDeadLineX();

        float lineX = GRID_START_X + (deadLineCol * CELL_WIDTH);
        float lineY = GRID_START_Y;
        float lineHeight = ROWS * CELL_HEIGHT;

        batch.setColor(Color.RED);
        batch.draw(createSolidColorTexture(1f, 0f, 0f, 0.8f),
                lineX - 2f, lineY, 4f, lineHeight);

        batch.setColor(Color.WHITE);
        batch.draw(createSolidColorTexture(1f, 1f, 1f, 0.3f),
                lineX - 5f, lineY, 10f, lineHeight);
        batch.setColor(Color.WHITE);
    }

    private void drawZombieAnimation(Zombie zombie, String animName, float animTime,
                                     float renderX, float renderY, boolean loop, float scale) {
        batch.end();
        Matrix4 oldTransform = batch.getTransformMatrix().cpy();
        Matrix4 newTransform = oldTransform.cpy();
        newTransform.scale(scale, scale, 1.0f);
        batch.setTransformMatrix(newTransform);
        batch.begin();

        Map<String, Boolean> partsVisibility = zombie.getPartsVisibility();

        pamPlayer.draw(batch, zombie.getPamPath(), animName, animTime,
                renderX / scale, renderY / scale, loop, partsVisibility);

        batch.end();
        batch.setTransformMatrix(oldTransform);
        batch.begin();
    }

    private void drawProjectiles() {
        if (game == null) return;

        List<Ap.Sut.model.projectiles.Projectile> projectiles = game.getActiveProjectiles();
        if (projectiles == null || projectiles.isEmpty()) return;

        for (Ap.Sut.model.projectiles.Projectile p : projectiles) {
            if (p == null || !p.isActive()) continue;

            float drawX = GRID_START_X + (p.getX() * CELL_WIDTH);
            float drawY = GRID_START_Y + (p.getLane() * CELL_HEIGHT) + (CELL_HEIGHT / 2f);

            if (p.isFire()) {
                pamPlayer.draw(batch, Constants.FIRE_PEA_PROJECTILE_PAM, "animation", stateTime, drawX, drawY, true, null);
            } else if (p.isIce()) {
                drawSnowPeaProjectile(drawX, drawY);
            } else {
                float peaSize = 32f;
                batch.draw(peaRegion, drawX, drawY - peaSize / 2f, peaSize, peaSize);
            }
        }
    }

    private void drawSnowPeaProjectile(float x, float y) {
        float scale = SNOW_PEA_PROJECTILE_SCALE;

        batch.end();
        Matrix4 oldTransform = batch.getTransformMatrix().cpy();
        batch.getTransformMatrix().translate(x, y, 0);
        batch.getTransformMatrix().scale(scale, scale, 1f);
        batch.getTransformMatrix().translate(-x, -y, 0);
        batch.begin();

        pamPlayer.draw(batch, SNOW_PEA_PROJECTILE_PAM_PATH, "animation", stateTime, x, y, true);

        batch.end();
        batch.setTransformMatrix(oldTransform);
        batch.begin();
    }

    private void drawSunCounter() {
        TextureRegion bgBox = textureBank.region("IMAGE_UI_HUD_WORLDMAP_LEVEL_COUNTER");
        TextureRegion sunIcon = textureBank.region("IMAGE_UI_SEASONS_UNCOMPRESSED_PVZ2_SEASONS_UIASSET_ICON_SUN");

        if (bgBox == null || sunIcon == null) return;

        float boxWidth = 140f;
        float boxHeight = 50f;
        float boxX = VIRTUAL_WIDTH - boxWidth - 20f;
        float boxY = VIRTUAL_HEIGHT - boxHeight - 15f;

        batch.draw(bgBox, boxX, boxY, boxWidth, boxHeight);

        float sunSize = 55f;
        float sunX = boxX - (sunSize / 3f);
        float sunY = boxY + (boxHeight - sunSize) / 2f;

        batch.draw(sunIcon, sunX, sunY, sunSize, sunSize);

        int currentSun = game.getSunManager().getCurrentSun();
        String sunText = String.valueOf(currentSun);

        float textX = boxX + 50f;
        float textY = boxY + (boxHeight / 2f) + 8f;

        sunFont.draw(batch, sunText, textX, textY);
    }

    private void drawShovelButton() {
        TextureRegion shovelTexture = textureBank.region("IMAGE_UI_HUD_INGAME_SHOVEL_BUTTON_DOWN");
        if (shovelTexture == null) return;

        float btnX = 20f;
        float btnY = 20f;
        float btnWidth = 70f;
        float btnHeight = 70f;

        batch.setColor(isShovelSelected ? new Color(1f, 1f, 0.4f, 1f) : Color.WHITE);
        batch.draw(shovelTexture, btnX, btnY, btnWidth, btnHeight);
        batch.setColor(Color.WHITE);

        Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(touchPos);

        boolean isInsideShovel = (touchPos.x >= btnX) && (touchPos.x <= btnX + btnWidth) &&
                (touchPos.y >= btnY) && (touchPos.y <= btnY + btnHeight);

        if (isInsideShovel && Gdx.input.justTouched()) {
            isShovelSelected = !isShovelSelected;
            if (isShovelSelected) {
                selectedPlantForPlacement = null;
                System.out.println("shovel selected!");
            } else {
                System.out.println("shovel deselected!");
            }
        }
    }

    // ============================================================
    // UTILITY
    // ============================================================
    private Vector2 getGridCellFromMouse(float worldX, float worldY) {
        if (worldX < GRID_START_X || worldY < GRID_START_Y) return null;
        int col = (int) ((worldX - GRID_START_X) / CELL_WIDTH);
        int row = (int) ((worldY - GRID_START_Y) / CELL_HEIGHT);
        if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            return new Vector2(col, row);
        }
        return null;
    }

    private void calculateGridDimensions() {
        TextureRegion bgLeft = textureBank.region("IMAGE_BACKGROUNDS_EGYPT_TEXTURE_LEFT");
        TextureRegion bgCenter = textureBank.region("IMAGE_BACKGROUNDS_EGYPT_TEXTURE");

        if (bgCenter != null) {
            float centerWidth = bgCenter.getRegionWidth();
            float centerHeight = bgCenter.getRegionHeight();
            this.cellWidth = CELL_WIDTH;
            this.cellHeight = CELL_HEIGHT;
            this.gridStartX = GRID_START_X;
            this.gridStartY = GRID_START_Y;
            this.cellWidth = centerWidth / COLS;
            this.cellHeight = centerHeight / ROWS;

            if (bgLeft != null) {
                this.gridStartX = bgLeft.getRegionWidth();
            } else {
                this.gridStartX = (VIRTUAL_WIDTH - centerWidth) / 2f;
            }
            this.gridStartY = (VIRTUAL_HEIGHT - centerHeight) / 2f;
        } else {
            this.cellWidth = 81f;
            this.cellHeight = 100f;
            this.gridStartX = 365f;
            this.gridStartY = 82f;
        }
    }

    private void handlePlantPlacementAndPreview() {
        if (selectedPlantForPlacement == null && !isShovelSelected) return;

        Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(touchPos);

        Vector2 gridPos = getGridCellFromMouse(touchPos.x, touchPos.y);
        if (gridPos == null) return;

        int col = (int) gridPos.x;
        int row = (int) gridPos.y;

        float targetX = GRID_START_X + (col * CELL_WIDTH);
        float targetY = GRID_START_Y + (row * CELL_HEIGHT);

        Tile tile = game.getGrid()[row][col];
        boolean isOccupied = false;
        boolean hasPlant = false;

        if (tile != null) {
            if (tile.getPlant() != null && tile.getPlant().isAlive()) {
                isOccupied = true;
                hasPlant = true;
            }
            if (tile instanceof Ap.Sut.model.tiles.GraveTile) {
                Ap.Sut.model.tiles.GraveTile grave = (Ap.Sut.model.tiles.GraveTile) tile;
                if (!grave.isDestroyed()) {
                    isOccupied = true;
                }
            }
        }

        TextureRegion highlight = textureBank.region("IMAGE_UI_PACKETS_SELECT");
        if (highlight != null) {
            if (isShovelSelected) {
                batch.setColor(hasPlant ? new Color(1f, 0.2f, 0.2f, 0.6f) : new Color(1f, 1f, 1f, 0.3f));
            } else {
                batch.setColor(isOccupied ? new Color(1f, 0.2f, 0.2f, 0.5f) : new Color(0.2f, 1f, 0.2f, 0.5f));
            }
            batch.draw(highlight, targetX, targetY, CELL_WIDTH, CELL_HEIGHT);
            batch.setColor(Color.WHITE);
        }

        if (Gdx.input.justTouched() && touchPos.y < VIRTUAL_HEIGHT - 120f) {
            if (isShovelSelected) {
                if (hasPlant) {
                    game.pluckPlant(col, row);
                    System.out.println("🪓 Shovel used at (" + col + ", " + row + ")");
                    isShovelSelected = false;
                } else {
                    System.out.println("❌ No plant to shovel here!");
                    isShovelSelected = false;
                }
                return;
            }

            if (selectedPlantForPlacement != null) {
                if (isOccupied) {
                    System.out.println("❌ Cannot plant on occupied tile/grave at (" + col + ", " + row + ")");
                    return;
                }

                boolean plantedSuccess = false;
                try {
                    plantedSuccess = game.plantPlant(selectedPlantForPlacement, col, row);
                } catch (Exception e) {
                    System.err.println("❌ Exception while planting: " + e.getMessage());
                    e.printStackTrace();
                    plantedSuccess = false;
                }

                if (plantedSuccess) {
                    System.out.println("🌱 Planted " + selectedPlantForPlacement + " at (" + col + ", " + row + ")");

                    // ===== اصلاح: فقط اگر currentStage از نوع ConveyorBeltStage باشد، از نوار حذف کن =====
                    if (currentStage instanceof ConveyorBeltStage) {
                        ConveyorBeltStage beltStage = (ConveyorBeltStage) currentStage;
                        beltStage.usePlantFromBelt(selectedPlantForPlacement);
                        System.out.println("🔄 Removed " + selectedPlantForPlacement + " from conveyor belt");
                    }

                    selectedPlantForPlacement = null;
                } else {
                    System.out.println("❌ Cannot plant at (" + col + ", " + row + ")");
                }
            }
        }
    }

    private void updateAndDrawSuns(float delta) {
        SunManager sunManager = game.getSunManager();
        if (sunManager == null) return;

        Vector3 touchPos = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
        List<SunDrop> drops = new ArrayList<>(sunManager.getFallingSuns());

        for (SunDrop drop : drops) {
            if (drop.isCollected() || drop.isExpired()) continue;

            float worldX, worldY;
            if (drop.isBeingPulled()) {
                worldX = drop.getRenderX();
                worldY = drop.getRenderY();
            } else {
                worldX = GRID_START_X + (drop.getX() * CELL_WIDTH);
                float targetWorldY = GRID_START_Y + (drop.getY() * CELL_HEIGHT);
                float startY = VIRTUAL_HEIGHT + 50f;
                worldY = startY - (drop.getCurrentYProgress() * (startY - targetWorldY));
            }

            float sunCenterX = worldX + 40f;
            float sunCenterY = worldY + 40f;
            float hoverRadius = 70f;
            float distSq = Vector2.dst2(touchPos.x, touchPos.y, sunCenterX, sunCenterY);

            if (distSq <= hoverRadius * hoverRadius && !drop.isBeingPulled()) {
                game.collectSunAt(drop.getX(), drop.getY());
                continue;
            }

            batch.end();
            batch.getTransformMatrix().idt();

            String pamPath = (drop.getType() == SunType.RADIOACTIVE) ? SUN_BOMB_PAM_PATH : SUN_PAM_PATH;
            float scale;
            if (drop.getType() == SunType.SPECIAL) {
                scale = 0.9f;
            } else if (drop.getType() == SunType.RADIOACTIVE) {
                scale = 0.7f;
            } else {
                scale = 0.6f;
            }
            batch.getTransformMatrix().translate(worldX, worldY, 0);
            batch.getTransformMatrix().scale(scale, scale, 1f);
            batch.getTransformMatrix().translate(-worldX, -worldY, 0);
            batch.begin();

            pamPlayer.draw(batch, pamPath, "animation", stateTime, worldX, worldY, true);

            batch.end();
            batch.getTransformMatrix().idt();
            batch.begin();
        }
    }
    private void createMissionMenu() {
        missionMenuTable = new Table();
        missionMenuTable.setFillParent(true);
        missionMenuTable.center();

        // ===== پس‌زمینه تیره =====
        TextureRegionDrawable bgDrawable = new TextureRegionDrawable(createSolidColorTexture(0f, 0f, 0f, 0.75f));
        missionMenuTable.setBackground(bgDrawable);

        // ===== کادر اصلی (بزرگ‌تر) =====
        Table missionBox = new Table();
        missionBox.setBackground(new TextureRegionDrawable(createSolidColorTexture(0.1f, 0.1f, 0.15f, 0.95f)));
        missionBox.pad(40, 50, 40, 50);
        missionBox.defaults().pad(10);

        // ===== عنوان =====
        Label titleLabel = new Label("📋 MISSION", skin);
        titleLabel.setFontScale(3.0f);
        titleLabel.setColor(Color.GOLD);
        missionBox.add(titleLabel).colspan(2).padBottom(20).row();

        // ===== خط جداکننده =====
        Label separator = new Label("─────────────────────────────────────", skin);
        separator.setFontScale(1.5f);
        separator.setColor(Color.GRAY);
        missionBox.add(separator).colspan(2).padBottom(20).row();

        // ===== آیکون و متن ماموریت (بزرگ‌تر) =====
        missionText = getMissionTextForStage();
        Label missionLabel = new Label(missionText, skin);
        missionLabel.setFontScale(2.2f);
        missionLabel.setColor(Color.WHITE);
        missionLabel.setAlignment(Align.center);
        missionLabel.setWrap(true);
        missionBox.add(missionLabel).colspan(2).width(700).padBottom(30).row();

        // ===== توضیح اضافی =====
        Label hintLabel = new Label("Prepare your defenses and press Continue when ready!", skin);
        hintLabel.setFontScale(1.4f);
        hintLabel.setColor(Color.LIGHT_GRAY);
        hintLabel.setAlignment(Align.center);
        missionBox.add(hintLabel).colspan(2).padBottom(30).row();

        // ===== دکمه Continue (بزرگ‌تر) =====
        continueButton = new TextButton("▶ CONTINUE", skin);
        continueButton.getLabel().setFontScale(2.2f);
        continueButton.setColor(Color.GREEN);
        continueButton.setSize(300, 80);
        continueButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                startGame();
            }
        });
        missionBox.add(continueButton).colspan(2).width(300).height(80).padTop(10);

        missionMenuTable.add(missionBox);

        // ===== اصلاح: از uiStage استفاده کن =====
        uiStage.addActor(missionMenuTable);
    }
    private String getMissionTextForStage() {
        if (currentStage == null) return "Defend your house from the zombies!";

        String stageType = currentStage.getStageType();
        String stageName = currentStage.getName();

        return switch (stageType) {
            case "Normal" -> "🧟 Zombies are approaching!\nDon't let them reach your house!";
            case "ConveyorBelt" -> "🔄 Plants come automatically on the conveyor belt.\nUse them wisely to defend your home!";
            case "DeadLine" -> "🚫 Zombies must NOT cross the red line!\nDefend the line at all costs!";
            case "Boss" -> "👑 The Zomboss has arrived!\nDefeat the boss to claim victory!";
            case "NightOps" -> "🌙 No sun will fall from the sky tonight.\nUse sun-producing plants to survive!";
            case "SaveOurSeeds" -> "🌱 Protect the endangered plants on the field!\nIf they die, you lose!";
            case "LoveYourPlants" -> "❤️ Don't lose too many plants!\nEach loss brings you closer to defeat.";
            case "PlantWhatYouGet" -> "💡 Limited sun supply!\nPlan your strategy carefully.";
            case "TimedWar" -> "⏱️ Time is running out!\nEliminate all zombies before time ends.";
            case "LockedPlants" -> "🔒 Only specific plants are available.\nAdapt your strategy accordingly!";
            default -> "Defend your house from the zombies!";
        };
    }
    private void startGame() {
        missionMenuVisible = false;
        missionMenuTable.setVisible(false);
        game.startGame();
        gameStarted = true;
        System.out.println("🎮 Game started!");
    }

    public void spawnGrave(int row, int col, int health) {
        graves.add(new Grave(row, col, health));
        Tile[][] grid = game.getGrid();
        if (grid != null && row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            grid[row][col] = new Ap.Sut.model.tiles.GraveTile(row, col);
        }
    }

    // ============================================================
    // RENDER
    // ============================================================
    @Override
    public void render(float delta) {
        uiStage.act(delta);
        if (missionMenuVisible) {
            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            camera.update();
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            drawBackground();
            batch.end();
            uiStage.draw();
            return;
        }

        // ===== بررسی Game Over =====
        if (game.isGameOver()) {
            if (!isGameOverMenuVisible) {
                showGameOverMenu(game.isWin());
            }
            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            camera.update();
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            drawBackground();
            if (game.isConveyorBelt() && conveyorRenderer != null) {
                conveyorRenderer.update(delta);
                conveyorRenderer.draw(batch, textureBank);
            }
            if (!game.isConveyorBelt()) {
                updateAndDrawSuns(delta);
            }
            batch.end();
            uiStage.draw();
            return;
        }

        // ===== مکث =====
        if (isPaused) {
            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            camera.update();
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            drawBackground();
            batch.end();
            uiStage.draw();
            return;
        }

        // ============================================================
        // ===== اصلاح سرعت: محاسبه ضریب غیرخطی با پایه ۱ =====
        // ============================================================
        User currentUser = game.getCurrentUser();
        int gameSpeed = (currentUser != null) ? currentUser.getGameSpeed() : 1;
        float speedMultiplier = 1f + (gameSpeed - 1) * 0.8f; // 1→1.0, 2→1.8, 3→2.6

        // ذخیره برای نمایش
        if (currentSpeedMultiplier != speedMultiplier) {
            currentSpeedMultiplier = speedMultiplier;
            if (speedLabel != null) {
                speedLabel.setText("Speed: x" + gameSpeed);
            }
        }

        // اعمال ضریب روی دلتا تایم
        float deltaTime = delta * speedMultiplier;
        // ============================================================

        stateTime += deltaTime;
        textureBank.update();
        textures.update();

        // ===== شروع بازی با تأخیر =====
        if (!gameStarted) {
            startDelay -= deltaTime;
            if (startDelay <= 0) {
                game.startGame();
                gameStarted = true;
            }
            if (game != null && !game.isGameOver()) {
                for (Plant plant : game.getPlants()) {
                    if (plant.isAlive()) {
                        plant.update(deltaTime);
                        plant.updateShootAnimation(deltaTime);
                    }
                }
                game.advanceTime(deltaTime * 5f);
            }
        } else {
            if (game != null && !game.isGameOver()) {
                for (Plant plant : game.getPlants()) {
                    if (plant.isAlive()) {
                        plant.update(deltaTime);
                        plant.updateShootAnimation(deltaTime);
                    }
                }
                game.advanceTime(deltaTime * 5f);
            }
        }

        // ===== تشخیص زامبی‌های گردبادی =====
        for (Zombie z : game.getActiveZombies()) {
            if (z.isSpawnedInTornado()) {
                showTornadoMessage((int) z.getPositionX(), z.getLane());
                z.setSpawnedInTornado(false);
                break;
            }
        }

        // ===== اعلام موج =====
        int currentWaveIdx = game.getCurrentWave();
        if (currentWaveIdx != lastWaveIndex) {
            lastWaveIndex = currentWaveIdx;
            String waveText = (currentWaveIdx == game.getTotalWaves() - 1) ?
                "⚡ THE FINAL WAVE HAS COME! ⚡" :
                "🌊 Wave " + (currentWaveIdx + 1) + " started!";
            showWaveAnnounce(waveText);
        }

        // ===== رندر =====
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        drawBackground();
        drawDeadLine();
        drawLawnMowers();
        drawGravesFromModel();
        drawPlacedPlants();
        drawZombies();
        drawBones();
        drawProjectiles();

        // موشک‌ها
        for (RocketEffect rocket : game.getActiveRockets()) {
            rocket.render(batch);
        }

        handlePlantPlacementAndPreview();

        // ===== نشانگر بیلچه =====
        if (isShovelSelected) {
            TextureRegion shovelIcon = textureBank.region("IMAGE_UI_HUD_INGAME_SHOVEL_ICON");
            if (shovelIcon != null) {
                Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                viewport.unproject(mousePos);
                float iconSize = 70f;
                batch.draw(shovelIcon,
                    mousePos.x - iconSize/2,
                    mousePos.y - iconSize/2,
                    iconSize,
                    iconSize);
            }
        }

        // ===== نشانگر گیاه در حال کاشت =====
        if (selectedPlantForPlacement != null) {
            Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(mousePos);
            String plantNameUpper = selectedPlantForPlacement.toUpperCase();
            String pamPath = plantPamPaths.get(plantNameUpper);
            if (pamPath != null) {
                Plant plantModel = PlantFactory.createPlant(selectedPlantForPlacement);
                String animName = (plantModel != null) ? plantModel.getIdleAnimName() : "idle";
                float scale = 0.13f;
                if ("WallNut".equalsIgnoreCase(selectedPlantForPlacement)) {
                    scale = 0.45f;
                } else if ("SnowPea".equalsIgnoreCase(selectedPlantForPlacement) ||
                    "Repeater".equalsIgnoreCase(selectedPlantForPlacement) ||
                    "FirePeashooter".equalsIgnoreCase(selectedPlantForPlacement)) {
                    scale = 0.6f;
                }
                batch.end();
                Matrix4 oldTransform = batch.getTransformMatrix().cpy();
                Matrix4 newTransform = oldTransform.cpy();
                newTransform.scale(scale, scale, 1.0f);
                batch.setTransformMatrix(newTransform);
                batch.begin();
                pamPlayer.draw(batch, pamPath, animName, stateTime,
                    (mousePos.x) / scale,
                    (mousePos.y) / scale,
                    true);
                batch.end();
                batch.setTransformMatrix(oldTransform);
                batch.begin();
            }
        }

        // ===== شمارنده خورشید و بانک بذر =====
        if (!game.isConveyorBelt()) {
            drawSunCounter();
        }
        drawSeedBank();

        // ===== نوار نقاله =====
        if (game.isConveyorBelt() && conveyorRenderer != null) {
            conveyorRenderer.updateCards(game.getAvailablePlants(), textureBank);
            conveyorRenderer.update(deltaTime);
            conveyorRenderer.setSelectedPlant(selectedPlantForPlacement);
            conveyorRenderer.draw(batch, textureBank);
            handleConveyorInput();
        }
        drawShovelButton();

        if (!game.isConveyorBelt()) {
            updateAndDrawSuns(deltaTime);
        }

        // ===== نوار پیشرفت =====
        if (game.isBossStage() && game.getBossZombie() != null) {
            drawBossHealthBar();
            drawBossDialogue();
        } else {
            drawWaveProgressBar();
        }

        drawWaveAnnouncement();

        drawTornadoMessage();

        // ===== پیام خطا =====
        if (errorTimer > 0 && font != null) {
            float alpha = Math.min(1f, errorTimer * 2f);
            font.setColor(1f, 0f, 0f, alpha);
            font.getData().setScale(1.5f);
            com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, errorMessage);
            float textWidth = layout.width;
            font.draw(batch, errorMessage, (VIRTUAL_WIDTH - textWidth) / 2f, VIRTUAL_HEIGHT - 80f);
            font.getData().setScale(1f);
            font.setColor(Color.WHITE);
            errorTimer -= delta;
        }
        if (currentUser != null && currentUser.isShowGrid()) {
            drawGridLines(batch);
        }
        batch.end();
        uiStage.draw();
    }

    // ============================================================
    // LIFECYCLE
    // ============================================================
    @Override
    public void resize(int width, int height) {
        if (viewport != null) {
            viewport.update(width, height, true);
        }
        if (uiStage != null) {
            uiStage.getViewport().update(width, height, true);
        }
    }

    @Override
    public void dispose() {
        if (font != null) font.dispose();
        if (sunFont != null) sunFont.dispose();
        if (batch != null) batch.dispose();
        if (skin != null) skin.dispose();
        if (uiStage != null) uiStage.dispose();
        if (firePeashooterIcon != null) firePeashooterIcon.dispose();
        if (zombossIcon != null) zombossIcon.dispose();
        if (rocketTexture != null) rocketTexture.dispose();
        if (whitePixel != null) whitePixel.dispose();
    }

    // ============================================================
    // GRAVE MODEL
    // ============================================================
    public static class Grave {
        public int row, col, health, maxHealth;

        public Grave(int row, int col, int health) {
            this.row = row;
            this.col = col;
            this.health = health;
            this.maxHealth = health;
        }

        public void takeDamage(int amount) {
            health -= amount;
            if (health < 0) health = 0;
        }


        public boolean isDestroyed() {
            return health <= 0;
        }

        public String getAnimationName() {
            float ratio = (float) health / maxHealth;
            if (ratio > 0.8f) return "undamaged";
            else if (ratio > 0.6f) return "damage1";
            else if (ratio > 0.4f) return "damage2";
            else if (ratio > 0.2f) return "damage3";
            else return "damage4";
        }
    }
}
