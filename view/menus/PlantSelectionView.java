package Ap.Sut.view.menus;

import Ap.Sut.model.chapters.Chapter;
import Ap.Sut.model.chapters.ChapterManager;
import Ap.Sut.model.game.Game;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.user.User;
import Ap.Sut.view.TopBar;
import Ap.Sut.view.game.GamePlayView;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PlantSelectionView implements Screen {

    private static final int MAX_SELECTED_PLANTS = 8;

    private final com.badlogic.gdx.Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final Chapter currentChapter;
    private final Stage currentStage;
    private final TextureBank textureBank;

    private com.badlogic.gdx.scenes.scene2d.Stage stageUI;
    private Skin skin;
    private Viewport viewport;
    private List<Plant> unlockedPlants;
    private final List<Plant> selectedPlants = new ArrayList<>();
    private final ChapterManager chapterManager;

    private Table selectedSlotsTable;
    private Table availableGridTable;
    private TextButton letsRockButton;
    private Label messageLabel;
    private TopBar topBar;

    public PlantSelectionView(com.badlogic.gdx.Game game, Map<String, User> users, User currentUser,
                              Chapter chapter, Stage stage, ChapterManager chapterManager, TextureBank textureBank) {
        this.game = game;
        this.users = users;
        this.currentUser = currentUser;
        this.currentChapter = chapter;
        this.currentStage = stage;
        this.chapterManager = chapterManager;
        this.textureBank = textureBank;
        loadUnlockedPlants();
    }

    private void loadUnlockedPlants() {
        unlockedPlants = new ArrayList<>();
        boolean hasPlants = false;

        if (currentUser != null && currentUser.getUnlockedPlants() != null) {
            for (String plantName : currentUser.getUnlockedPlants()) {
                Plant plant = PlantFactory.createPlant(plantName);
                if (plant != null) {
                    int userLevel = currentUser.getPlantLevel(plantName);
                    plant.setLevel(userLevel);

                    // بررسی بوست ذخیره‌شده از گلخانه
                    if (currentUser.hasBoost(plantName)) {
                        plant.setBoosted(true);
                    }

                    unlockedPlants.add(plant);
                    hasPlants = true;
                }
            }
        }

        if (!hasPlants) {
            String[] defaults = {"Sunflower", "Peashooter", "WallNut"};
            for (String name : defaults) {
                Plant plant = PlantFactory.createPlant(name);
                if (plant != null) {
                    plant.setLevel(1);
                    if (currentUser != null && currentUser.hasBoost(name)) {
                        plant.setBoosted(true);
                    }
                    unlockedPlants.add(plant);
                    if (currentUser != null) {
                        currentUser.addUnlockedPlant(name);
                        currentUser.getPlantLevels().putIfAbsent(name, 1);
                    }
                }
            }
            if (currentUser != null) DataSaver.saveUsers();
        }
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stageUI = new com.badlogic.gdx.scenes.scene2d.Stage(viewport);
        Gdx.input.setInputProcessor(stageUI);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // ===== TopBar جدید (جایگزین نوار قدیمی) =====
        topBar = TopBar.createAndAdd(currentUser, skin, stageUI, textureBank);

        // ============================================================
        // جدول اصلی
        // ============================================================
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.center();
        stageUI.addActor(mainTable);

        messageLabel = new Label("", skin);
        messageLabel.setColor(Color.RED);
        messageLabel.setFontScale(1.2f);
        messageLabel.setAlignment(Align.center);

        TextButton backButton = new TextButton("BACK", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new AdventureMenuView(game, users, currentUser, textureBank));
            }
        });

        letsRockButton = new TextButton("LET'S ROCK!", skin);
        letsRockButton.setColor(Color.LIME);
        letsRockButton.setDisabled(true);
        letsRockButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                startGame();
            }
        });

        Label titleLabel = new Label("CHOOSE YOUR SEEDS", skin);
        titleLabel.setFontScale(2.0f);
        titleLabel.setColor(Color.GREEN);
        titleLabel.setAlignment(Align.center);
        mainTable.add(titleLabel).colspan(2).padTop(10).padBottom(15).row();

        selectedSlotsTable = new Table();
        selectedSlotsTable.defaults().pad(5);
        updateSelectedSlots();
        mainTable.add(selectedSlotsTable).colspan(2).padBottom(20).row();

        availableGridTable = new Table();
        availableGridTable.defaults().pad(6);
        buildAvailablePlantsGrid();

        ScrollPane scrollPane = new ScrollPane(availableGridTable, skin);
        scrollPane.setFadeScrollBars(false);
        mainTable.add(scrollPane).width(800).height(320).colspan(2).padBottom(20).row();

        mainTable.add(messageLabel).colspan(2).padBottom(10).row();

        Table bottomBar = new Table();
        bottomBar.add(backButton).width(150).height(45).padRight(20);
        bottomBar.add(letsRockButton).width(220).height(50);
        mainTable.add(bottomBar).colspan(2).padBottom(10).row();
    }

    private void updateSelectedSlots() {
        selectedSlotsTable.clearChildren();

        for (int i = 0; i < MAX_SELECTED_PLANTS; i++) {
            if (i < selectedPlants.size()) {
                Plant plant = selectedPlants.get(i);
                PlantCardActor card = new PlantCardActor(plant, skin, textureBank, () -> {
                    showMessage("Boost from selection slot not allowed. Use the plant grid.");
                });
                card.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        deselectPlant(plant);
                    }
                });
                selectedSlotsTable.add(card).size(85, 110);
            } else {
                Table emptySlot = new Table();
                emptySlot.setBackground(skin.getDrawable("tree-minus"));
                Label emptyLabel = new Label("Empty", skin);
                emptyLabel.setFontScale(0.8f);
                emptyLabel.setColor(Color.GRAY);
                emptySlot.add(emptyLabel);
                selectedSlotsTable.add(emptySlot).size(85, 110);
            }
        }

        if (letsRockButton != null) {
            letsRockButton.setDisabled(selectedPlants.isEmpty());
        }
    }

    private void buildAvailablePlantsGrid() {
        availableGridTable.clearChildren();
        int colCount = 0;

        for (Plant plant : unlockedPlants) {
            int userLevel = currentUser.getPlantLevel(plant.getName());
            plant.setLevel(userLevel);

            PlantCardActor card = new PlantCardActor(
                plant,
                skin,
                textureBank,
                () -> handleBoostPlant(plant),
                () -> handleUpgradePlant(plant)
            );

            boolean isSelected = selectedPlants.contains(plant);
            card.setSelected(isSelected);
            card.setBoosted(plant.isBoosted());

            card.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (event.getTarget().isDescendantOf(card.getBoostButton()) ||
                        event.getTarget().isDescendantOf(card.getUpgradeButton())) {
                        return;
                    }
                    if (selectedPlants.contains(plant)) {
                        deselectPlant(plant);
                    } else if (selectedPlants.size() < MAX_SELECTED_PLANTS) {
                        selectPlant(plant);
                    } else {
                        showMessage("Maximum " + MAX_SELECTED_PLANTS + " plants selected!");
                    }
                }
            });

            availableGridTable.add(card).size(85, 110);
            colCount++;
            if (colCount % 5 == 0) {
                availableGridTable.row();
            }
        }
    }

    private void selectPlant(Plant plant) {
        selectedPlants.add(plant);
        updateSelectedSlots();
        buildAvailablePlantsGrid();
        clearMessage();
    }

    private void deselectPlant(Plant plant) {
        selectedPlants.remove(plant);
        updateSelectedSlots();
        buildAvailablePlantsGrid();
        clearMessage();
    }

    private void handleBoostPlant(Plant plant) {
        // اگر گیاه از قبل (توسط گلخانه یا الماس) بوست است
        if (plant.isBoosted() || (currentUser != null && currentUser.hasBoost(plant.getName()))) {
            showMessage(plant.getName() + " is already boosted!");
            return;
        }

        if (currentUser.getDiamonds() < 2) {
            showMessage("❌ Not enough diamonds! Need 2 diamonds. (You have " + currentUser.getDiamonds() + ")");
            return;
        }

        currentUser.spendDiamonds(2);
        currentUser.addBoost(plant.getName()); // ثبت بوست در کاربر
        plant.setBoosted(true);
        DataSaver.saveUsers();

        showMessage("✅ " + plant.getName() + " boosted! (Cost: 2 diamonds)");

        updateSelectedSlots();
        buildAvailablePlantsGrid();
        topBar.updateLabels();
    }

    private void handleUpgradePlant(Plant plant) {
        String plantName = plant.getName();

        if (!currentUser.isPlantUnlocked(plantName)) {
            showMessage("❌ " + plantName + " is not unlocked!");
            return;
        }

        int currentLevel = currentUser.getPlantLevel(plantName);
        int requiredCoins = 100 * currentLevel;
        int requiredSeeds = 5 + (currentLevel - 1) * 2;

        if (currentUser.getCoins() < requiredCoins) {
            showMessage("❌ Not enough coins! Need " + requiredCoins + " coins. (You have " + currentUser.getCoins() + ")");
            return;
        }

        int userSeeds = currentUser.getSeedPackets(plantName);
        if (userSeeds < requiredSeeds) {
            showMessage("❌ Not enough seed packets! Need " + requiredSeeds + " packets. (You have " + userSeeds + ")");
            return;
        }

        currentUser.spendCoins(requiredCoins);
        currentUser.useSeedPackets(plantName, requiredSeeds);
        currentUser.levelUpPlant(plantName);
        plant.setLevel(currentUser.getPlantLevel(plantName));
        DataSaver.saveUsers();

        showMessage("✅ " + plantName + " upgraded to Level " + plant.getLevel() + "!");

        updateSelectedSlots();
        buildAvailablePlantsGrid();
        topBar.updateLabels(); // ← به‌روزرسانی TopBar
    }

    private void startGame() {
        if (selectedPlants.isEmpty()) {
            showMessage("❌ Please select at least one plant!");
            return;
        }

        List<String> plantNames = new ArrayList<>();
        List<String> boostedNames = new ArrayList<>();

        for (Plant p : selectedPlants) {
            plantNames.add(p.getName());
            if (p.isBoosted()) {
                boostedNames.add(p.getName());
            }
        }

        Game gameModel = new Game(currentUser.getDifficultyLevel());
        gameModel.setUser(currentUser);
        gameModel.setChapter(currentChapter.getName());
        gameModel.setAvailablePlants(plantNames);
        gameModel.setBoostedPlants(boostedNames);

        currentStage.setupGame(gameModel);
        for (Plant p : gameModel.getPlants()) {
            p.setGameRef(gameModel);
        }

        PamPlayer pamPlayer = new PamPlayer(this.textureBank, com.badlogic.gdx.Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets"));

        gameModel.startGame();
        game.setScreen(new GamePlayView(this.game, gameModel, currentStage, chapterManager, this.textureBank, pamPlayer));
    }

    private void showMessage(String text) {
        messageLabel.setText(text);
        messageLabel.setColor(Color.RED);
    }

    private void clearMessage() {
        messageLabel.setText("");
    }

    // ========== متدهای LibGDX ==========
    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.12f, 0.15f, 0.12f, 1f);
        stageUI.act(delta);
        stageUI.draw();
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) {
            viewport.update(width, height, true);
        }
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
        if (stageUI != null) stageUI.dispose();
        if (skin != null) skin.dispose();
    }
}
