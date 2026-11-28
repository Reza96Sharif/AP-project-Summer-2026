package Ap.Sut.view.menus;

import Ap.Sut.model.exception.ValidationException;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.model.util.HashUtil;
import Ap.Sut.model.util.ValidationUtil;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import pvz.libpvz.textures.TextureBank;

import java.util.HashMap;
import java.util.Map;

public class LoginView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;

    private TextField usernameField;
    private TextField passwordField;
    private CheckBox stayLoggedInCheckBox;
    private Label messageLabel;

    // ========== سازنده با TextureBank ==========
    public LoginView(Game game, Map<String, User> users, TextureBank textureBank) {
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

        createLoginUI();
    }

    private void createLoginUI() {
        Table table = new Table();
        table.setFillParent(true);

        usernameField = new TextField("", skin);
        passwordField = new TextField("", skin);

        // استفاده از TextureBank دریافتی (نه نمونه‌سازی جدید)
        TextureRegionDrawable checkboxOnDrawable = new TextureRegionDrawable(textureBank.region("IMAGE_UI_PERKS_CHECKBOX_ENABLED"));
        TextureRegionDrawable checkboxOffDrawable = new TextureRegionDrawable(textureBank.region("IMAGE_UI_PERKS_CHECKBOX_DISABLED"));

        checkboxOnDrawable.setMinSize(40, 40);
        checkboxOffDrawable.setMinSize(40, 40);

        CheckBox.CheckBoxStyle customCheckBoxStyle = new CheckBox.CheckBoxStyle();
        customCheckBoxStyle.checkboxOn = checkboxOnDrawable;
        customCheckBoxStyle.checkboxOff = checkboxOffDrawable;
        customCheckBoxStyle.font = skin.get(Label.LabelStyle.class).font;
        customCheckBoxStyle.fontColor = Color.WHITE;

        stayLoggedInCheckBox = new CheckBox("  Stay Logged In", customCheckBoxStyle);
        stayLoggedInCheckBox.getLabel().setFontScale(1.5f);

        messageLabel = new Label("", skin);
        messageLabel.setColor(Color.RED);

        TextButton loginButton = new TextButton("LOGIN", skin);
        loginButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (handleLogin()) {
                    game.setScreen(new MainMenuView(game, users, users.get(usernameField.getText().trim()), textureBank));
                }
            }
        });

        TextButton forgotPasswordButton = new TextButton("Forgot Password?", skin);
        forgotPasswordButton.getLabel().setFontScale(1.5f);
        forgotPasswordButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new ForgotPasswordView(game, users, textureBank));
            }
        });

        TextButton backButton = new TextButton("BACK", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new StartMenuView(game, users, textureBank));
            }
        });

        Label label = new Label("Username:", skin);
        label.setFontScale(2f);
        table.add(label).right().padRight(10);
        usernameField.getStyle().font.getData().setScale(2f);
        usernameField.setAlignment(Align.center);
        table.add(usernameField).width(300).height(60).row();

        Label label1 = new Label("Password:", skin);
        label1.setFontScale(2f);
        table.add(label1).right().padRight(10).padTop(10);
        passwordField.getStyle().font.getData().setScale(2f);
        passwordField.setAlignment(Align.center);
        table.add(passwordField).width(300).height(60).padTop(10).row();

        table.add(stayLoggedInCheckBox).center().colspan(2).padTop(15).row();
        table.add(messageLabel).colspan(2).padTop(10).row();

        backButton.getLabel().setFontScale(1.5f);
        loginButton.getLabel().setFontScale(1.5f);

        Table buttonTable = new Table();
        buttonTable.add(loginButton).width(120).height(45).padRight(10);
        buttonTable.add(forgotPasswordButton).width(200).height(45).padRight(10);
        buttonTable.add(backButton).width(100).height(45);

        table.add(buttonTable).colspan(2).padTop(20);
        stage.addActor(table);
    }

    private boolean handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (!users.containsKey(username)) {
            showError("Username not found!");
            return false;
        }

        User loggedInUser = users.get(username);
        String inputPasswordHash = HashUtil.sha256(password);

        if (!loggedInUser.getPasswordHash().equals(inputPasswordHash)) {
            showError("Incorrect password!");
            return false;
        }

        boolean isStayLogged = stayLoggedInCheckBox.isChecked();

        if (isStayLogged) {
            for (User u : users.values()) {
                u.setStayLoggedIn(false);
            }
        }

        loggedInUser.setStayLoggedIn(isStayLogged);
        loggedInUser.setLoggedIn(true);
        DataSaver.saveUsers();

        System.out.println("Login successful for: " + loggedInUser.getUsername());
        return true;
    }

    private void showError(String message) {
        messageLabel.setColor(Color.RED);
        messageLabel.setText("ERROR: " + message);
    }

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
        // textureBank را اینجا dispose نکن
    }
}
