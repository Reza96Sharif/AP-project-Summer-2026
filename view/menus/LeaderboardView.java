package Ap.Sut.view.menus;

import Ap.Sut.model.repository.DataLoader;
import Ap.Sut.model.user.User;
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

import java.util.*;
import java.util.List;

public class LeaderboardView implements Screen {

    private final Game game;
    private final User currentUser;
    private final TextureBank textureBank;
    private final Map<String, User> users;

    private Stage stage;
    private Skin skin;
    private Viewport viewport;
    private Table mainTable;
    private Table contentTable;
    private ScrollPane scrollPane;
    private TopBar topBar;

    // ===== برای مرتب‌سازی =====
    private enum SortField {
        USERNAME, LAST_STAGE, MINIGAMES, DAILY_QUESTS, NON_DAILY_QUESTS, MAX_MEWO
    }
    private SortField currentSortField = SortField.USERNAME;
    private boolean isAscending = true;

    public LeaderboardView(Game game, User currentUser, TextureBank textureBank) {
        this.game = game;
        this.currentUser = currentUser;
        this.textureBank = textureBank;
        this.users = DataLoader.getUsers(); // گرفتن همه کاربران
    }

    @Override
    public void show() {
        viewport = new FitViewport(1280, 720);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // ===== TopBar =====
        topBar = TopBar.createAndAdd(currentUser, skin, stage, textureBank);
        topBar.getTable().toFront();

        // ===== جدول اصلی =====
        mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.top();
        mainTable.padTop(70);

        Label title = new Label("🏆 LEADERBOARD", skin);
        title.setFontScale(2.8f);
        title.setColor(Color.GOLD);
        mainTable.add(title).colspan(6).padBottom(20).row();

        // ===== محتوای جدول =====
        contentTable = new Table();
        contentTable.top();
        mainTable.add(contentTable).colspan(6).fillX().expand().padBottom(10).row();

        // ===== دکمه برگشت =====
        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(1.8f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuView(game, users, currentUser, textureBank));
            }
        });
        mainTable.add(backButton).colspan(6).width(200).height(50).padTop(5);

        stage.addActor(mainTable);
        topBar.getTable().toFront();

        buildLeaderboard();
    }

    // ============================================================
    // ساخت جدول
    // ============================================================
    private void buildLeaderboard() {
        contentTable.clearChildren();

        // ===== گرفتن لیست کاربران =====
        List<User> userList = new ArrayList<>(users.values());

        // ===== مرتب‌سازی =====
        sortUsers(userList);

        // ===== ساخت هدر (عنوان ستون‌ها) =====
        Table headerTable = new Table();
        headerTable.defaults().pad(5).padLeft(10).padRight(10);
        headerTable.setBackground(new TextureRegionDrawable(createSolidColorTexture(0.2f, 0.2f, 0.3f, 0.9f)));

        addSortableHeader(headerTable, "Username", SortField.USERNAME);
        addSortableHeader(headerTable, "Last Stage", SortField.LAST_STAGE);
        addSortableHeader(headerTable, "MiniGames", SortField.MINIGAMES);
        addSortableHeader(headerTable, "Daily", SortField.DAILY_QUESTS);
        addSortableHeader(headerTable, "Non-Daily", SortField.NON_DAILY_QUESTS);
        addSortableHeader(headerTable, "Max Mewo", SortField.MAX_MEWO);

        contentTable.add(headerTable).fillX().row();

        // ===== خط جداکننده =====
        Label separator = new Label("───────────────────────────────────────────────────────────", skin);
        separator.setColor(Color.DARK_GRAY);
        contentTable.add(separator).colspan(6).padBottom(4).row();

        // ===== ساخت ردیف‌های داده =====
        Table dataTable = new Table();
        dataTable.defaults().pad(4).padLeft(10).padRight(10);

        for (User user : userList) {
            Table row = new Table();
            row.defaults().pad(3);
            row.setBackground(new TextureRegionDrawable(createSolidColorTexture(0.15f, 0.15f, 0.2f, 0.8f)));

            // نام کاربری (کاربر فعلی با رنگ طلایی)
            Label usernameLabel = new Label(user.getUsername(), skin);
            usernameLabel.setFontScale(1.2f);
            usernameLabel.setColor(user.equals(currentUser) ? Color.GOLD : Color.WHITE);
            row.add(usernameLabel).width(140).left();

            // آخرین مرحله
            String lastStage = getLastCompletedStage(user);
            Label stageLabel = new Label(lastStage, skin);
            stageLabel.setFontScale(1.1f);
            stageLabel.setColor(Color.LIGHT_GRAY);
            row.add(stageLabel).width(160).left();

            // تعداد مینی‌گیم‌ها
            int minigames = user.getCompletedMiniGames().size();
            Label miniLabel = new Label(String.valueOf(minigames), skin);
            miniLabel.setFontScale(1.1f);
            miniLabel.setColor(Color.CYAN);
            row.add(miniLabel).width(80).center();

            // کوئست‌های روزانه
            int dailyQuests = countDailyQuests(user);
            Label dailyLabel = new Label(String.valueOf(dailyQuests), skin);
            dailyLabel.setFontScale(1.1f);
            dailyLabel.setColor(Color.GREEN);
            row.add(dailyLabel).width(80).center();

            // کوئست‌های غیر روزانه
            int nonDailyQuests = user.getCompletedQuests().size() - dailyQuests;
            Label nonDailyLabel = new Label(String.valueOf(nonDailyQuests), skin);
            nonDailyLabel.setFontScale(1.1f);
            nonDailyLabel.setColor(Color.ORANGE);
            row.add(nonDailyLabel).width(80).center();

            // بیشترین میوپوینت
            int maxMewo = user.getMaxMewoPoint();
            Label mewoLabel = new Label(String.valueOf(maxMewo), skin);
            mewoLabel.setFontScale(1.1f);
            mewoLabel.setColor(Color.GOLD);
            row.add(mewoLabel).width(80).center();

            dataTable.add(row).fillX().row();
        }

        // ===== اگر هیچ کاربری نبود =====
        if (userList.isEmpty()) {
            Label emptyLabel = new Label("No users registered yet!", skin);
            emptyLabel.setFontScale(1.5f);
            emptyLabel.setColor(Color.GRAY);
            dataTable.add(emptyLabel).colspan(6).padTop(30);
        }

        // ===== اضافه کردن به ScrollPane =====
        scrollPane = new ScrollPane(dataTable, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        contentTable.add(scrollPane).height(400).fillX();
    }

    // ============================================================
    // متدهای کمکی
    // ============================================================

    // افزودن هدر قابل کلیک برای مرتب‌سازی
    private void addSortableHeader(Table table, String text, SortField field) {
        TextButton headerBtn = new TextButton(text, skin);
        headerBtn.getLabel().setFontScale(1.2f);
        headerBtn.setColor(field == currentSortField ? Color.GOLD : Color.WHITE);

        // فلش جهت مرتب‌سازی
        if (field == currentSortField) {
            String arrow = isAscending ? " ↑" : " ↓";
            headerBtn.setText(text + arrow);
        }

        headerBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (currentSortField == field) {
                    isAscending = !isAscending; // تغییر جهت
                } else {
                    currentSortField = field;
                    isAscending = true;
                }
                buildLeaderboard(); // بازسازی
            }
        });
        table.add(headerBtn).width(130).pad(2);
    }

    // مرتب‌سازی کاربران
    private void sortUsers(List<User> userList) {
        Comparator<User> comparator = switch (currentSortField) {
            case USERNAME -> Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER);
            case LAST_STAGE -> Comparator.comparing(this::getLastCompletedStage, String.CASE_INSENSITIVE_ORDER);
            case MINIGAMES -> Comparator.comparingInt(u -> u.getCompletedMiniGames().size());
            case DAILY_QUESTS -> Comparator.comparingInt(this::countDailyQuests);
            case NON_DAILY_QUESTS -> Comparator.comparingInt(u -> u.getCompletedQuests().size() - countDailyQuests(u));
            case MAX_MEWO -> Comparator.comparingInt(User::getMaxMewoPoint);
        };
        if (!isAscending) {
            comparator = comparator.reversed();
        }
        userList.sort(comparator);
    }

    // دریافت آخرین مرحله‌ی کامل شده
    private String getLastCompletedStage(User user) {
        List<String> stages = user.getCompletedStages();
        if (stages == null || stages.isEmpty()) {
            return "-";
        }
        String lastId = stages.get(stages.size() - 1);
        // تبدیل "AncientEgypt_2" به "Ancient Egypt - Stage 3"
        String[] parts = lastId.split("_");
        if (parts.length == 2) {
            String chapterName = parts[0].replaceAll("([a-z])([A-Z])", "$1 $2");
            int stageNum = Integer.parseInt(parts[1]) + 1;
            return chapterName + " - Stage " + stageNum;
        }
        return lastId;
    }

    // تعداد کوئست‌های روزانه (فرض می‌کنیم کوئست‌هایی که id با "daily_" شروع می‌شوند روزانه هستند)
    private int countDailyQuests(User user) {
        int count = 0;
        for (String questId : user.getCompletedQuests()) {
            if (questId.startsWith("daily_")) {
                count++;
            }
        }
        return count;
    }

    // ایجاد یک Texture ساده برای پس‌زمینه
    private TextureRegion createSolidColorTexture(float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegion(texture);
    }

    // ============================================================
    // متدهای LibGDX
    // ============================================================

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
    }
}
