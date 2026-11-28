package Ap.Sut.view.menus;

import Ap.Sut.model.news.News;
import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.view.TopBar;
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
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import pvz.libpvz.textures.TextureBank;

import java.util.List;
import java.util.Map;

public class NewsMenuView implements Screen {

    private final Game game;
    private final Map<String, User> users;
    private final User currentUser;
    private final TextureBank textureBank;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private Table mainTable;
    private Table contentTable;
    private ScrollPane scrollPane;
    private TopBar topBar;
    private Label messageLabel;

    public NewsMenuView(Game game, Map<String, User> users, User currentUser, TextureBank textureBank) {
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

        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);
        topBar.getTable().toFront();

        mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.top();
        mainTable.padTop(65);

        Label title = new Label("📰 NEWS", skin);
        title.setFontScale(2.2f);
        title.setColor(Color.GOLD);
        mainTable.add(title).colspan(2).padBottom(10).row();

        messageLabel = new Label("", skin);
        messageLabel.setFontScale(1.1f);
        messageLabel.setColor(Color.GREEN);
        messageLabel.setAlignment(Align.center);
        mainTable.add(messageLabel).colspan(2).padBottom(5).row();

        // ===== دکمه‌های فیلتر =====
        Table filterTable = new Table();
        filterTable.defaults().pad(5);

        TextButton allBtn = new TextButton("All", skin);
        TextButton unreadBtn = new TextButton("Unread", skin);

        allBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buildNewsList(false);
            }
        });
        unreadBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buildNewsList(true);
            }
        });

        filterTable.add(allBtn).width(80).height(30);
        filterTable.add(unreadBtn).width(80).height(30);
        mainTable.add(filterTable).colspan(2).padBottom(10).row();

        // ===== محتوای اصلی (لیست اخبار) =====
        contentTable = new Table();
        contentTable.top();
        mainTable.add(contentTable).colspan(2).height(400).fillX().padBottom(10).row();

        // ===== دکمه برگشت =====
        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(1.4f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });
        mainTable.add(backButton).colspan(2).width(160).height(40).padTop(5);

        stage.addActor(mainTable);
        topBar.getTable().toFront();

        // نمایش همه اخبار به‌صورت پیش‌فرض
        buildNewsList(false);
    }

    private void buildNewsList(boolean onlyUnread) {
        contentTable.clearChildren();

        List<News> newsList = onlyUnread ? currentUser.getUnreadNews() : currentUser.getNewsList();

        if (newsList.isEmpty()) {
            Label emptyLabel = new Label(onlyUnread ? "No unread news!" : "No news yet!", skin);
            emptyLabel.setFontScale(1.5f);
            emptyLabel.setColor(Color.GRAY);
            contentTable.add(emptyLabel).padTop(40);
            return;
        }

        Table listTable = new Table();
        listTable.defaults().pad(5);

        for (News news : newsList) {
            Table card = createNewsCard(news);
            listTable.add(card).width(750).padBottom(10).row();
        }

        scrollPane = new ScrollPane(listTable, skin);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, true);

        contentTable.add(scrollPane).width(800).height(400).fillX();
    }

    private Table createNewsCard(News news) {
        Table card = new Table();
        card.setBackground(new TextureRegionDrawable(createCardBackground()));
        card.pad(12);
        card.defaults().pad(3).left();

        // ===== هدر: تاریخ + عنوان =====
        Table headerTable = new Table();
        headerTable.defaults().left();

        Label dateLabel = new Label(news.getFormattedDate(), skin);
        dateLabel.setFontScale(0.8f);
        dateLabel.setColor(Color.LIGHT_GRAY);
        headerTable.add(dateLabel).padRight(15);

        Label titleLabel = new Label(news.getTitle(), skin);
        titleLabel.setFontScale(1.4f);
        titleLabel.setColor(news.isRead() ? Color.WHITE : Color.GOLD);
        headerTable.add(titleLabel).expandX();

        // اگر خبر خوانده نشده، یک نقطه قرمز نشان بده
        if (!news.isRead()) {
            Label unreadDot = new Label("●", skin);
            unreadDot.setFontScale(1.5f);
            unreadDot.setColor(Color.RED);
            headerTable.add(unreadDot).padLeft(10);
        }

        card.add(headerTable).fillX().row();

        // ===== خط جداکننده =====
        Label separator = new Label("─────────────────────────────────────", skin);
        separator.setColor(Color.DARK_GRAY);
        card.add(separator).fillX().padBottom(5).row();

        // ===== متن خبر =====
        Label contentLabel = new Label(news.getContent(), skin);
        contentLabel.setFontScale(1.1f);
        contentLabel.setColor(Color.LIGHT_GRAY);
        contentLabel.setWrap(true);
        card.add(contentLabel).fillX().padBottom(5).row();

        // ===== دکمه Mark as Read (فقط برای خبرهای خوانده‌نشده) =====
        if (!news.isRead()) {
            TextButton markReadBtn = new TextButton("✓ Mark as Read", skin);
            markReadBtn.getLabel().setFontScale(0.8f);
            markReadBtn.setColor(Color.GREEN);
            markReadBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    currentUser.markNewsAsRead(news.getId());
                    DataSaver.saveUsers();
                    showMessage("Marked as read: " + news.getTitle());
                    buildNewsList(false);
                    topBar.updateLabels();
                }
            });
            card.add(markReadBtn).right().width(130).height(30);
        }

        return card;
    }

    private TextureRegionDrawable createCardBackground() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.18f, 0.18f, 0.22f, 0.92f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    private void showMessage(String msg) {
        messageLabel.setText(msg);
        messageLabel.setColor(msg.startsWith("❌") ? Color.RED : Color.GREEN);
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
    public void hide() { dispose(); }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
    }
}
