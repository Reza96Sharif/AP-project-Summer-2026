package Ap.Sut.view.menus;

import Ap.Sut.model.exception.ValidationException;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.Gender;
import Ap.Sut.model.user.SecurityQuestion;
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
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import pvz.libpvz.textures.TextureBank; // ✅ ایمپورت اضافه شد

import java.util.Map;

public class RegisterView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final TextureBank textureBank; // ✅ فیلد اضافه شد

    private Stage stage;
    private Skin skin;
    private Viewport viewport;

    private String tempUsername;
    private String tempPassword;
    private String tempNickname;
    private String tempEmail;
    private String tempGender;

    private TextField usernameField;
    private TextField passwordField;
    private TextField confirmPasswordField;
    private TextField nicknameField;
    private TextField emailField;
    private SelectBox<String> genderSelectBox;

    private SelectBox<SecurityQuestion> questionSelectBox;
    private TextField answerField;
    private TextField confirmAnswerField;

    private Label messageLabel;

    private Table step1Table;
    private Table step2Table;
    private Table cornerTable;

    // ✅ سازنده با TextureBank
    public RegisterView(Game game, Map<String, User> users, TextureBank textureBank) {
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
        messageLabel.setFontScale(1.2f);
        messageLabel.setAlignment(Align.center);

        createStep1Table();
        createStep2Table();
        createCornerTable();

        stage.addActor(step1Table);
        stage.addActor(step2Table);
        stage.addActor(cornerTable);

        step1Table.setVisible(true);
        step2Table.setVisible(false);
    }

    private void createStep1Table() {
        step1Table = new Table();
        step1Table.setFillParent(true);
        step1Table.center();

        usernameField = createStyledTextField();
        passwordField = createStyledTextField();
        confirmPasswordField = createStyledTextField();
        nicknameField = createStyledTextField();
        emailField = createStyledTextField();

        genderSelectBox = new SelectBox<>(skin);
        genderSelectBox.setItems("MALE", "FEMALE");
        genderSelectBox.setAlignment(Align.center);
        genderSelectBox.getList().setAlignment(Align.center);

        TextButton nextButton = new TextButton("NEXT (Security Question)", skin);
        nextButton.getLabel().setFontScale(2f);
        nextButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleStep1Validation();
            }
        });

        float labelPad = 8f;
        float fieldWidth = 320f;
        float fieldHeight = 42f;

        addFormField(step1Table, "Username:", usernameField, labelPad, fieldWidth, fieldHeight);
        addFormField(step1Table, "Password:", passwordField, labelPad, fieldWidth, fieldHeight);
        addFormField(step1Table, "Confirm Password:", confirmPasswordField, labelPad, fieldWidth, fieldHeight);
        addFormField(step1Table, "Nickname:", nicknameField, labelPad, fieldWidth, fieldHeight);
        addFormField(step1Table, "Email:", emailField, labelPad, fieldWidth, fieldHeight);

        Label genderLabel = new Label("Gender:", skin);
        genderLabel.setFontScale(1.4f);
        step1Table.add(genderLabel).right().uniformX().pad(labelPad);
        genderSelectBox.getList().getStyle().selection.setTopHeight(8);
        genderSelectBox.getList().getStyle().selection.setBottomHeight(8);
        step1Table.add(genderSelectBox).width(fieldWidth).height(fieldHeight).pad(labelPad).row();

        step1Table.add(messageLabel).colspan(2).center().padTop(10).padBottom(10).row();

        step1Table.add().right();
        step1Table.add(nextButton).width(325).height(100).padTop(15).right();
    }

    private void createStep2Table() {
        step2Table = new Table();
        step2Table.setFillParent(true);
        step2Table.center();

        questionSelectBox = new SelectBox<>(skin);
        questionSelectBox.setItems(SecurityQuestion.values());
        questionSelectBox.setAlignment(Align.center);
        questionSelectBox.getList().setAlignment(Align.center);

        answerField = createStyledTextField();
        confirmAnswerField = createStyledTextField();

        TextButton registerButton = new TextButton("REGISTER", skin);
        registerButton.getLabel().setFontScale(1.5f);
        registerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleStep2Register();
            }
        });

        Label titleLabel = new Label("Select Security Question:", skin);
        titleLabel.setFontScale(1.5f);

        step2Table.add(titleLabel).colspan(2).center().padBottom(15).row();
        step2Table.add(questionSelectBox).colspan(2).width(480).height(45).padBottom(20).row();

        addFormField(step2Table, "Answer:", answerField, 8f, 320f, 42f);
        addFormField(step2Table, "Confirm Answer:", confirmAnswerField, 8f, 320f, 42f);

        step2Table.add(registerButton).colspan(2).width(250).height(55).padTop(25);
    }

    private void createCornerTable() {
        cornerTable = new Table();
        cornerTable.setFillParent(true);
        cornerTable.bottom().right();

        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(1.4f);

        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (step2Table.isVisible()) {
                    step2Table.setVisible(false);
                    step1Table.setVisible(true);
                    messageLabel.setText("");
                } else {
                    // ✅ TextureBank را به StartMenuView پاس بده
                    game.setScreen(new StartMenuView(game, users, textureBank));
                }
            }
        });

        cornerTable.add(backButton).width(100).height(40).padRight(25).padBottom(25);
    }

    private TextField createStyledTextField() {
        TextField field = new TextField("", skin);
        field.setAlignment(Align.center);
        return field;
    }

    private void addFormField(Table table, String labelText, TextField field, float pad, float width, float height) {
        Label label = new Label(labelText, skin);
        label.setFontScale(1.4f);
        table.add(label).right().uniformX().pad(pad);
        table.add(field).width(width).height(height).pad(pad).row();
    }

    private void handleStep1Validation() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String confirm = confirmPasswordField.getText().trim();
        String nickname = nicknameField.getText().trim();
        String email = emailField.getText().trim();
        String gender = genderSelectBox.getSelected();

        try {
            ValidationUtil.validateUsername(username);
            ValidationUtil.validatePassword(password);
            ValidationUtil.validatePasswordMatch(password, confirm);
            ValidationUtil.validateNickname(nickname);
            ValidationUtil.validateEmail(email);
            ValidationUtil.validateGender(gender);

            if (users.containsKey(username)) {
                showError("Username '" + username + "' already exists.");
                return;
            }

            tempUsername = username;
            tempPassword = password;
            tempNickname = nickname;
            tempEmail = email;
            tempGender = gender;

            messageLabel.setText("");
            step1Table.setVisible(false);
            step2Table.setVisible(true);

        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("An error occurred: " + e.getMessage());
        }
    }

    private void handleStep2Register() {
        String answer = answerField.getText().trim();
        String confirmAnswer = confirmAnswerField.getText().trim();

        try {
            ValidationUtil.validateSecurityAnswer(answer, confirmAnswer);

            SecurityQuestion selectedQuestion = questionSelectBox.getSelected();
            String passwordHash = HashUtil.sha256(tempPassword);
            Gender userGender = Gender.fromString(tempGender);

            User newUser = new User(
                tempUsername,
                passwordHash,
                tempNickname,
                tempEmail,
                userGender,
                selectedQuestion,
                answer
            );

            users.put(tempUsername, newUser);
            DataSaver.saveUsers();

            System.out.println("✅ User registered successfully: " + tempUsername);

            // ✅ TextureBank را به LoginView پاس بده
            game.setScreen(new LoginView(game, users, textureBank));

        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Registration failed: " + e.getMessage());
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
