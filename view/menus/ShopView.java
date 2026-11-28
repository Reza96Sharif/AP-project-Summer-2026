package Ap.Sut.view.menus;

import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.util.Constants;
import Ap.Sut.view.TopBar;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.textures.TextureBank;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ShopView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private Table mainTable;
    private Label messageLabel;
    private TopBar topBar;

    // ===== پیشنهاد روزانه =====
    private String dailyPlant = "";
    private boolean dailyPurchased = false;
    private String dailyPurchaseDate = "";

    // ===== زمان باقیمانده =====
    private Label timeRemainingLabel;
    private float timerAccumulator = 0f;

    // ===== مدت اعتبار پیشنهاد روزانه (ساعت) =====
    private static final int OFFER_DURATION_HOURS = 24; // قابل تغییر (مثلاً 12 یا 48)

    public ShopView(Game game, Map<String, User> users, User currentUser, TextureBank textureBank) {
        this.game = game;
        this.users = users;
        this.currentUser = currentUser;
        this.textureBank = textureBank;

        // ===== ۱. وضعیت خرید رو بررسی کن =====
        checkDailyPurchaseStatus();

        // ===== ۲. گیاه رو از User بگیر، یا اگر خالی بود جدید بساز =====
        String savedPlant = currentUser.getDailyPlantName();
        if (savedPlant != null && !savedPlant.isEmpty()) {
            dailyPlant = savedPlant;
        } else {
            String[] plants = PlantFactory.getAllPlantNames();
            dailyPlant = plants.length > 0 ? plants[(int)(Math.random() * plants.length)] : "Sunflower";
            currentUser.setDailyPlantName(dailyPlant);
            // زمان شروع را ذخیره کن (برای محاسبه مدت اعتبار)
            if (currentUser.getDailyOfferStartTime() == null || currentUser.getDailyOfferStartTime().isEmpty()) {
                currentUser.setDailyOfferStartTime(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }
            DataSaver.saveUsers();
        }
    }

    // ===== فقط وضعیت خرید رو چک کن (بدون تغییر گیاه) =====
    private void checkDailyPurchaseStatus() {
        String today = LocalDate.now().toString();
        String savedDate = currentUser.getDailyOfferDate();

        if (savedDate != null && savedDate.equals(today)) {
            dailyPurchased = true;
            dailyPurchaseDate = savedDate;
        } else {
            dailyPurchased = false;
            dailyPurchaseDate = "";
        }
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // ===== TopBar جدید =====
        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);

        createUI();
    }


    private void createUI() {
        mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.top();
        mainTable.padTop(70);

        Label title = new Label("🏪 SHOP", skin);
        title.setFontScale(2.8f);
        title.setColor(Color.GOLD);
        mainTable.add(title).colspan(5).padBottom(20).row();

        messageLabel = new Label("", skin);
        messageLabel.setFontScale(1.2f);
        messageLabel.setColor(Color.GREEN);
        messageLabel.setAlignment(Align.center);
        mainTable.add(messageLabel).colspan(5).padBottom(15).row();

        Table itemsTable = new Table();
        itemsTable.defaults().pad(8);

        // ===== پیشنهاد روزانه =====
        addDailyOffer(itemsTable);

        // ===== جداکننده =====
        Label separator = new Label("────────── PERMANENT ITEMS ──────────", skin);
        separator.setFontScale(1.2f);
        separator.setColor(Color.GRAY);
        itemsTable.add(separator).colspan(5).padTop(20).padBottom(15).row();

        // ===== کالاهای دائمی =====
        // ۱. گلدان (تصویر اختصاصی گلدان)
        addItem(itemsTable, "Pot", "Gold (Pot)", "2000 coins", this::buyPot);
        // ۲. غذای گیاه (تصویر اختصاصی Plant Food)
        addItem(itemsTable, "PlantFood", "Plant Food", "3 diamonds", this::buyPlantFood);
        // ۳. بقیه کالاها با تصویر گیاهان
        addItem(itemsTable, "WallNut", "Random Seed", "1000 coins", this::buyRandomSeed);
        addItem(itemsTable, "Repeater", "Selected Seed", "5 diamonds", this::showPlantSelectionDialog);
        addItem(itemsTable, "Sunflower", "Currency Exchange", "5 diamonds → 500 coins", this::exchangeCurrency);

        ScrollPane scrollPane = new ScrollPane(itemsTable, skin);
        scrollPane.setFadeScrollBars(false);
        mainTable.add(scrollPane).width(950).height(420).colspan(5).row();

        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(1.8f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });
        mainTable.add(backButton).colspan(5).width(250).height(60).padTop(15);

        stage.addActor(mainTable);
    }

    // ==================== افزودن کالای روزانه با زمان باقیمانده ====================

    private void addDailyOffer(Table table) {
        Label dailyTitle = new Label("⭐ DAILY OFFER ⭐", skin);
        dailyTitle.setFontScale(1.6f);
        dailyTitle.setColor(Color.ORANGE);
        table.add(dailyTitle).colspan(5).padBottom(10).row();

        // ===== تصویر =====
        Image iconImage = getPlantImage(dailyPlant);

        // ===== عنوان =====
        Label plantLabel = new Label(dailyPlant + " (x10 Seed Packets)", skin);
        plantLabel.setFontScale(1.4f);
        plantLabel.setColor(Color.GOLD);

        // ===== قیمت =====
        Label priceLabel = new Label("1600 coins", skin);
        priceLabel.setFontScale(1.2f);
        priceLabel.setColor(Color.YELLOW);

        // ===== دکمه خرید =====
        TextButton buyButton = new TextButton(dailyPurchased ? "SOLD OUT" : "BUY", skin);
        buyButton.getLabel().setFontScale(1.2f);
        buyButton.setDisabled(dailyPurchased);
        buyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buyDailyOffer();
            }
        });

        // ===== ⏰ زمان باقیمانده =====
        timeRemainingLabel = new Label("", skin);
        timeRemainingLabel.setFontScale(1.0f);
        timeRemainingLabel.setColor(Color.LIGHT_GRAY);
        updateTimeRemaining();

        table.add(iconImage).size(60, 60).padRight(10);
        table.add(plantLabel).padRight(20);
        table.add(priceLabel).padRight(20);
        table.add(timeRemainingLabel).padRight(10);
        table.add(buyButton).width(120).height(40).row();
    }

    // ==================== محاسبه و نمایش زمان باقیمانده ====================

    private void updateTimeRemaining() {
        if (timeRemainingLabel == null) return;

        LocalDateTime now = LocalDateTime.now();
        String startTimeStr = currentUser.getDailyOfferStartTime();

        LocalDateTime startTime;
        if (startTimeStr == null || startTimeStr.isEmpty()) {
            startTime = now;
            currentUser.setDailyOfferStartTime(startTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            DataSaver.saveUsers();
        } else {
            startTime = LocalDateTime.parse(startTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        // ===== محاسبه زمان پایان (شروع + مدت اعتبار) =====
        LocalDateTime endTime = startTime.plusHours(OFFER_DURATION_HOURS);
        long secondsRemaining = java.time.Duration.between(now, endTime).getSeconds();

        if (secondsRemaining <= 0) {
            // ===== زمان تمام شده =====
            String today = LocalDate.now().toString();
            String savedDate = currentUser.getDailyOfferDate();

            if (!today.equals(savedDate)) {
                // ===== شروع دوره جدید =====
                dailyPurchased = false;
                currentUser.setDailyOfferDate("");

                // ===== گیاه جدید =====
                String[] plants = PlantFactory.getAllPlantNames();
                dailyPlant = plants.length > 0 ? plants[(int)(Math.random() * plants.length)] : "Sunflower";
                currentUser.setDailyPlantName(dailyPlant);

                // ===== زمان شروع جدید =====
                currentUser.setDailyOfferStartTime(now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                DataSaver.saveUsers();

                Gdx.app.postRunnable(() -> {
                    stage.clear();
                    createUI();
                    topBar.updateLabels();
                });
            }

            timeRemainingLabel.setText("⏳ Expired");
            timeRemainingLabel.setColor(Color.RED);
            return;
        }

        long hours = secondsRemaining / 3600;
        long minutes = (secondsRemaining % 3600) / 60;
        long seconds = secondsRemaining % 60;

        String timeText = String.format("⏱ %02d:%02d:%02d", hours, minutes, seconds);
        timeRemainingLabel.setText(timeText);

        if (dailyPurchased) {
            timeRemainingLabel.setColor(Color.ORANGE);
        } else {
            timeRemainingLabel.setColor(Color.LIGHT_GRAY);
        }
    }

    // ==================== افزودن کالاهای معمولی ====================

    private void addItem(Table table, String plantName, String name, String price, Runnable action) {
        Image iconImage = getPlantImage(plantName);

        Label nameLabel = new Label(name, skin);
        nameLabel.setFontScale(1.3f);

        Label priceLabel = new Label(price, skin);
        priceLabel.setFontScale(1.2f);
        priceLabel.setColor(Color.GOLD);

        TextButton buyButton = new TextButton("BUY", skin);
        buyButton.getLabel().setFontScale(1.2f);
        buyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });

        table.add(iconImage).size(60, 60).padRight(10);
        table.add(nameLabel).padRight(20);
        table.add(priceLabel).padRight(20);
        table.add(buyButton).width(120).height(40).row();
    }

    // ==================== تصویر گیاه ====================

    private Image getPlantImage(String plantName) {
        // ===== ۱. اگر کالا گلدان است، تصویر گلدان را از TextureBank بگیر =====
        if ("Pot".equals(plantName)) {
            TextureRegion potRegion = textureBank.region("IMAGE_ZEN_GARDEN_GROWING_PLANT_SLOT_GROWING_PLANT_SLOT_184X161");
            if (potRegion != null) {
                return new Image(potRegion);
            }
        }

        // ===== ۲. اگر کالا غذای گیاه است، تصویر Plant Food را از TextureBank بگیر =====
        if ("PlantFood".equals(plantName)) {
            TextureRegion pfRegion = textureBank.region("IMAGE_UI_ALMANAC_PLANT_FOOD_STAT_ICON");
            if (pfRegion != null) {
                return new Image(pfRegion);
            }
        }

        // ===== ۳. تلاش از Constants =====
        String iconPath = getIconPath(plantName);
        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                Texture texture = new Texture(Gdx.files.absolute(iconPath));
                return new Image(texture);
            } catch (Exception e) {
                System.out.println("⚠️ Failed to load icon from Constants for: " + plantName);
            }
        }

        // ===== ۴. تلاش از TextureBank =====
        String key = "IMAGE_UI_PACKETS_" + plantName.toUpperCase();
        TextureRegion region = textureBank.region(key);
        if (region != null) {
            return new Image(region);
        }

        // ===== ۵. فال‌بک =====
        return createFallbackImage(plantName);
    }

    private String getIconPath(String plantName) {
        return switch (plantName) {
            case "Peashooter" -> Constants.PEASHOOTER_SEED_ICON;
            case "Repeater" -> Constants.REPEATER_SEED_ICON;
            case "SnowPea" -> Constants.SNOWPEA_SEED_ICON;
            case "Threepeater" -> Constants.THREEPEATER_SEED_ICON;
            case "SplitPea" -> Constants.SPLITPEA_SEED_ICON;
            case "Citron" -> Constants.CITRON_SEED_ICON;
            case "BowlingBulb" -> Constants.BOWLINGBULB_SEED_ICON;
            case "Cactus" -> Constants.CACTUS_SEED_ICON;
            case "FirePeashooter" -> Constants.FIREPEASHOOTER_SEED_ICON;
            case "Megagatling" -> Constants.MEGAGATLING_SEED_ICON;
            case "Rotorutabaga" -> Constants.ROTORUTABAGA_SEED_ICON;
            default -> null;
        };
    }

    private Image createFallbackImage(String plantName) {
        Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        pixmap.setColor(Color.WHITE);
        pixmap.drawRectangle(0, 0, 64, 64);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new Image(texture);
    }

    // ==================== عملیات خرید ====================

    private void buyPot() {
        int cost = 2000;
        if (currentUser.getCoins() < cost) {
            showError("Not enough coins! Need " + cost + " coins.");
            return;
        }

        // استفاده از java.util.List به جای List خالی
        java.util.List<Ap.Sut.model.greenhouse.GreenhousePot> pots = currentUser.getGreenhousePots();
        Ap.Sut.model.greenhouse.GreenhousePot targetPot = null;

        if (pots != null) {
            for (Ap.Sut.model.greenhouse.GreenhousePot p : pots) {
                if (!p.isUnlocked()) {
                    targetPot = p;
                    break;
                }
            }
        }

        if (targetPot == null) {
            showError("All greenhouse pots are already unlocked! (Max reached)");
            return;
        }

        final Ap.Sut.model.greenhouse.GreenhousePot potToUnlock = targetPot;
        showConfirmDialog("Buy Pot for " + cost + " coins?", () -> {
            currentUser.spendCoins(cost);
            potToUnlock.setUnlocked(true);
            DataSaver.saveUsers();
            showSuccess("✅ Pot purchased! New Greenhouse slot unlocked!");
            topBar.updateLabels();
        });
    }

    private void buyPlantFood() {
        int cost = 3;
        if (currentUser.getDiamonds() < cost) {
            showError("Not enough diamonds! Need " + cost + " diamonds.");
            return;
        }
        if (currentUser.getPlantFoods() >= 3) {
            showError("Maximum plant foods reached! (3/3)");
            return;
        }
        showConfirmDialog("Buy Plant Food for " + cost + " diamonds?", () -> {
            currentUser.spendDiamonds(cost);
            currentUser.addPlantFood();
            DataSaver.saveUsers();
            showSuccess("✅ Plant Food purchased! (" + currentUser.getPlantFoods() + "/3)");
            topBar.updateLabels();
        });
    }

    private void buyRandomSeed() {
        int cost = 1000;
        if (currentUser.getCoins() < cost) {
            showError("Not enough coins! Need " + cost + " coins.");
            return;
        }
        showConfirmDialog("Buy Random Seed Packet (x5) for " + cost + " coins?", () -> {
            currentUser.spendCoins(cost);
            String[] unlocked = currentUser.getUnlockedPlants().toArray(new String[0]);
            if (unlocked.length == 0) {
                showError("You have no unlocked plants!");
                return;
            }
            String randomPlant = unlocked[(int)(Math.random() * unlocked.length)];
            currentUser.addSeedPackets(randomPlant, 5);
            DataSaver.saveUsers();
            showSuccess("✅ Got 5 seed packets for " + randomPlant + "!");
            topBar.updateLabels();
        });
    }

    private void showPlantSelectionDialog() {
        String[] unlocked = currentUser.getUnlockedPlants().toArray(new String[0]);
        if (unlocked.length == 0) {
            showError("You have no unlocked plants!");
            return;
        }

        Dialog dialog = new Dialog("Select Plant", skin, "dialog");
        dialog.setModal(true);

        Table content = dialog.getContentTable();
        content.pad(15);

        Label label = new Label("Choose a plant for seed packets:", skin);
        label.setFontScale(1.3f);
        content.add(label).padBottom(10).row();

        SelectBox<String> plantSelect = new SelectBox<>(skin);
        plantSelect.setItems(unlocked);
        plantSelect.setAlignment(Align.center);
        content.add(plantSelect).width(300).padBottom(10).row();

        Table buttonTable = new Table();
        TextButton confirmBtn = new TextButton("Buy (5 diamonds)", skin);
        TextButton cancelBtn = new TextButton("Cancel", skin);

        confirmBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String selected = plantSelect.getSelected();
                buySelectedSeed(selected, dialog);
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });

        buttonTable.add(confirmBtn).width(150).height(45).padRight(10);
        buttonTable.add(cancelBtn).width(100).height(45);
        content.add(buttonTable).row();

        dialog.show(stage);
    }

    private void buySelectedSeed(String plantName, Dialog dialog) {
        int cost = 5;
        if (currentUser.getDiamonds() < cost) {
            showError("Not enough diamonds! Need " + cost + " diamonds.");
            return;
        }
        dialog.hide();
        showConfirmDialog("Buy x10 seed packets for " + plantName + " (" + cost + " diamonds)?", () -> {
            currentUser.spendDiamonds(cost);
            currentUser.addSeedPackets(plantName, 10);
            DataSaver.saveUsers();
            showSuccess("✅ Got 10 seed packets for " + plantName + "!");
            topBar.updateLabels();
        });
    }

    private void exchangeCurrency() {
        int cost = 5;
        if (currentUser.getDiamonds() < cost) {
            showError("Not enough diamonds! Need " + cost + " diamonds.");
            return;
        }
        showConfirmDialog("Exchange 5 diamonds → 500 coins?", () -> {
            currentUser.spendDiamonds(cost);
            currentUser.addCoins(500);
            DataSaver.saveUsers();
            showSuccess("✅ Exchanged 5 diamonds for 500 coins!");
            topBar.updateLabels();
        });
    }

    // ==================== خرید روزانه ====================

    private void buyDailyOffer() {
        if (dailyPurchased) {
            showError("Daily offer already purchased!");
            return;
        }
        int cost = 1600;
        if (currentUser.getCoins() < cost) {
            showError("Not enough coins! Need " + cost + " coins.");
            return;
        }
        showConfirmDialog("Buy " + dailyPlant + " (x10 packets) for " + cost + " coins?", () -> {
            currentUser.spendCoins(cost);
            currentUser.addSeedPackets(dailyPlant, 10);

            // ===== ذخیره تاریخ خرید =====
            String today = LocalDate.now().toString();
            currentUser.setDailyOfferDate(today);
            dailyPurchased = true;
            dailyPurchaseDate = today;

            // ===== ذخیره گیاه (برای اطمینان) =====
            currentUser.setDailyPlantName(dailyPlant);

            DataSaver.saveUsers();
            showSuccess("✅ Daily offer purchased! Got 10 " + dailyPlant + " packets!");

            topBar.updateLabels();
            stage.clear();
            createUI();
            updateTimeRemaining();
        });
    }

    // ==================== دیالوگ تأیید ====================

    private void showConfirmDialog(String message, Runnable onConfirm) {
        Dialog dialog = new Dialog("Confirm", skin, "dialog");
        dialog.setModal(true);

        Table content = dialog.getContentTable();
        content.pad(15);

        Label label = new Label(message, skin);
        label.setFontScale(1.3f);
        label.setAlignment(Align.center);
        content.add(label).padBottom(15).row();

        Table buttonTable = new Table();
        TextButton confirmBtn = new TextButton("Yes", skin);
        TextButton cancelBtn = new TextButton("No", skin);

        confirmBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
                onConfirm.run();
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });

        buttonTable.add(confirmBtn).width(100).height(45).padRight(10);
        buttonTable.add(cancelBtn).width(100).height(45);
        content.add(buttonTable).row();

        dialog.show(stage);
    }

    // ==================== پیام‌ها ====================

    private void showError(String msg) {
        messageLabel.setColor(Color.RED);
        messageLabel.setText("❌ " + msg);
    }

    private void showSuccess(String msg) {
        messageLabel.setColor(Color.GREEN);
        messageLabel.setText(msg);
    }

    // ==================== متدهای LibGDX ====================

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);

        // ===== به‌روزرسانی تایمر هر ثانیه =====
        timerAccumulator += delta;
        if (timerAccumulator >= 1.0f) {
            timerAccumulator = 0f;
            updateTimeRemaining();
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
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
    }
}
