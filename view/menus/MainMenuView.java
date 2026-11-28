package Ap.Sut.view.menus;

import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;

import Ap.Sut.view.TopBar;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank; // ✅ اضافه شد

import java.util.Map;

public class MainMenuView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank; // ✅ اضافه شد
    private TopBar topBar;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;

    // ✅ سازنده با TextureBank
    public MainMenuView(Game game, Map<String, User> users, User currentUser, TextureBank textureBank) {
        this.game = game;
        this.users = users;
        this.currentUser = currentUser;
        this.textureBank = textureBank;
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // ===== TopBar جدید (جایگزین نوار قدیمی) =====
        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);

        // ===== جدول اصلی مرکز صفحه =====
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.center();

        Label welcomeLabel = new Label("Welcome Back, " + currentUser.getNickname() + "!", skin);
        welcomeLabel.setFontScale(2.5f);
        welcomeLabel.setColor(Color.GOLD);
        welcomeLabel.setAlignment(Align.center);

        TextButton playButton = new TextButton("ADVENTURE (PLAY)", skin);
        TextButton profileButton = new TextButton("PROFILE", skin);
        TextButton shopButton = new TextButton("SHOP", skin);
        TextButton greenhouseButton = new TextButton("GREENHOUSE", skin);
        int unreadCount = currentUser.getUnreadNewsCount();
        String newsButtonText = unreadCount > 0 ? "NEWS 🔴 (" + unreadCount + ")" : "NEWS";
        TextButton newsButton = new TextButton("NEWS", skin);
        TextButton settingsButton = new TextButton("SETTINGS", skin);
        TextButton logoutButton = new TextButton("LOGOUT", skin);

        playButton.getLabel().setFontScale(1.3f);
        profileButton.getLabel().setFontScale(1.1f);
        shopButton.getLabel().setFontScale(1.1f);

        // ========== اکشن دکمه‌ها ==========
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new AdventureMenuView(game, users, currentUser, textureBank));
            }
        });

        profileButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new ProfileView(game, users, currentUser, textureBank));
            }
        });

        shopButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new ShopView(game, users, currentUser, textureBank));
            }
        });
        newsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new NewsMenuView(game, users, currentUser, textureBank));
            }
        });
        TextButton leaderboardButton = new TextButton("LEADERBOARD", skin);
        leaderboardButton.getLabel().setFontScale(1.1f);
        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new LeaderboardView(game, currentUser, textureBank));
            }
        });
        greenhouseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Greenhouse coming soon!");
            }
        });

        newsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("News coming soon!");
            }
        });

        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsView(game, users, currentUser, textureBank));
            }
        });

        logoutButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentUser.setLoggedIn(false);
                currentUser.setStayLoggedIn(false);
                DataSaver.saveUsers();
                game.setScreen(new LoginView(game, users, textureBank));
            }
        });
        greenhouseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                PamPlayer pamPlayer = new PamPlayer(textureBank, Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets"));
                game.setScreen(new GreenhouseView(game, users, currentUser, textureBank, pamPlayer));
            }
        });
        // ===== چیدمان عناصر =====
        mainTable.add(welcomeLabel).colspan(2).padBottom(30).row();
        mainTable.add(playButton).width(450).height(55).colspan(2).padBottom(15).row();
        mainTable.add(profileButton).width(220).height(50).padRight(10).padBottom(10);
        mainTable.add(shopButton).width(220).height(50).padBottom(10).row();
        mainTable.add(greenhouseButton).width(220).height(50).padRight(10).padBottom(10);
        mainTable.add(newsButton).width(220).height(50).padBottom(10).row();
        mainTable.add(settingsButton).width(220).height(50).padRight(10).padBottom(10);
        mainTable.add(leaderboardButton).width(220).height(50).padBottom(10).row(); // ← اینجا

        mainTable.add(logoutButton).width(220).height(50).padBottom(10).row();

        // ===== دکمه خروج (گوشه پایین راست) =====
        Table cornerTable = new Table();
        cornerTable.setFillParent(true);
        cornerTable.bottom().right();

        TextButton exitButton = new TextButton("EXIT GAME", skin);
        exitButton.getLabel().setFontScale(1.1f);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                DataSaver.saveAll();
                Gdx.app.exit();
            }
        });
        cornerTable.add(exitButton).width(150).height(45).padRight(20).padBottom(20);

        // ===== اضافه کردن به Stage =====
        stage.addActor(mainTable);
        stage.addActor(cornerTable);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.12f, 0.16f, 1f);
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
