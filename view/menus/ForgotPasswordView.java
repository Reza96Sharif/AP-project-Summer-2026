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

import pvz.libpvz.textures.TextureBank;

import java.util.Map;

public class ForgotPasswordView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;

    private User targetUser;

    private TextField usernameField;
    private Label securityQuestionLabel;
    private TextField answerField;
    private TextField newPasswordField;
    private TextField confirmPasswordField;
    private Label messageLabel;

    private Table step1Table;
    private Table step2Table;

    // ========== سازنده با TextureBank ==========
    public ForgotPasswordView(Game game, Map<String, User> users, TextureBank textureBank) {
        this.game = game;
        this.users = users;
        this.textureBank = textureBank;
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        messageLabel = new Label("", skin);
        messageLabel.setColor(Color.RED);

        createStep1Table();
        createStep2Table();

        stage.addActor(step1Table);
        stage.addActor(step2Table);

        step1Table.setVisible(true);
        step2Table.setVisible(false);
    }

    private void createStep1Table() {
        step1Table = new Table();
        step1Table.setFillParent(true);

        usernameField = new TextField("", skin);
        usernameField.setAlignment(Align.center);

        TextButton checkUsernameButton = new TextButton("FIND USER", skin);
        checkUsernameButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleFindUser();
            }
        });

        Table table = new Table();
        table.setFillParent(true);

        TextButton backButton = new TextButton("BACK TO LOGIN", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new LoginView(game, users, textureBank));
            }
        });

        Label label5 = new Label("Enter your Username:", skin);

        step1Table.add(label5).right().padRight(10);
        usernameField.getStyle().font.getData().setScale(1.5f);
        step1Table.add(usernameField).width(300).height(60).row();
        step1Table.add(messageLabel).colspan(2).padTop(10).row();

        Table buttonTable = new Table();
        checkUsernameButton.getLabel().setFontScale(1.7f);
        buttonTable.add(checkUsernameButton).width(305).height(45).padLeft(200);
        table.bottom().right();
        table.add(backButton).width(150).height(40).padRight(25).padBottom(25);
        backButton.right().bottom();

        stage.addActor(table);
        step1Table.add(buttonTable).colspan(2).padTop(15);
    }

    private void createStep2Table() {
        step2Table = new Table();
        step2Table.setFillParent(true);

        securityQuestionLabel = new Label("", skin);
        securityQuestionLabel.setColor(Color.YELLOW);

        answerField = new TextField("", skin);
        newPasswordField = new TextField("", skin);
        confirmPasswordField = new TextField("", skin);

        TextButton resetPasswordButton = new TextButton("RESET PASSWORD", skin);
        resetPasswordButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleResetPassword();
            }
        });

        TextButton backButton = new TextButton("CANCEL", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new LoginView(game, users, textureBank));
            }
        });

        step2Table.add(new Label("Security Question:", skin)).right().padRight(10);
        step2Table.add(securityQuestionLabel).left().padBottom(10).row();

        Label label = new Label("Your Answer:", skin);
        label.setFontScale(1.5f);
        step2Table.add(label).right().padRight(10);
        answerField.setAlignment(Align.center);
        step2Table.add(answerField).width(300).height(40).row();

        Label label1 = new Label("New Password:", skin);
        label1.setFontScale(1.5f);
        step2Table.add(label1).right().padRight(10).padTop(10);
        newPasswordField.setAlignment(Align.center);
        step2Table.add(newPasswordField).width(300).height(40).padTop(10).row();

        Label label2 = new Label("Confirm Password:", skin);
        label2.setFontScale(1.5f);
        step2Table.add(label2).right().padRight(10).padTop(10);
        confirmPasswordField.setAlignment(Align.center);
        step2Table.add(confirmPasswordField).width(300).height(40).padTop(10).row();

        Table buttonTable = new Table();
        buttonTable.add(resetPasswordButton).width(180).height(45).padRight(10);
        buttonTable.add(backButton).width(100).height(45);
        step2Table.add(buttonTable).colspan(2).padTop(20);
    }

    private void handleFindUser() {
        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            showError("Please enter a username.");
            return;
        }

        if (users == null || !users.containsKey(username)) {
            showError("Username '" + username + "' not found!");
            return;
        }

        targetUser = users.get(username);

        if (targetUser.getSecurityQuestion() != null) {
            securityQuestionLabel.setText(targetUser.getSecurityQuestion().getQuestionText());
        } else {
            securityQuestionLabel.setText("No security question set.");
        }

        messageLabel.setText("");
        step1Table.setVisible(false);
        step2Table.setVisible(true);
        step2Table.add(messageLabel).colspan(2).padTop(10).row();
    }

    private void handleResetPassword() {
        String answer = answerField.getText().trim();
        String newPassword = newPasswordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();

        try {
            if (!targetUser.getSecurityAnswer().equalsIgnoreCase(answer)) {
                showError("Incorrect answer to the security question!");
                return;
            }

            ValidationUtil.validatePassword(newPassword);
            ValidationUtil.validatePasswordMatch(newPassword, confirmPassword);

            String newPasswordHash = HashUtil.sha256(newPassword);
            targetUser.setPasswordHash(newPasswordHash);
            DataSaver.saveUsers();

            System.out.println("✅ Password reset successfully for: " + targetUser.getUsername());
            game.setScreen(new LoginView(game, users, textureBank));

        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Failed to reset password: " + e.getMessage());
        }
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
