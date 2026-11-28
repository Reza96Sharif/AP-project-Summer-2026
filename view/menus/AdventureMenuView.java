package Ap.Sut.view.menus;

import Ap.Sut.model.chapters.Chapter;
import Ap.Sut.model.chapters.ChapterManager;
import Ap.Sut.model.stages.special.ConveyorBeltStage;
import Ap.Sut.model.user.User;

import Ap.Sut.view.TopBar;
import Ap.Sut.view.game.GamePlayView;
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

import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.Map;

public class AdventureMenuView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final ChapterManager chapterManager;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private Table mainTable;
    private TopBar topBar;

    // ========== سازنده با TextureBank ==========
    public AdventureMenuView(Game game, Map<String, User> users, User currentUser, TextureBank textureBank) {
        this.game = game;
        this.users = users;
        this.currentUser = currentUser;
        this.textureBank = textureBank;
        this.chapterManager = new ChapterManager(currentUser);
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // ===== TopBar جدید (جایگزین نوار قدیمی) =====
        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);

        // ===== جدول اصلی محتوا =====
        mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.center();

        stage.addActor(mainTable);

        showChaptersList();
    }

    // ۱. نمایش لیست فصل‌ها
    private void showChaptersList() {
        mainTable.clearChildren();

        // ============================================================
        // عنوان (بدون دکمه کلکسیون)
        // ============================================================
        Label titleLabel = new Label("SELECT CHAPTER", skin);
        titleLabel.setFontScale(2.2f);
        titleLabel.setColor(Color.GREEN);
        titleLabel.setAlignment(Align.center);
        mainTable.add(titleLabel).colspan(2).padBottom(20).row();

        // ============================================================
        // لیست فصل‌ها
        // ============================================================
        for (int i = 0; i < chapterManager.getChapters().size(); i++) {
            Chapter chapter = chapterManager.getChapter(i);

            int completedCount = 0;
            for (int s = 0; s < chapter.getTotalStages(); s++) {
                String uniqueId = chapter.getName() + "_" + s;
                if (currentUser.isStageCompleted(uniqueId)) {
                    completedCount++;
                }
            }

            String statusText = chapter.isUnlocked() ? "" : " [LOCKED]";
            String btnText = chapter.getName() + " (" + completedCount + "/" + chapter.getTotalStages() + ")" + statusText;

            TextButton chapterButton = new TextButton(btnText, skin);
            chapterButton.setDisabled(!chapter.isUnlocked());

            if (chapter.isUnlocked()) {
                chapterButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        showStagesList(chapter);
                    }
                });
            }

            mainTable.add(chapterButton).width(380).height(55).pad(8).row();
        }

        // ============================================================
        // دکمه برگشت به منوی اصلی
        // ============================================================
        TextButton backButton = new TextButton("BACK TO MAIN MENU", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });
        mainTable.add(backButton).width(200).height(45).padTop(25).row();

        // ============================================================
        // ===== دکمه کلکسیون (پایین چپ) =====
        // ============================================================
        Table collectionGroup = new Table();
        collectionGroup.defaults().pad(2);

        // ===== آیکون =====
        TextureRegion iconRegion = textureBank.region("IMAGE_UI_ALMANAC_PACKETS_ZOMBIES_BEACH_SNORKEL");
        Image iconImage;
        if (iconRegion != null) {
            iconImage = new Image(iconRegion);
        } else {
            // فال‌بک در صورت نبود تصویر
            Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.DARK_GRAY);
            pixmap.fill();
            pixmap.setColor(Color.WHITE);
            pixmap.drawRectangle(0, 0, 64, 64);
            Texture fallbackTex = new Texture(pixmap);
            pixmap.dispose();
            iconImage = new Image(fallbackTex);
        }
        iconImage.setSize(50, 50);

        // ===== برچسب =====
        Label collectionLabel = new Label("Collection", skin);
        collectionLabel.setFontScale(1.1f);
        collectionLabel.setColor(Color.GOLD);
        collectionLabel.setAlignment(Align.center);

        collectionGroup.add(iconImage).size(100, 110).row();
        collectionGroup.add(collectionLabel);

        // ===== کلیک روی گروه =====
        collectionGroup.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PamPlayer pamPlayer = new PamPlayer(textureBank, Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets"));
                game.setScreen(new CollectionView(game, users, currentUser, textureBank, pamPlayer));
            }
        });

        // ============================================================
        // ===== قرار دادن در پایین چپ (با استفاده از Table جداگانه) =====
        // ============================================================
        Table bottomLeftTable = new Table();
        bottomLeftTable.setFillParent(true);
        bottomLeftTable.bottom().left();
        bottomLeftTable.add(collectionGroup).padLeft(20).padBottom(20);

        // ===== اضافه کردن به Stage (نه به mainTable) =====
        stage.addActor(bottomLeftTable);
    }

    // ۲. نمایش مراحل یک فصل خاص
    private void showStagesList(Chapter chapter) {
        mainTable.clearChildren();

        Label titleLabel = new Label("CHAPTER: " + chapter.getName().toUpperCase(), skin);
        titleLabel.setFontScale(2.0f);
        titleLabel.setColor(Color.YELLOW);
        titleLabel.setAlignment(Align.center);
        mainTable.add(titleLabel).colspan(2).padBottom(30).row();

        for (int i = 0; i < chapter.getTotalStages(); i++) {
            Ap.Sut.model.stages.Stage st = chapter.getStage(i);
            String uniqueId = chapter.getName() + "_" + i;

            boolean isCompleted = currentUser.isStageCompleted(uniqueId);
            boolean isUnlocked = (i == 0) || currentUser.isStageCompleted(chapter.getName() + "_" + (i - 1));

            String buttonText = "Stage " + (i + 1);
            if (isCompleted) {
                buttonText += " (Done)";
            } else if (!isUnlocked) {
                buttonText += " [LOCKED]";
            }

            TextButton stageButton = new TextButton(buttonText, skin);
            stageButton.setDisabled(!isUnlocked);

            if (isUnlocked) {
                stageButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (st instanceof ConveyorBeltStage) {
                            // ========== شروع مستقیم بازی برای نوار کناری ==========
                            try {
                                Ap.Sut.model.game.Game gameModel = new Ap.Sut.model.game.Game(currentUser.getDifficultyLevel());
                                gameModel.setUser(currentUser);
                                gameModel.setChapter(chapter.getName());
                                gameModel.setAvailablePlants(new ArrayList<>());
                                st.setupGame(gameModel);
                                gameModel.startGame();

                                PamPlayer pamPlayer = new PamPlayer(textureBank, Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets"));
                                game.setScreen(new GamePlayView(game, gameModel, st, chapterManager, textureBank, pamPlayer));
                                System.out.println("🚀 Starting Conveyor Stage: " + uniqueId);
                            } catch (Exception e) {
                                System.err.println("❌ Failed to start Conveyor stage: " + e.getMessage());
                                e.printStackTrace();
                            }
                        } else {
                            // مراحل عادی: برو به انتخاب گیاه
                            game.setScreen(new PlantSelectionView(game, users, currentUser,
                                chapter, st, chapterManager, textureBank));
                            System.out.println("Opening Plant Selection for: " + uniqueId);
                        }
                    }
                });
            }
            mainTable.add(stageButton).width(220).height(55).pad(8);
            if ((i + 1) % 2 == 0) {
                mainTable.row();
            }
        }

        mainTable.row();

        TextButton backButton = new TextButton("BACK TO CHAPTERS", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showChaptersList();
            }
        });
        mainTable.add(backButton).colspan(2).width(200).height(45).padTop(25).row();
    }

    // ========== متدهای LibGDX ==========
    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.12f, 0.15f, 0.12f, 1f);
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
        // textureBank را اینجا dispose نکن
    }
}
