package Ap.Sut.view.menus;

import Ap.Sut.model.user.User;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.textures.TextureBank;

import java.util.HashMap;
import java.util.Map;

public class StartMenuView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;

    // ========== سازنده با TextureBank ==========
    public StartMenuView(Game game, Map<String, User> users, TextureBank textureBank) {
        this.game = game;
        this.users = (users != null) ? users : new HashMap<>();
        this.textureBank = textureBank;
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // بارگذاری بافت‌ها (با TextureBank دریافتی)
        textureBank.loadSync("IMAGE_UI_MAINMENU_PVZ2_LOGO_HORIZONTAL");
        textureBank.loadSync("IMAGE_UI_CALENDAR_CALENDAR_CARD_7DAY_FOODFIGHT");

        createStartMenuUI();
    }

    private void createStartMenuUI() {
        Table table = new Table();
        table.setFillParent(true);

        TextureRegion bgRegion = textureBank.region("IMAGE_UI_CALENDAR_CALENDAR_CARD_7DAY_FOODFIGHT");
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        if (bgRegion != null) {
            mainTable.setBackground(new TextureRegionDrawable(bgRegion));
        }

        TextureRegion logoRegion = textureBank.region("IMAGE_UI_MAINMENU_PVZ2_LOGO_HORIZONTAL");
        if (logoRegion != null) {
            Image logoImage = new Image(new TextureRegionDrawable(logoRegion));
            table.add(logoImage).padBottom(30).row();
        }

        TextButton registerButton = new TextButton("REGISTER", skin);
        TextButton loginButton = new TextButton("LOGIN", skin);
        TextButton exitButton = new TextButton("EXIT", skin);

        exitButton.getLabel().setFontScale(2f);
        loginButton.getLabel().setFontScale(2f);
        registerButton.getLabel().setFontScale(2f);

        registerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new RegisterView(game, users, textureBank));
            }
        });

        loginButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new LoginView(game, users, textureBank));
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Table buttonTable = new Table();
        buttonTable.add(registerButton).width(200).height(60).pad(16).row();
        buttonTable.add(loginButton).width(200).height(60).pad(16).row();
        buttonTable.add(exitButton).width(200).height(60).pad(16).row();

        table.add(buttonTable);
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);
        textureBank.update();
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
        // textureBank را اینجا dispose نکن (مالک آن Main است)
    }
}
