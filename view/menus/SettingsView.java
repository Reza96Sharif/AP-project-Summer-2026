package Ap.Sut.view.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataSaver;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.textures.TextureBank;

import java.util.Map;

public class SettingsView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private Label messageLabel;

    // اجزای UI
    private Label speedLabel;
    private CheckBox gridCheckBox;
    private CheckBox debugCheckBox;
    private Label difficultyLabel;

    public SettingsView(Game game, Map<String, User> users, User currentUser, TextureBank textureBank) {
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

        Table root = new Table();
        root.setFillParent(true);
        root.center();

        // عنوان
        Label title = new Label("⚙ SETTINGS", skin);
        title.setFontScale(2.8f);
        title.setColor(Color.GOLD);
        root.add(title).colspan(2).padBottom(30).row();

        // ===== سرعت بازی (۱ تا ۳) =====
        Table speedTable = new Table();
        Label speedTitle = new Label("Game Speed:", skin);
        speedTitle.setFontScale(1.6f);

        speedLabel = new Label(String.valueOf(currentUser.getGameSpeed()), skin);
        speedLabel.setFontScale(2f);
        speedLabel.setColor(Color.CYAN);

        TextButton speedMinus = new TextButton("-", skin);
        TextButton speedPlus = new TextButton("+", skin);
        speedMinus.getLabel().setFontScale(2f);
        speedPlus.getLabel().setFontScale(2f);

        speedMinus.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int newSpeed = Math.max(1, currentUser.getGameSpeed() - 1);
                currentUser.setGameSpeed(newSpeed);
                speedLabel.setText(String.valueOf(newSpeed));
                DataSaver.saveUsers();
                showMessage("Speed set to " + newSpeed);
            }
        });

        speedPlus.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int newSpeed = Math.min(3, currentUser.getGameSpeed() + 1);
                currentUser.setGameSpeed(newSpeed);
                speedLabel.setText(String.valueOf(newSpeed));
                DataSaver.saveUsers();
                showMessage("Speed set to " + newSpeed);
            }
        });

        speedTable.add(speedTitle).padRight(20);
        speedTable.add(speedMinus).width(60).height(60).padRight(10);
        speedTable.add(speedLabel).padRight(10);
        speedTable.add(speedPlus).width(60).height(60);

        root.add(speedTable).colspan(2).padBottom(20).row();

        // ===== نمایش شبکه‌بندی =====
        gridCheckBox = new CheckBox(" Show Grid", skin);
        gridCheckBox.getLabel().setFontScale(1.6f);
        gridCheckBox.setChecked(currentUser.isShowGrid());
        gridCheckBox.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentUser.setShowGrid(gridCheckBox.isChecked());
                DataSaver.saveUsers();
                showMessage("Grid " + (gridCheckBox.isChecked() ? "enabled" : "disabled"));
            }
        });
        root.add(gridCheckBox).colspan(2).padBottom(15).row();

        // ===== حالت دیباگ =====
        debugCheckBox = new CheckBox(" Debug Mode", skin);
        debugCheckBox.getLabel().setFontScale(1.6f);
        debugCheckBox.setChecked(currentUser.isDebugMode());
        debugCheckBox.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentUser.setDebugMode(debugCheckBox.isChecked());
                DataSaver.saveUsers();
                showMessage("Debug " + (debugCheckBox.isChecked() ? "ON" : "OFF"));
            }
        });
        root.add(debugCheckBox).colspan(2).padBottom(30).row();

        // ===== تغییر سختی (۱ تا ۵) =====
        Table diffTable = new Table();
        Label diffTitle = new Label("Difficulty:", skin);
        diffTitle.setFontScale(1.6f);

        difficultyLabel = new Label(String.valueOf(currentUser.getDifficultyLevel()), skin);
        difficultyLabel.setFontScale(2f);
        difficultyLabel.setColor(Color.ORANGE);

        TextButton diffMinus = new TextButton("-", skin);
        TextButton diffPlus = new TextButton("+", skin);
        diffMinus.getLabel().setFontScale(2f);
        diffPlus.getLabel().setFontScale(2f);

        diffMinus.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int newDiff = Math.max(1, currentUser.getDifficultyLevel() - 1);
                currentUser.setDifficultyLevel(newDiff);
                difficultyLabel.setText(String.valueOf(newDiff));
                DataSaver.saveUsers();
                showMessage("Difficulty set to " + newDiff);
            }
        });

        diffPlus.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int newDiff = Math.min(5, currentUser.getDifficultyLevel() + 1);
                currentUser.setDifficultyLevel(newDiff);
                difficultyLabel.setText(String.valueOf(newDiff));
                DataSaver.saveUsers();
                showMessage("Difficulty set to " + newDiff);
            }
        });

        diffTable.add(diffTitle).padRight(20);
        diffTable.add(diffMinus).width(60).height(60).padRight(10);
        diffTable.add(difficultyLabel).padRight(10);
        diffTable.add(diffPlus).width(60).height(60);

        root.add(diffTable).colspan(2).padBottom(30).row();

        // ===== پیام =====
        messageLabel = new Label("", skin);
        messageLabel.setFontScale(1.4f);
        messageLabel.setColor(Color.GREEN);
        root.add(messageLabel).colspan(2).padBottom(20).row();

        // ===== دکمه برگشت =====
        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(1.8f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });
        root.add(backButton).colspan(2).width(250).height(60);

        stage.addActor(root);
    }

    private void showMessage(String msg) {
        messageLabel.setText(msg);
        messageLabel.setColor(Color.LIME);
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
    public void hide() { dispose(); }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
    }
}
