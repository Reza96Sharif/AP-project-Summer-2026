package Ap.Sut;

import Ap.Sut.model.repository.DataLoader;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.view.menus.LoginView;
import Ap.Sut.view.menus.MainMenuView;
import Ap.Sut.view.menus.StartMenuView;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import pvz.libpvz.textures.TextureBank;

import java.util.Map;

public class Main extends Game {

    private Map<String, User> users;
    private TextureBank textureBank;

    @Override
    public void create() {
        // ===== ثبت Shutdown Hook برای ذخیره‌سازی در هر شرایطی =====
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("🔄 Shutdown hook: Saving data...");
            DataSaver.saveAll();
            System.out.println("✅ Data saved on shutdown.");
        }));

        textureBank = new TextureBank("720", Gdx.files.absolute("C:\\Users\\ASUS\\Desktop\\sd\\Assets"));

        DataLoader.loadAll();
        users = DataLoader.getUsers();

        User stayLoggedInUser = DataLoader.getStayLoggedInUser();

        if (stayLoggedInUser != null) {
            stayLoggedInUser.setLoggedIn(true);
            setScreen(new MainMenuView(this, users, stayLoggedInUser, textureBank));
        } else {
            setScreen(new StartMenuView(this, users, textureBank));
        }
    }

    @Override
    public void dispose() {
        // ===== ذخیره‌سازی هنگام بسته شدن عادی برنامه =====
        System.out.println("🔄 Game dispose: Saving data...");
        DataSaver.saveAll();
        System.out.println("✅ Data saved on dispose.");

        // ===== dispose کردن سایر منابع (در صورت نیاز) =====
        if (textureBank != null) {
            textureBank.dispose();
        }
        super.dispose();
    }
}
