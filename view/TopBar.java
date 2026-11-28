package Ap.Sut.view;

import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import pvz.libpvz.textures.TextureBank;

public class TopBar {

    private Table topBar;
    private Label coinsLabel;
    private Label diamondsLabel;
    private User user;
    private Skin skin;
    private Stage stage;
    private TextureBank textureBank;

    public TopBar(User user, Skin skin, Stage stage, TextureBank textureBank) {
        this.user = user;
        this.skin = skin;
        this.stage = stage;
        this.textureBank = textureBank;
        buildTopBar();
    }

    private void buildTopBar() {
        topBar = new Table();
        topBar.setFillParent(true);
        topBar.top();

        // ===== دکمه سکه =====
        TextureRegionDrawable coinDrawable = new TextureRegionDrawable(
            textureBank.region("IMAGE_UI_GENERIC_BUTTONS_COIN_BUY_SELECTED")
        );
        ImageButton.ImageButtonStyle coinStyle = new ImageButton.ImageButtonStyle();
        coinStyle.up = coinDrawable;
        coinStyle.down = coinDrawable;
        coinStyle.over = coinDrawable;
        ImageButton coinButton = new ImageButton(coinStyle);
        coinButton.setSize(170, 50);

        coinsLabel = new Label(String.valueOf(user.getCoins()), skin);
        coinsLabel.setFontScale(1.6f);
        coinsLabel.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
        coinsLabel.setAlignment(Align.center);

        Stack coinStack = new Stack();
        coinStack.add(coinButton);
        coinStack.add(coinsLabel);
        coinStack.setSize(170, 50);
        coinStack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showAddResourceDialog("Coins", true);
            }
        });

        // ===== دکمه الماس =====
        TextureRegionDrawable diamondDrawable = new TextureRegionDrawable(
            textureBank.region("IMAGE_UI_GENERIC_BUTTONS_PREMIUM_SELECTED")
        );
        ImageButton.ImageButtonStyle diamondStyle = new ImageButton.ImageButtonStyle();
        diamondStyle.up = diamondDrawable;
        diamondStyle.down = diamondDrawable;
        diamondStyle.over = diamondDrawable;
        ImageButton diamondButton = new ImageButton(diamondStyle);
        diamondButton.setSize(170, 50);

        diamondsLabel = new Label(String.valueOf(user.getDiamonds()), skin);
        diamondsLabel.setFontScale(1.6f);
        diamondsLabel.setColor(com.badlogic.gdx.graphics.Color.CYAN);
        diamondsLabel.setAlignment(Align.center);

        Stack diamondStack = new Stack();
        diamondStack.add(diamondButton);
        diamondStack.add(diamondsLabel);
        diamondStack.setSize(170, 50);
        diamondStack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showAddResourceDialog("Diamonds", false);
            }
        });

        // ===== چیدمان راست‌چین =====
        Table rightTable = new Table();
        rightTable.add(coinStack).padRight(10);
        rightTable.add(diamondStack);

        // ===== مهم: padding بالایی را ۱۰ گذاشته‌ایم (در GamePlayView آن را زیاد می‌کنیم) =====
        topBar.add(rightTable).right().padTop(10).padRight(20);
    }

    // ===== دیالوگ چیت (بدون تغییر) =====
    private void showAddResourceDialog(String resourceName, boolean isCoins) {
        Dialog dialog = new Dialog("Add " + resourceName, skin, "dialog");
        dialog.setModal(true);

        Table content = dialog.getContentTable();
        content.pad(15);

        Label label = new Label("Enter amount to add:", skin);
        label.setFontScale(1.3f);
        content.add(label).padBottom(10).row();

        TextField amountField = new TextField("", skin);
        amountField.setAlignment(Align.center);
        content.add(amountField).width(200).padBottom(10).row();

        Table buttonTable = new Table();
        TextButton confirmBtn = new TextButton("Add", skin);
        TextButton cancelBtn = new TextButton("Cancel", skin);

        confirmBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                try {
                    int amount = Integer.parseInt(amountField.getText().trim());
                    if (amount > 0) {
                        if (isCoins) {
                            user.addCoins(amount);
                        } else {
                            user.addDiamonds(amount);
                        }
                        DataSaver.saveUsers();
                        updateLabels();
                        dialog.hide();
                    } else {
                        showTemporaryMessage("Please enter a positive number!");
                    }
                } catch (NumberFormatException e) {
                    showTemporaryMessage("Please enter a valid number!");
                }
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

    private void showTemporaryMessage(String msg) {
        System.out.println("⚠️ " + msg);
    }

    public void updateLabels() {
        coinsLabel.setText(String.valueOf(user.getCoins()));
        diamondsLabel.setText(String.valueOf(user.getDiamonds()));
    }

    public Table getTable() {
        return topBar;
    }

    public static TopBar createAndAdd(User user, Skin skin, Stage stage, TextureBank textureBank) {
        TopBar topBar = new TopBar(user, skin, stage, textureBank);
        stage.addActor(topBar.getTable());
        return topBar;
    }
}
