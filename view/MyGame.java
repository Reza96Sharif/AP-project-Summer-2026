package Ap.Sut.view;

import Ap.Sut.model.repository.DataLoader;
import Ap.Sut.model.user.User;
import Ap.Sut.view.menus.MainMenuView;
import Ap.Sut.view.menus.RegisterView;
import Ap.Sut.view.menus.StartMenuView;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import pvz.libpvz.textures.TextureBank;

import java.util.HashMap;
import java.util.Map;

public class MyGame extends Game {

    private Map<String, User> users;
    private TextureBank textureBank;

    @Override
    public void create() {
         textureBank = new TextureBank("720", Gdx.files.absolute("C:/Users/ASUS/Desktop/sd/Assets"));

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

     public TextureBank getTextureBank() {
        return textureBank;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (textureBank != null) {
            textureBank.dispose();
        }
    }
}
