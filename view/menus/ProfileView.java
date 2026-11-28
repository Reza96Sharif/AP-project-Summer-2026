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
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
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

import pvz.libpvz.textures.TextureBank; // ✅ اضافه شد

import java.util.Map;

public class ProfileView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank; // ✅ اضافه شد

    private Stage stage;
    private Skin skin;
    private Viewport viewport;

    private Label usernameLabel;
    private Label nicknameLabel;
    private Label emailLabel;
    private Label coinsLabel;
    private Label gemsLabel;
    private Label gamesPlayedLabel;
    private Label stagesCompletedLabel;
    private Label maxMewoPointLabel;
    private Label messageLabel;

    private TextField newUsernameField;
    private TextField newNicknameField;
    private TextField newEmailField;

    // ✅ سازنده با TextureBank
    public ProfileView(Game game, Map<String, User> users, User currentUser, TextureBank textureBank) {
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

        // ✅ دیگر اینجا TextureBank نمی‌سازیم – از نمونه‌ی دریافتی استفاده می‌کنیم

        createProfileUI();
    }

    private void createProfileUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();

        Label titleLabel = new Label("USER PROFILE", skin);
        titleLabel.setFontScale(2.8f);
        titleLabel.setColor(Color.GOLD);

        messageLabel = new Label("", skin);
        messageLabel.setFontScale(1.6f);
        messageLabel.setAlignment(Align.center);

        Table infoCard = new Table(skin);
        infoCard.setBackground("window");
        infoCard.pad(20);
        infoCard.defaults().pad(8).left();

        Label statsTitle = new Label("STATISTICS", skin);
        statsTitle.setFontScale(2.0f);
        statsTitle.setColor(Color.CYAN);

        usernameLabel = createScaledLabel("Username: " + currentUser.getUsername(), 1.6f);
        nicknameLabel = createScaledLabel("Nickname: " + currentUser.getNickname(), 1.6f);
        emailLabel = createScaledLabel("Email: " + currentUser.getEmail(), 1.6f);
        coinsLabel = createScaledLabel("Coins: " + currentUser.getCoins(), 1.6f);
        gemsLabel = createScaledLabel("Diamonds: " + currentUser.getDiamonds(), 1.6f);
        gamesPlayedLabel = createScaledLabel("Games Played: " + currentUser.getTotalGamesPlayed(), 1.6f);
        stagesCompletedLabel = createScaledLabel("Stages Completed: " + currentUser.getStagesCompleted(), 1.6f);
        maxMewoPointLabel = createScaledLabel("Max Mewo Points: " + currentUser.getMaxMewoPoint(), 1.6f);

        coinsLabel.setColor(Color.YELLOW);
        gemsLabel.setColor(Color.SKY);
        maxMewoPointLabel.setColor(Color.GREEN);

        infoCard.add(statsTitle).colspan(2).padBottom(15).center().row();
        infoCard.add(usernameLabel).row();
        infoCard.add(nicknameLabel).row();
        infoCard.add(emailLabel).row();
        infoCard.add(coinsLabel).row();
        infoCard.add(gemsLabel).row();
        infoCard.add(gamesPlayedLabel).row();
        infoCard.add(stagesCompletedLabel).row();
        infoCard.add(maxMewoPointLabel).row();

        Table editCard = new Table(skin);
        editCard.setBackground("window");
        editCard.pad(20);
        editCard.defaults().pad(8);

        Label editTitle = new Label("EDIT PROFILE", skin);
        editTitle.setFontScale(2.0f);
        editTitle.setColor(Color.ORANGE);

        newUsernameField = createStyledTextField("New Username");
        newNicknameField = createStyledTextField("New Nickname");
        newEmailField = createStyledTextField("New Email");

        TextButton changeUsernameBtn = createScaledButton("Save", 1.4f);
        TextButton changeNicknameBtn = createScaledButton("Save", 1.4f);
        TextButton changeEmailBtn = createScaledButton("Save", 1.4f);
        TextButton openPasswordDialogBtn = createScaledButton("Change Password...", 1.5f);

        changeUsernameBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleChangeUsername();
            }
        });

        changeNicknameBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleChangeNickname();
            }
        });

        changeEmailBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleChangeEmail();
            }
        });

        openPasswordDialogBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showChangePasswordDialog();
            }
        });

        editCard.add(editTitle).colspan(2).padBottom(15).center().row();

        editCard.add(newUsernameField).width(250).height(48);
        editCard.add(changeUsernameBtn).width(110).height(48).row();

        editCard.add(newNicknameField).width(250).height(48);
        editCard.add(changeNicknameBtn).width(110).height(48).row();

        editCard.add(newEmailField).width(250).height(48);
        editCard.add(changeEmailBtn).width(110).height(48).row();

        editCard.add(openPasswordDialogBtn).colspan(2).width(370).height(50).padTop(15).row();

        // ✅ دکمه برگشت با TextureBank به MainMenuView
        TextButton backButton = createScaledButton("BACK TO MAIN MENU", 1.8f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });

        rootTable.add(titleLabel).colspan(2).padBottom(20).row();
        rootTable.add(infoCard).fillY().top().padRight(25).width(450);
        rootTable.add(editCard).fillY().top().width(450).row();
        rootTable.add(messageLabel).colspan(2).padTop(15).padBottom(15).row();
        rootTable.add(backButton).colspan(2).width(340).height(60);

        stage.addActor(rootTable);
    }

    private void showChangePasswordDialog() {
        Dialog dialog = new Dialog("", skin, "dialog");

        Label dialogTitle = new Label("CHANGE PASSWORD", skin);
        dialogTitle.setFontScale(1.8f);
        dialogTitle.setColor(Color.GOLD);

        TextField oldPassField = new TextField("", skin);
        oldPassField.setMessageText("Old Password");
        oldPassField.setPasswordMode(true);
        oldPassField.setPasswordCharacter('*');
        oldPassField.setAlignment(Align.center);

        TextField newPassField = new TextField("", skin);
        newPassField.setMessageText("New Password");
        newPassField.setPasswordMode(true);
        newPassField.setPasswordCharacter('*');
        newPassField.setAlignment(Align.center);

        Label dialogErrorLabel = new Label("", skin);
        dialogErrorLabel.setColor(Color.RED);
        dialogErrorLabel.setFontScale(1.2f);
        dialogErrorLabel.setAlignment(Align.center);

        Table content = dialog.getContentTable();
        content.pad(25);
        content.add(dialogTitle).padBottom(20).row();
        content.add(oldPassField).width(280).height(48).padBottom(12).row();
        content.add(newPassField).width(280).height(48).padBottom(10).row();
        content.add(dialogErrorLabel).padTop(5).row();

        TextButton confirmBtn = createScaledButton("Confirm", 1.3f);
        TextButton cancelBtn = createScaledButton("Cancel", 1.3f);

        confirmBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String oldPass = oldPassField.getText().trim();
                String newPass = newPassField.getText().trim();

                try {
                    String oldPassHash = HashUtil.sha256(oldPass);
                    if (!currentUser.getPasswordHash().equals(oldPassHash)) {
                        dialogErrorLabel.setText("Old password is incorrect!");
                        return;
                    }

                    ValidationUtil.validatePassword(newPass);
                    currentUser.setPasswordHash(HashUtil.sha256(newPass));
                    DataSaver.saveUsers();

                    dialog.hide();
                    showSuccess("Password changed successfully!");
                } catch (ValidationException e) {
                    dialogErrorLabel.setText(e.getMessage());
                } catch (Exception e) {
                    dialogErrorLabel.setText("Error: " + e.getMessage());
                }
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialog.hide();
            }
        });

        dialog.getButtonTable().pad(15);
        dialog.getButtonTable().add(confirmBtn).width(130).height(48).padRight(12);
        dialog.getButtonTable().add(cancelBtn).width(130).height(48);

        dialog.show(stage);
    }

    private Label createScaledLabel(String text, float scale) {
        Label label = new Label(text, skin);
        label.setFontScale(scale);
        return label;
    }

    private TextButton createScaledButton(String text, float scale) {
        TextButton button = new TextButton(text, skin);
        button.getLabel().setFontScale(scale);
        return button;
    }

    private TextField createStyledTextField(String placeholder) {
        TextField field = new TextField("", skin);
        field.setMessageText(placeholder);
        field.setAlignment(Align.center);
        return field;
    }

    private void handleChangeUsername() {
        String newUsername = newUsernameField.getText().trim();
        try {
            ValidationUtil.validateUsername(newUsername);
            if (users.containsKey(newUsername)) {
                showError("Username '" + newUsername + "' is already taken!");
                return;
            }

            users.remove(currentUser.getUsername());
            currentUser.setUsername(newUsername);
            users.put(newUsername, currentUser);
            DataSaver.saveUsers();

            usernameLabel.setText("Username: " + currentUser.getUsername());
            newUsernameField.setText("");
            showSuccess("Username changed successfully!");
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void handleChangeNickname() {
        String newNickname = newNicknameField.getText().trim();
        try {
            ValidationUtil.validateNickname(newNickname);
            currentUser.setNickname(newNickname);
            DataSaver.saveUsers();

            nicknameLabel.setText("Nickname: " + currentUser.getNickname());
            newNicknameField.setText("");
            showSuccess("Nickname changed successfully!");
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void handleChangeEmail() {
        String newEmail = newEmailField.getText().trim();
        try {
            ValidationUtil.validateEmail(newEmail);
            currentUser.setEmail(newEmail);
            DataSaver.saveUsers();

            emailLabel.setText("Email: " + currentUser.getEmail());
            newEmailField.setText("");
            showSuccess("Email changed successfully!");
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        messageLabel.setColor(Color.RED);
        messageLabel.setText("ERROR: " + msg);
    }

    private void showSuccess(String msg) {
        messageLabel.setColor(Color.GREEN);
        messageLabel.setText("SUCCESS: " + msg);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.08f, 0.09f, 0.12f, 1f);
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
        // ✅ دیگر textureBank را اینجا dispose نمی‌کنیم چون مالک آن کلاس Main است
    }
}
