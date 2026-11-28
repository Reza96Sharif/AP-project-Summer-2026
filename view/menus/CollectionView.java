package Ap.Sut.view.menus;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantCategory;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.plants.PlantTag;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;
import Ap.Sut.view.TopBar;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.*;
import java.util.List;

public class CollectionView implements Screen {
    private static final Map<String, String[]> COLLECTION_ANIM_MAP = new HashMap<>();

    static {
        // [0] = مسیر PAM, [1] = نام انیمیشن (همه idle)

        // ===== تولیدکننده‌های خورشید =====
        COLLECTION_ANIM_MAP.put("Sunflower", new String[]{"768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("TwinSunflower", new String[]{"768/INITIAL/PLANT/SUNFLOWER_TWIN/SUNFLOWER_TWIN.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("SunShroom", new String[]{"768/FULL/PLANT/SUNSHROOM/SUNSHROOM.PAM", "idle_stage1"});
        COLLECTION_ANIM_MAP.put("PrimalSunflower", new String[]{"768/FULL/PLANT/PRIMAL_SUNFLOWER/PRIMAL_SUNFLOWER.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("GoldBloom", new String[]{"768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM", "idle"});

        // ===== شلیک‌کننده‌ها (Shooters) =====
        COLLECTION_ANIM_MAP.put("Peashooter", new String[]{"768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Repeater", new String[]{"768/INITIAL/PLANT/REPEATER/REPEATER.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("SnowPea", new String[]{"768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("FirePea", new String[]{"768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM", "idle"}); // توجه: اسم فایل با گیاه فرق دارد
        COLLECTION_ANIM_MAP.put("Threepeater", new String[]{"768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Rotobaga", new String[]{"768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("SplitPea", new String[]{"768/FULL/PLANT/SPLITPEA/SPLITPEA.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Citron", new String[]{"768/FULL/PLANT/CITRON/CITRON.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("BowlingBulb", new String[]{"768/FULL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("SeaShroom", new String[]{"768/FULL/PLANT/SEASHROOM/SEASHROOM.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("PuffShroom", new String[]{"768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM", "idle_stage1"});

        // ===== پرتاب‌کننده‌های هوایی (Lobbers) =====
        COLLECTION_ANIM_MAP.put("CabbagePult", new String[]{"768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("KernelPult", new String[]{"768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("MelonPult", new String[]{"768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("WinterMelon", new String[]{"768/FULL/PLANT/WINTERMELON/WINTERMELON.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("PepperPult", new String[]{"768/FULL/PLANT/PEPPERPULT/PEPPERPULT.PAM", "idle"});

        // ===== انفجاری‌ها (Explosives) =====
        COLLECTION_ANIM_MAP.put("PotatoMine", new String[]{"768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("PrimalPotatoMine", new String[]{"768/FULL/PLANT/PRIMAL_POTATOMINE/PRIMAL_POTATOMINE.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("CherryBomb", new String[]{"768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Squash", new String[]{"768/INITIAL/PLANT/SQUASH/SQUASH.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Jalapeno", new String[]{"768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("DoomShroom", new String[]{"768/FULL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM", "stage1_idle"});
        COLLECTION_ANIM_MAP.put("IcebergLettuce", new String[]{"768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("IceShroom", new String[]{"768/FULL/PLANT/ICESHROOM/ICESHROOM.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("GraveBuster", new String[]{"768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM", "water"});
        COLLECTION_ANIM_MAP.put("HotPotato", new String[]{"768/FULL/PLANT/HOTPOTATO/HOTPOTATO.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("TangleKelp", new String[]{"768/FULL/PLANT/TANGLEKELP/TANGLEKELP.PAM", "idle"});

        // ===== مبارزان (Melee) =====
        COLLECTION_ANIM_MAP.put("Chomper", new String[]{"768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("BonkChoy", new String[]{"768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("PhatBeet", new String[]{"768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM", "idle"});

        // ===== مدافعان (Walls) =====
        COLLECTION_ANIM_MAP.put("WallNut", new String[]{"768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("TallNut", new String[]{"768/FULL/PLANT/TALLNUT/TALLNUT.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Endurian", new String[]{"768/FULL/PLANT/ENDURIAN/ENDURIAN.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Garlic", new String[]{"768/FULL/PLANT/GARLIC/GARLIC.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Pumpkin", new String[]{"768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("SunBean", new String[]{"768/FULL/PLANT/SUNBEAN/SUNBEAN.PAM", "idle"});

        // ===== تغییردهنده‌ها (Modifiers) =====
        COLLECTION_ANIM_MAP.put("Torchwood", new String[]{"768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("MagnetShroom", new String[]{"768/FULL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("LilyPad", new String[]{"768/FULL/PLANT/LILYPAD/LILYPAD.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("Imitater", new String[]{"768/INITIAL/PLANT/IMITATER/IMITATER.PAM", "idle"});

        // ===== نعناع‌ها (Mints) =====
        COLLECTION_ANIM_MAP.put("AppeaseMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/APPEASEMINT/APPEASEMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("ArmaMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ARMAMINT/ARMAMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("BombardMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/BOMBARDMINT/BOMBARDMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("EnchantMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ENCHANTMINT/ENCHANTMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("EnforceMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ENFORCEMINT/ENFORCEMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("EnlightenMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("PierceMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/SPEARMINT/SPEARMINT.PAM", "loop"});
        COLLECTION_ANIM_MAP.put("ReinforceMint", new String[]{"768/INITIAL/EMPOWERMINTS/PLANT/REINFORCEMINT/REINFORCEMINT.PAM", "loop"});

        // ===== نفوذکننده‌ها (Strike-through) =====
        COLLECTION_ANIM_MAP.put("Cactus", new String[]{"768/INITIAL/PLANT/CACTUS/CACTUS.PAM", "idle"});
        COLLECTION_ANIM_MAP.put("FumeShroom", new String[]{"768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM", "idle"});
    }

    // متد کمکی برای گرفتن اطلاعات انیمیشن از مپ
    private String[] getCollectionAnimData(String plantName) {
        // اگر گیاه در مپ نبود، از Peashooter به عنوان فال‌بک استفاده می‌کنیم
        return COLLECTION_ANIM_MAP.getOrDefault(plantName, new String[]{"768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM", "idle"});
    }
    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private Table mainTable;
    private Table contentTable;
    private TopBar topBar;
    private Label messageLabel;

    private String currentTab = "Plants";
    private PlantCategory selectedFilterCategory = null;
    private String filterType = "All";

    private ImageButton plantsTabBtn;
    private ImageButton zombiesTabBtn;
    private ScrollPane scrollPane;
    private float savedScrollY = 0f;

    private final PamPlayer pamPlayer;

    public CollectionView(Game game, Map<String, User> users, User currentUser,
                          TextureBank textureBank, PamPlayer pamPlayer) {
        this.game = game;
        this.users = users;
        this.currentUser = currentUser;
        this.textureBank = textureBank;
        this.pamPlayer = pamPlayer;
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);
        topBar.getTable().toFront();

        mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.top();
        mainTable.padTop(65);

        Label title = new Label("📚 COLLECTION", skin);
        title.setFontScale(2.2f);
        title.setColor(Color.GOLD);
        mainTable.add(title).colspan(2).padBottom(6).row();

        messageLabel = new Label("", skin);
        messageLabel.setFontScale(1.1f);
        messageLabel.setColor(Color.GREEN);
        messageLabel.setAlignment(Align.center);
        mainTable.add(messageLabel).colspan(2).padBottom(5).row();

        // ===== زبانه‌ها =====
        Table tabButtons = new Table();
        tabButtons.defaults().pad(4);

        TextureRegion plantsIcon = textureBank.region("IMAGE_UI_PACKETS_SUNFLOWER");
        if (plantsIcon != null) {
            plantsTabBtn = new ImageButton(new TextureRegionDrawable(plantsIcon));
        } else {
            plantsTabBtn = new ImageButton(skin, "default");
        }
        plantsTabBtn.setSize(60, 60);
        plantsTabBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentTab = "Plants";
                rebuildContent();
            }
        });

        TextureRegion zombiesIcon = textureBank.region("IMAGE_ZOMBIE_LNY_FLAG_ZOMBIE_LNY_FLAG_ZOMBIE_82X69");
        if (zombiesIcon != null) {
            zombiesTabBtn = new ImageButton(new TextureRegionDrawable(zombiesIcon));
        } else {
            zombiesTabBtn = new ImageButton(skin, "default");
        }
        zombiesTabBtn.setSize(60, 60);
        zombiesTabBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentTab = "Zombies";
                rebuildContent();
            }
        });

        Label plantsLabel = new Label("Plants", skin);
        plantsLabel.setFontScale(1.0f);
        plantsLabel.setColor(Color.GREEN);

        Label zombiesLabel = new Label("Zombies", skin);
        zombiesLabel.setFontScale(1.0f);
        zombiesLabel.setColor(Color.RED);

        Table plantsGroup = new Table();
        plantsGroup.add(plantsTabBtn).size(60, 60).row();
        plantsGroup.add(plantsLabel).padTop(2);

        Table zombiesGroup = new Table();
        zombiesGroup.add(zombiesTabBtn).size(60, 60).row();
        zombiesGroup.add(zombiesLabel).padTop(2);

        tabButtons.add(plantsGroup).padRight(25);
        tabButtons.add(zombiesGroup);
        mainTable.add(tabButtons).colspan(2).padBottom(6).row();

        // ===== محتوای اصلی =====
        contentTable = new Table();
        contentTable.top();
        mainTable.add(contentTable).colspan(2).height(340).fillX().padBottom(5).row();

        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(1.4f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });
        mainTable.add(backButton).colspan(2).width(160).height(40).padTop(4);

        stage.addActor(mainTable);
        topBar.getTable().toFront();

        rebuildContent();
    }

    // ============================================================
    // 🔥 اصلاح ۱: بازنشانی scrollPane در rebuildContent
    // ============================================================
    private void rebuildContent() {
        if (scrollPane != null) {
            savedScrollY = scrollPane.getScrollY();
            scrollPane = null; // ← این خط رو اضافه کردم
        }
        contentTable.clearChildren();
        updateTabHighlight();
        if (currentTab.equals("Plants")) {
            buildPlantsTab();
        } else {
            buildZombiesTab();
        }
        if (scrollPane != null) {
            Gdx.app.postRunnable(() -> scrollPane.setScrollY(savedScrollY));
        }
    }

    private void updateTabHighlight() {
        if (plantsTabBtn != null) {
            plantsTabBtn.setColor(currentTab.equals("Plants") ? Color.GOLD : Color.WHITE);
        }
        if (zombiesTabBtn != null) {
            zombiesTabBtn.setColor(currentTab.equals("Zombies") ? Color.GOLD : Color.WHITE);
        }
    }

    // ==================== زبانه گیاهان ====================

    private void buildPlantsTab() {
        Table filterPanel = new Table();
        filterPanel.setBackground(new TextureRegionDrawable(createSolidColorTexture(0.12f, 0.12f, 0.18f, 0.92f)));
        filterPanel.pad(10);
        filterPanel.defaults().pad(3).left();

        Label filterLabel = new Label("🔍 FILTERS", skin);
        filterLabel.setFontScale(1.2f);
        filterLabel.setColor(Color.GOLD);
        filterPanel.add(filterLabel).colspan(2).padBottom(5).row();

        Label catLabel = new Label("Category:", skin);
        catLabel.setFontScale(0.9f);
        filterPanel.add(catLabel).left();

        PlantCategory[] enumValues = PlantCategory.values();
        String[] dynamicCategories = new String[enumValues.length + 1];
        dynamicCategories[0] = "All";
        for (int i = 0; i < enumValues.length; i++) {
            dynamicCategories[i + 1] = enumValues[i].name();
        }

        SelectBox<String> categoryFilter = new SelectBox<>(skin);
        categoryFilter.setItems(dynamicCategories);
        categoryFilter.setAlignment(Align.center);
        categoryFilter.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String selected = categoryFilter.getSelected();
                selectedFilterCategory = selected.equals("All") ? null : PlantCategory.valueOf(selected);
                rebuildContent();
            }
        });
        filterPanel.add(categoryFilter).width(130).height(30).row();

        Label statusLabel = new Label("Status:", skin);
        statusLabel.setFontScale(0.9f);
        filterPanel.add(statusLabel).left();

        SelectBox<String> statusFilter = new SelectBox<>(skin);
        statusFilter.setItems("All", "Unlocked", "Locked", "Upgradable");
        statusFilter.setAlignment(Align.center);
        statusFilter.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                filterType = statusFilter.getSelected();
                rebuildContent();
            }
        });
        filterPanel.add(statusFilter).width(130).height(30).row();

        Table listTable = new Table();
        listTable.defaults().pad(4);

        String[] allPlants = PlantFactory.getAllPlantNames();
        List<Plant> filteredPlants = new ArrayList<>();
        Set<String> addedNames = new HashSet<>(); // ← جلوگیری از تکرار

        for (String name : allPlants) {
            if (addedNames.contains(name)) continue; // رد کردن تکراری‌ها
            addedNames.add(name);

            Plant plant = PlantFactory.createPlant(name);
            if (plant == null) continue;

            if (selectedFilterCategory != null && plant.getCategory() != selectedFilterCategory) continue;

            boolean isUnlocked = currentUser.isPlantUnlocked(name);
            int currentLevel = currentUser.getPlantLevel(name);
            int requiredSeeds = 5 + (currentLevel - 1) * 2;
            int userSeeds = currentUser.getSeedPackets(name);
            boolean canUpgrade = isUnlocked && userSeeds >= requiredSeeds && currentUser.getCoins() >= 100 * currentLevel;

            if (filterType.equals("Unlocked") && !isUnlocked) continue;
            if (filterType.equals("Locked") && isUnlocked) continue;
            if (filterType.equals("Upgradable") && !canUpgrade) continue;

            filteredPlants.add(plant);
        }

        int colCount = 0;
        int maxCols = 5;
        for (Plant plant : filteredPlants) {
            Table card = createPlantCard(plant);
            listTable.add(card).width(145).height(175);
            colCount++;
            if (colCount % maxCols == 0) listTable.row();
        }

        scrollPane = new ScrollPane(listTable, skin);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, true);

        contentTable.add(scrollPane).fillX().width(800).padRight(8);
        contentTable.add(filterPanel).width(180).top().padTop(0);
    }

    // ===== کارت گیاه (با همان اصلاح قبلی که اوکی بود) =====
    private Table createPlantCard(Plant plant) {
        Table card = new Table();
        card.setBackground(new TextureRegionDrawable(createCardBackground()));
        card.pad(6);
        card.defaults().pad(2);

        String plantName = plant.getName();
        boolean isUnlocked = currentUser.isPlantUnlocked(plantName);
        int level = currentUser.getPlantLevel(plantName);
        int userSeeds = currentUser.getSeedPackets(plantName);
        int requiredSeeds = 5 + (level - 1) * 2;

        // ===== تصویر =====
        Image img = getPlantImage(plantName);
        card.add(img).size(54, 54).colspan(2).padBottom(2).row();

        // ===== نام =====
        Label nameLabel = new Label(plantName, skin);
        nameLabel.setFontScale(0.9f);
        nameLabel.setColor(Color.WHITE);
        nameLabel.setAlignment(Align.center);
        card.add(nameLabel).colspan(2).padBottom(2).row();

        // ===== سطح و قفل =====
        Table infoRow = new Table();
        Label levelLabel = new Label("Lv" + level, skin);
        levelLabel.setFontScale(0.75f);
        levelLabel.setColor(Color.CYAN);
        infoRow.add(levelLabel).left();

        if (!isUnlocked) {
            Label lockLabel = new Label("🔒", skin);
            lockLabel.setFontScale(1.1f);
            lockLabel.setColor(Color.RED);
            infoRow.add(lockLabel).right().expandX();
        }
        card.add(infoRow).colspan(2).fillX().row();

        // ===== دکمه‌ها =====
        if (isUnlocked) {
            // نوار بذر
            Table seedRow = new Table();
            seedRow.add(new Label("Seeds:", skin)).left().padRight(3);
            ProgressBar seedBar = new ProgressBar(0, requiredSeeds, 1, false, skin);
            seedBar.setValue(Math.min(userSeeds, requiredSeeds));
            seedBar.setColor(Color.GOLD);
            seedRow.add(seedBar).width(50).height(9);
            seedRow.add(new Label(userSeeds + "/" + requiredSeeds, skin)).left().padLeft(3);
            card.add(seedRow).colspan(2).fillX().row();

            boolean canUpgrade = userSeeds >= requiredSeeds && currentUser.getCoins() >= 100 * level;
            if (canUpgrade) {
                TextButton upgradeBtn = new TextButton("⬆ UP", skin);
                upgradeBtn.getLabel().setFontScale(0.65f);
                upgradeBtn.setColor(Color.ORANGE);
                upgradeBtn.setName("upgradeBtn");
                upgradeBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        event.stop();
                        handleUpgradePlant(plantName);
                    }
                });
                card.add(upgradeBtn).colspan(2).width(65).height(20).row();
            } else {
                Label needLabel = new Label("Need " + (requiredSeeds - userSeeds), skin);
                needLabel.setFontScale(0.9f);
                needLabel.setColor(Color.LIGHT_GRAY);
                card.add(needLabel).colspan(2).row();
            }
        } else {
            TextButton buyBtn = new TextButton("BUY 2000", skin);
            buyBtn.getLabel().setFontScale(0.7f);
            buyBtn.setColor(Color.GREEN);
            buyBtn.setName("buyBtn");
            buyBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    event.stop();
                    handlePurchasePlant(plantName);
                }
            });
            card.add(buyBtn).colspan(2).width(85).height(22).row();
        }

        // ===== شنونده‌ی کارت =====
        card.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Actor target = event.getTarget();
                while (target != null) {
                    if (target instanceof TextButton) {
                        TextButton btn = (TextButton) target;
                        if ("buyBtn".equals(btn.getName()) || "upgradeBtn".equals(btn.getName())) {
                            return;
                        }
                    }
                    target = target.getParent();
                }
                showPlantDetailDialog(plant);
            }
        });

        return card;
    }

    // ===== دیالوگ جزییات گیاه =====
    private void showPlantDetailDialog(Plant plant) {
        Dialog dialog = new Dialog("", skin, "dialog");
        dialog.setModal(true);
        dialog.setMovable(false);

        Table content = dialog.getContentTable();
        content.pad(12);
        content.defaults().pad(3);

        // ===== هدر =====
        Table headerRow = new Table();
        Label titleLabel = new Label("🌱 " + plant.getName(), skin);
        titleLabel.setFontScale(1.8f);
        titleLabel.setColor(Color.GOLD);
        headerRow.add(titleLabel).left().expandX();
        content.add(headerRow).colspan(2).fillX().row();

        Label separator = new Label("─────────────────────", skin);
        separator.setColor(Color.GRAY);
        content.add(separator).colspan(2).padBottom(6).row();

        // ===== ✅ انیمیشن گیاه (کاملاً مستقل) =====
        Table animContainer = new Table();

        // گرفتن اطلاعات از مپ اختصاصی کلکسیون
        String[] animData = getCollectionAnimData(plant.getName());
        String pamPath = animData[0];
        String animName = animData[1];

        if (pamPath != null && !pamPath.isEmpty()) {
            // بارگذاری اجباری و هم‌زمان (فقط برای همین دیالوگ)
            pamPlayer.loadSync(pamPath);

            // ساخت Actor با اطلاعات مستقل
            PamAnimationActor animActor = new PamAnimationActor(
                pamPlayer,
                pamPath,
                animName,  // ← از مپ اختصاصی
                true
            );
            animActor.setScale(0.7f); // می‌توانید سایز را جداگانه تنظیم کنید
            animActor.setOffset(0, -5);
            animContainer.add(animActor).size(100, 100);

            System.out.println("🎬 [Collection] Playing animation: " + pamPath + " -> " + animName);
        } else {
            animContainer.add(new Label("🎴", skin)).size(90, 90);
        }

        content.add(animContainer).colspan(2).padBottom(6).row();

        // ===== ادامه اطلاعات گیاه (بدون تغییر) =====
        Table infoTable = new Table();
        infoTable.defaults().pad(2).left();

        infoTable.add(new Label("Health: " + plant.getMaxHealth(), skin)).left().row();
        infoTable.add(new Label("Cost: " + plant.getSunCost() + " sun", skin)).left().row();
        infoTable.add(new Label("Damage: " + plant.getDamage(), skin)).left().row();
        infoTable.add(new Label("Category: " + plant.getCategory(), skin)).left().row();
        infoTable.add(new Label("Level: " + currentUser.getPlantLevel(plant.getName()), skin)).left().row();
        infoTable.add(new Label("Unlocked: " + (currentUser.isPlantUnlocked(plant.getName()) ? "✅ Yes" : "🔒 No"), skin)).left().row();

        StringBuilder tagsStr = new StringBuilder("Tags: ");
        for (PlantTag tag : plant.getTags()) {
            tagsStr.append(tag).append(" ");
        }
        infoTable.add(new Label(tagsStr.toString(), skin)).colspan(2).left().row();

        int userSeeds = currentUser.getSeedPackets(plant.getName());
        int requiredSeeds = 5 + (currentUser.getPlantLevel(plant.getName()) - 1) * 2;
        infoTable.add(new Label("Seeds: " + userSeeds + "/" + requiredSeeds, skin)).colspan(2).left().row();

        content.add(infoTable).fillX();

        // ===== دکمه Close =====
        TextButton closeBottomBtn = new TextButton("Close", skin);
        closeBottomBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });
        content.add(closeBottomBtn).colspan(2).width(100).height(40).padTop(8);

        dialog.show(stage);
    }

    // ==================== زبانه زامبی‌ها ====================

    private void buildZombiesTab() {
        Table filterPanel = new Table();
        filterPanel.setBackground(new TextureRegionDrawable(createSolidColorTexture(0.12f, 0.12f, 0.18f, 0.92f)));
        filterPanel.pad(10);
        filterPanel.defaults().pad(3).left();

        Label filterLabel = new Label("🔍 FILTERS", skin);
        filterLabel.setFontScale(1.2f);
        filterLabel.setColor(Color.GOLD);
        filterPanel.add(filterLabel).colspan(2).padBottom(5).row();

        Label infoLabel = new Label("Seen zombies appear\nwith image.", skin);
        infoLabel.setFontScale(0.9f);
        infoLabel.setColor(Color.LIGHT_GRAY);
        filterPanel.add(infoLabel).row();

        Table listTable = new Table();
        listTable.defaults().pad(4);

        String[] allZombies = ZombieFactory.getAllZombieNames();
        int colCount = 0;
        int maxCols = 5;

        for (String name : allZombies) {
            boolean isSeen = currentUser.isZombieSeen(name);
            Table card = createZombieCard(name, isSeen);
            listTable.add(card).width(145).height(165);
            colCount++;
            if (colCount % maxCols == 0) {
                listTable.row();
            }
        }

        scrollPane = new ScrollPane(listTable, skin);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, true);

        contentTable.add(scrollPane).fillX().width(800).padRight(8);
        contentTable.add(filterPanel).width(180).top().padTop(0);
    }
    private TextureRegion getZombieTextureRegion(String zombieName) {
        String key = "IMAGE_ZOMBIE_" + zombieName.toUpperCase();
        if (ZOMBIE_IMAGE_KEY_EXCEPTIONS.containsKey(zombieName)) {
            key = ZOMBIE_IMAGE_KEY_EXCEPTIONS.get(zombieName);
        } else {
            String altKey = "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_" + zombieName.toUpperCase();
            if (textureBank.region(altKey) != null) {
                key = altKey;
            }
        }
        return textureBank.region(key);
    }

    private Table createZombieCard(String zombieName, boolean isSeen) {
        Table card = new Table();
        card.setBackground(new TextureRegionDrawable(createCardBackground()));
        card.pad(6);
        card.defaults().pad(2);

        if (isSeen) {
            // ===== بررسی: اگر BasicZombie است، از فایل jpg استفاده کن =====
            if ("BasicZombie".equals(zombieName)) {
                // لود کردن عکس از فایل
                Texture texture = new Texture(Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets/basiczombie.jpg"));
                Image img = new Image(texture);
                card.add(img).size(54, 54).padBottom(2).row();

                Label nameLabel = new Label(zombieName, skin);
                nameLabel.setFontScale(0.9f);
                nameLabel.setColor(Color.WHITE);
                card.add(nameLabel).row();

                Zombie zombie = ZombieFactory.createZombie(zombieName);
                if (zombie != null) {
                    card.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            showZombieDetailDialog(zombie);
                        }
                    });
                }
                return card;
            }

            // ===== بقیه زامبی‌ها: با تصویر از TextureBank یا انیمیشن =====
            TextureRegion region = getZombieTextureRegion(zombieName);
            Actor visual;

            if (region != null) {
                visual = new Image(region);
            } else {
                String pamPath = getZombiePamPath(zombieName);
                if (pamPath != null && !pamPath.isEmpty()) {
                    pamPlayer.loadSync(pamPath);
                    PamAnimationActor animActor = new PamAnimationActor(
                        pamPlayer,
                        pamPath,
                        "idle",
                        true
                    );
                    animActor.setScale(0.5f);
                    animActor.setOffset(0, 0);
                    visual = animActor;
                } else {
                    visual = createFallbackZombieImage();
                }
            }

            card.add(visual).size(54, 54).padBottom(2).row();

            Label nameLabel = new Label(zombieName, skin);
            nameLabel.setFontScale(0.9f);
            nameLabel.setColor(Color.WHITE);
            card.add(nameLabel).row();

            Zombie zombie = ZombieFactory.createZombie(zombieName);
            if (zombie != null) {
                card.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        showZombieDetailDialog(zombie);
                    }
                });
            }
        } else {
            // ===== زامبی دیده نشده =====
            Table emptyBox = new Table();
            emptyBox.setBackground(new TextureRegionDrawable(createSolidColorTexture(0.2f, 0.2f, 0.2f, 1f)));

            Label questionLabel = new Label("❓", skin);
            questionLabel.setFontScale(2f);
            questionLabel.setColor(Color.WHITE);
            emptyBox.add(questionLabel).size(54, 54);

            card.add(emptyBox).size(54, 54).padBottom(2).row();

            Label unknownLabel = new Label("???", skin);
            unknownLabel.setFontScale(0.9f);
            unknownLabel.setColor(Color.GRAY);
            card.add(unknownLabel).row();

            Label hintLabel = new Label("Not discovered", skin);
            hintLabel.setFontScale(0.65f);
            hintLabel.setColor(Color.DARK_GRAY);
            card.add(hintLabel).row();
        }

        return card;
    }

    private void showZombieDetailDialog(Zombie zombie) {
        Dialog dialog = new Dialog("", skin, "dialog");
        dialog.setModal(true);
        dialog.setMovable(false);

        Table content = dialog.getContentTable();
        content.pad(12);
        content.defaults().pad(3);

        // ===== هدر (فقط عنوان، بدون دکمه Close) =====
        Table headerRow = new Table();
        Label titleLabel = new Label("🧟 " + zombie.getName(), skin);
        titleLabel.setFontScale(1.8f);
        titleLabel.setColor(Color.RED);
        headerRow.add(titleLabel).left().expandX();
        // دکمه Close حذف شد ✅
        content.add(headerRow).colspan(2).fillX().row();

        Label separator = new Label("─────────────────────", skin);
        separator.setColor(Color.GRAY);
        content.add(separator).colspan(2).padBottom(6).row();

        // ===== ✅ انیمیشن زامبی =====
        // ===== ✅ انیمیشن زامبی =====
        // ===== ✅ انیمیشن زامبی =====
        Table animContainer = new Table();
        String pamPath = getZombiePamPath(zombie.getName());
        String animName;

// بررسی: اگر زامبی باکت هد یا مخروطی است، از انیمیشن "idle" استفاده کن
        if ("BucketHead".equals(zombie.getName()) ||
            "ConeHead".equals(zombie.getName()) ||
            "BlockHead".equals(zombie.getName())) {
            animName = "walk";
        } else {
            animName = zombie.getCurrentAnimation(false); // برای بقیه زامبی‌ها
        }

        if (pamPath != null && !pamPath.isEmpty()) {
            pamPlayer.loadSync(pamPath);
            PamAnimationActor animActor = new PamAnimationActor(
                pamPlayer,
                pamPath,
                animName,
                true
            );
            animActor.setScale(0.7f);
            animActor.setOffset(0, -5);
            animContainer.add(animActor).size(100, 100);
            System.out.println("🎬 [Collection] Playing zombie animation: " + pamPath + " -> " + animName);
        } else {
            Image img = getZombieImage(zombie.getName());
            animContainer.add(img).size(90, 90);
        }

        content.add(animContainer).colspan(2).padBottom(6).row();

        // ===== اطلاعات زامبی =====
        Table infoTable = new Table();
        infoTable.defaults().pad(2).left();
        infoTable.add(new Label("Health: " + zombie.getMaxHealth(), skin)).left().row();
        infoTable.add(new Label("Speed: " + zombie.getSpeed(), skin)).left().row();
        infoTable.add(new Label("Damage: " + zombie.getDamage(), skin)).left().row();
        infoTable.add(new Label("Wave Cost: " + zombie.getWaveCost(), skin)).left().row();

        if (!zombie.getArmors().isEmpty()) {
            infoTable.add(new Label("Armors:", skin)).left().row();
            for (var armor : zombie.getArmors()) {
                infoTable.add(new Label("  - " + armor.getType() + " (HP: " + armor.getMaxHealth() + ")", skin)).left().row();
            }
        }

        content.add(infoTable).fillX();

        // ===== دکمه Close (فقط همین یکی) =====
        TextButton closeBottomBtn = new TextButton("Close", skin);
        closeBottomBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });
        content.add(closeBottomBtn).colspan(2).width(100).height(40).padTop(8);

        dialog.show(stage);
    }
    private String getZombiePamPath(String zombieName) {
        switch (zombieName) {
            // ===== مصر باستان =====
            case "BasicZombie":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";
            case "ConeHead":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_CONEHEAD/ZOMBIE_EGYPT_CONEHEAD.PAM";
            case "BucketHead":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";

            case "Ra":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM";
            case "Explorer":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM";
            case "TombRaiser":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_TOMBRAISER/ZOMBIE_EGYPT_TOMBRAISER.PAM";
            case "Gargantuar":
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_GARGANTUAR/ZOMBIE_EGYPT_GARGANTUAR.PAM";

            // ===== غارهای یخی =====
            case "Dodo":
                return "768/INITIAL/ZOMBIE/ZOMBIE_DODO/ZOMBIE_DODO.PAM";
            case "Hunter":
                return "768/INITIAL/ZOMBIE/ZOMBIE_HUNTER/ZOMBIE_HUNTER.PAM";
            case "Troglobite":
                return "768/INITIAL/ZOMBIE/ZOMBIE_TROGLOBITE/ZOMBIE_TROGLOBITE.PAM";

            // ===== ساحل =====
            case "Fisherman":
                return "768/INITIAL/ZOMBIE/ZOMBIE_FISHERMAN/ZOMBIE_FISHERMAN.PAM";
            case "Snorkel":
                return "768/INITIAL/ZOMBIE/ZOMBIE_SNORKEL/ZOMBIE_SNORKEL.PAM";
            case "Octopus":
                return "768/INITIAL/ZOMBIE/ZOMBIE_OCTOPUS/ZOMBIE_OCTOPUS.PAM";

            // ===== قرون وسطی =====
            case "Knight":
                return "768/INITIAL/ZOMBIE/ZOMBIE_KNIGHT/ZOMBIE_KNIGHT.PAM";
            case "Juggler":
                return "768/INITIAL/ZOMBIE/ZOMBIE_JUGGLER/ZOMBIE_JUGGLER.PAM";
            case "Wizard":
                return "768/INITIAL/ZOMBIE/ZOMBIE_WIZARD/ZOMBIE_WIZARD.PAM";
            case "King":
                return "768/INITIAL/ZOMBIE/ZOMBIE_KING/ZOMBIE_KING.PAM";

            // ===== زامبی‌های عمومی =====
            case "Imp":
                return "768/INITIAL/ZOMBIE/ZOMBIE_IMP/ZOMBIE_IMP.PAM";
            case "AllStar":
                return "768/INITIAL/ZOMBIE/ZOMBIE_ALLSTAR/ZOMBIE_ALLSTAR.PAM";
            case "Newspaper":
                return "768/INITIAL/ZOMBIE/ZOMBIE_NEWSPAPER/ZOMBIE_NEWSPAPER.PAM";
            case "BarrelRoller":
                return "768/INITIAL/ZOMBIE/ZOMBIE_BARRELROLLER/ZOMBIE_BARRELROLLER.PAM";

            // ===== پیش‌فرض =====
            default:
                System.out.println("⚠️ Zombie PAM path not found for: " + zombieName + ", using BasicZombie as fallback.");
                return "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";
        }
    }


    // ==================== تصاویر ====================
    private static final Map<String, String> PLANT_IMAGE_KEY_EXCEPTIONS = new HashMap<>();
    static {
        PLANT_IMAGE_KEY_EXCEPTIONS.put("PierceMint" , "IMAGE_UI_PACKETS_SPEARMINT") ;
         PLANT_IMAGE_KEY_EXCEPTIONS.put("Rotobaga", "IMAGE_UI_PACKETS_XSHOT");
        PLANT_IMAGE_KEY_EXCEPTIONS.put("CherryBomb", "IMAGE_UI_PACKETS_CHERRY_BOMB");
        PLANT_IMAGE_KEY_EXCEPTIONS.put("IcebergLettuce" , "IMAGE_UI_PACKETS_ICEBURG");

        // گیاهان دیگر با کلید غیراستاندارد را اینجا اضافه کنید
    }
    private Image getPlantImage(String plantName) {
        String key = "IMAGE_UI_PACKETS_" + plantName.toUpperCase();
        if (PLANT_IMAGE_KEY_EXCEPTIONS.containsKey(plantName)) {
            key = PLANT_IMAGE_KEY_EXCEPTIONS.get(plantName);
        }
        TextureRegion region = textureBank.region(key);

        if (region == null) {
            switch (plantName) {
                case "FirePea":
                    region = textureBank.region("IMAGE_UI_PACKETS_FIREPEASHOOTER");
                    break;
                case "BowlingBulb":
                    region = textureBank.region("IMAGE_UI_PACKETS_BOWLINGBULB");
                    break;
                case "CabbagePult":
                    region = textureBank.region("IMAGE_UI_PACKETS_CABBAGEPULT");
                    break;
                case "KernelPult":
                    region = textureBank.region("IMAGE_UI_PACKETS_KERNELPULT");
                    break;
                case "MelonPult":
                    region = textureBank.region("IMAGE_UI_PACKETS_MELONPULT");
                    break;
                case "WinterMelon":
                    region = textureBank.region("IMAGE_UI_PACKETS_WINTERMELON");
                    break;
                case "PrimalSunflower":
                    region = textureBank.region("IMAGE_UI_PACKETS_PRIMALSUNFLOWER");
                    break;
                case "GoldBloom":
                    region = textureBank.region("IMAGE_UI_PACKETS_GOLDBLOOM");
                    break;
                case "Rotobaga":   // ← استثنا
                    region = textureBank.region("IMAGE_UI_PACKETS_XSHOT");
                    break;
                default:
                    break;
            }
        }

        if (region != null) {
            return new Image(region);
        }
        return createFallbackImage(plantName);
    }
    private static final Map<String, String> ZOMBIE_IMAGE_KEY_EXCEPTIONS = new HashMap<>();
    static {
        // استثناهای تصاویر زامبی‌ها
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("Explorer", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_EXPLORER");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("BucketHead", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_DARK_ARMOR2");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("ConeHead", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_DARK_ARMOR1");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("Knight", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_DARK_ARMOR3");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("TombRaiser", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_TOMB_RAISER");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("ImpDragon", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_DARK_IMP_DRAGON");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("Arcade", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_EIGHTIES_ARCADE");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("Piano", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_PIANO");
        ZOMBIE_IMAGE_KEY_EXCEPTIONS.put("Prospector", "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_PROSPECTOR");
        // سایر استثناها را اینجا اضافه کن
    }
    private Image getZombieImage(String zombieName) {
        // ۱. کلید پیش‌فرض
        String key = "IMAGE_ZOMBIE_" + zombieName.toUpperCase();

        // ۲. بررسی استثنا
        if (ZOMBIE_IMAGE_KEY_EXCEPTIONS.containsKey(zombieName)) {
            key = ZOMBIE_IMAGE_KEY_EXCEPTIONS.get(zombieName);
        } else {
            // ۳. امتحان کلید جایگزین برای بعضی زامبی‌ها
            String altKey = "IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_" + zombieName.toUpperCase();
            if (textureBank.region(altKey) != null) {
                key = altKey;
            }
        }

        TextureRegion region = textureBank.region(key);
        if (region != null) {
            return new Image(region);
        }

        // ۴. فال‌بک: تصویر پیش‌فرض یا کادر خالی
        return createFallbackZombieImage();
    }

    private Image createFallbackZombieImage() {
        Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.2f, 0.2f, 0.2f, 1f);
        pixmap.fill();
        pixmap.setColor(Color.WHITE);
        pixmap.drawRectangle(0, 0, 64, 64);
        pixmap.setColor(Color.GRAY);
        pixmap.drawLine(0, 0, 64, 64);
        pixmap.drawLine(64, 0, 0, 64);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new Image(texture);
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

    // ==================== UI Helpers ====================

    private TextureRegionDrawable createCardBackground() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.18f, 0.18f, 0.22f, 0.92f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    private TextureRegionDrawable createSolidColorTexture(float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    // ==================== عملیات خرید و ارتقا ====================

    private void handlePurchasePlant(String plantName) {
        if (currentUser.isPlantUnlocked(plantName)) {
            showMessage("❌ Already unlocked!");
            return;
        }
        if (currentUser.getCoins() < 2000) {
            showMessage("❌ Not enough coins! Need 2000.");
            return;
        }
        currentUser.spendCoins(2000);
        currentUser.addUnlockedPlant(plantName);
        currentUser.addSeedPackets(plantName, 5);

        users.put(currentUser.getUsername(), currentUser);
        DataSaver.saveUsers();

        showMessage("✅ " + plantName + " purchased! (+5 seeds)");
        topBar.updateLabels();
        rebuildContent();
    }

    private void handleUpgradePlant(String plantName) {
        int level = currentUser.getPlantLevel(plantName);
        int requiredCoins = 100 * level;
        int requiredSeeds = 5 + (level - 1) * 2;
        int userSeeds = currentUser.getSeedPackets(plantName);

        if (currentUser.getCoins() < requiredCoins) {
            showMessage("❌ Need " + requiredCoins + " coins!");
            return;
        }
        if (userSeeds < requiredSeeds) {
            showMessage("❌ Need " + requiredSeeds + " seeds!");
            return;
        }
        currentUser.spendCoins(requiredCoins);
        currentUser.useSeedPackets(plantName, requiredSeeds);
        currentUser.levelUpPlant(plantName);

        users.put(currentUser.getUsername(), currentUser);
        DataSaver.saveUsers();

        showMessage("✅ " + plantName + " upgraded to Level " + (level + 1) + "!");
        topBar.updateLabels();
        rebuildContent();
    }
    private String getPlantPamPath(String plantName) {
        // مسیرهای اختصاصی برای گیاهانی که نام فایلشون با نام گیاه یکی نیست
        switch (plantName) {
            // ===== آفتاب‌گردان‌ها =====
            case "Sunflower":
                return "768/INITIAL/PLANT/SUNFLOWER/SUNFLOWER.PAM";
            case "TwinSunflower":
                return "768/INITIAL/PLANT/TWINSUNFLOWER/TWINSUNFLOWER.PAM";
            case "SunShroom":
                return "768/INITIAL/PLANT/SUNSHROOM/SUNSHROOM.PAM";
            case "PrimalSunflower":
                return "768/INITIAL/PLANT/PRIMALSUNFLOWER/PRIMALSUNFLOWER.PAM";
            case "GoldBloom":
                return "768/INITIAL/PLANT/GOLDBLOOM/GOLDBLOOM.PAM";

            // ===== پرتاب‌کننده‌ها =====
            case "Peashooter":
                return "768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM";
            case "Repeater":
                return "768/INITIAL/PLANT/REPEATER/REPEATER.PAM";
            case "SnowPea":
                return "768/INITIAL/PLANT/SNOWPEA/SNOWPEA.PAM";
            case "FirePea":
                return "768/INITIAL/PLANT/FIREPEASHOOTER/FIREPEASHOOTER.PAM";
            case "Threepeater":
                return "768/INITIAL/PLANT/THREEPEATER/THREEPEATER.PAM";
            case "Rotobaga":
                return "768/FULL/PLANT/ROTORUTABAGA/ROTORUTABAGA.PAM";
            case "SplitPea":
                return "768/INITIAL/PLANT/SPLITPEA/SPLITPEA.PAM";
            case "Citron":
                return "768/INITIAL/PLANT/CITRON/CITRON.PAM";
            case "BowlingBulb":
                return "768/INITIAL/PLANT/BOWLINGBULB/BOWLINGBULB.PAM";
            case "SeaShroom":
                return "768/INITIAL/PLANT/SEASHROOM/SEASHROOM.PAM";
            case "PuffShroom":
                return "768/INITIAL/PLANT/PUFFSHROOM/PUFFSHROOM.PAM";

            // ===== پرتاب‌کننده‌های هوایی =====
            case "CabbagePult":
                return "768/INITIAL/PLANT/CABBAGEPULT/CABBAGEPULT.PAM";
            case "KernelPult":
                return "768/INITIAL/PLANT/KERNALPULT/KERNALPULT.PAM";
            case "MelonPult":
                return "768/INITIAL/PLANT/MELONPULT/MELONPULT.PAM";
            case "WinterMelon":
                return "768/INITIAL/PLANT/WINTERMELON/WINTERMELON.PAM";
            case "PepperPult":
                return "768/INITIAL/PLANT/PEPPERPULT/PEPPERPULT.PAM";

            // ===== انفجاری‌ها =====
            case "PotatoMine":
                return "768/INITIAL/PLANT/POTATOMINE/POTATOMINE.PAM";
            case "PrimalPotatoMine":
                return "768/INITIAL/PLANT/PRIMALPOTATOMINE/PRIMALPOTATOMINE.PAM";
            case "CherryBomb":
                return "768/FULL/PLANT/CHERRYBOMB/CHERRYBOMB.PAM";
            case "Squash":
                return "768/INITIAL/PLANT/SQUASH/SQUASH.PAM";
            case "Jalapeno":
                return "768/INITIAL/PLANT/JALAPENO/JALAPENO.PAM";
            case "DoomShroom":
                return "768/INITIAL/PLANT/DOOMSHROOM/DOOMSHROOM.PAM";
            case "IcebergLettuce":
                return "768/INITIAL/PLANT/ICEBURG/ICEBURG.PAM";
            case "IceShroom":
                return "768/INITIAL/PLANT/ICESHROOM/ICESHROOM.PAM";
            case "GraveBuster":
                return "768/INITIAL/PLANT/GRAVEBUSTER/GRAVEBUSTER.PAM";
            case "HotPotato":
                return "768/INITIAL/PLANT/HOTPOTATO/HOTPOTATO.PAM";
            case "TangleKelp":
                return "768/INITIAL/PLANT/TANGLEKELP/TANGLEKELP.PAM";

            // ===== مبارزان =====
            case "Chomper":
                return "768/INITIAL/PLANT/CHOMPER/CHOMPER.PAM";
            case "BonkChoy":
                return "768/INITIAL/PLANT/BONKCHOY/BONKCHOY.PAM";
            case "PhatBeet":
                return "768/FULL/PLANT/PHATBEETS/PHATBEETS.PAM";

            // ===== مدافعان =====
            case "WallNut":
                return "768/INITIAL/PLANT/WALLNUT/WALLNUT.PAM";
            case "TallNut":
                return "768/INITIAL/PLANT/TALLNUT/TALLNUT.PAM";
            case "Endurian":
                return "768/INITIAL/PLANT/ENDURIAN/ENDURIAN.PAM";
            case "Garlic":
                return "768/INITIAL/PLANT/GARLIC/GARLIC.PAM";
            case "Pumpkin":
                return "768/INITIAL/PLANT/PUMPKIN/PUMPKIN.PAM";
            case "SunBean":
                return "768/INITIAL/PLANT/SUNBEAN/SUNBEAN.PAM";

            // ===== تغییردهنده‌ها =====
            case "Torchwood":
                return "768/INITIAL/PLANT/TORCHWOOD/TORCHWOOD.PAM";
            case "MagnetShroom":
                return "768/INITIAL/PLANT/MAGNETSHROOM/MAGNETSHROOM.PAM";
            case "LilyPad":
                return "768/INITIAL/PLANT/LILYPAD/LILYPAD.PAM";
            case "Imitater":
                return "768/INITIAL/PLANT/IMITATER/IMITATER.PAM";

            // ===== نعناع‌ها =====
            case "AppeaseMint":
                return "768/INITIAL/PLANT/APPEASEMINT/APPEASEMINT.PAM";
            case "ArmaMint":
                return "768/INITIAL/PLANT/ARMAMINT/ARMAMINT.PAM";
            case "BombardMint":
                return "768/INITIAL/PLANT/BOMBARDMINT/BOMBARDMINT.PAM";
            case "EnchantMint":
                return "768/INITIAL/PLANT/ENCHANTMINT/ENCHANTMINT.PAM";
            case "EnforceMint":
                return "768/INITIAL/PLANT/ENFORCEMINT/ENFORCEMINT.PAM";
            case "EnlightenMint":
                return "768/INITIAL/PLANT/ENLIGHTENMINT/ENLIGHTENMINT.PAM";
            case "PierceMint":
                return "768/INITIAL/PLANT/PIERCEMINT/PIERCEMINT.PAM";
            case "ReinforceMint":
                return "768/INITIAL/PLANT/REINFORCEMINT/REINFORCEMINT.PAM";

            // ===== نفوذکننده‌ها =====
            case "Cactus":
                return "768/INITIAL/PLANT/CACTUS/CACTUS.PAM";
            case "FumeShroom":
                return "768/INITIAL/PLANT/FUMESHROOM/FUMESHROOM.PAM";

            // ===== پیش‌فرض (اگه گیاهی توی لیست نبود) =====
            default:
                System.out.println("⚠️ PAM path not found for: " + plantName + ", using Peashooter as fallback.");
                return "768/INITIAL/PLANT/PEASHOOTER/PEASHOOTER.PAM";
        }
    }
    private void showMessage(String msg) {
        messageLabel.setText(msg);
        messageLabel.setColor(msg.startsWith("❌") ? Color.RED : Color.GREEN);
    }

    // ==================== LibGDX ====================

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);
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
