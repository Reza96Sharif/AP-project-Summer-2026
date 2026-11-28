package Ap.Sut.model.repository;

import Ap.Sut.model.user.User;

import java.io.*;
import java.util.Map;

public class DataSaver {

    private static final String DATA_DIR = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.dat";

    public static void saveAll() {
        createDataDirectory();
        saveUsers();
    }

    private static void createDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void saveUsers() {
        Map<String, User> users = DataLoader.getUsers();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.out.println("❌ Error saving users: " + e.getMessage());
        }
    }

    public static void exportUsersToCSV(String filename) {
        Map<String, User> users = DataLoader.getUsers();
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + filename))) {
            pw.println("username,nickname,email,gender,coins,diamonds,stagesCompleted,plantFoods");
            for (User user : users.values()) {
                pw.printf("%s,%s,%s,%s,%d,%d,%d,%d%n",
                        user.getUsername(),
                        user.getNickname(),
                        user.getEmail(),
                        user.getGender(),
                        user.getCoins(),
                        user.getDiamonds(),
                        user.getStagesCompleted(),
                        user.getPlantFoods()
                );
            }
        } catch (IOException e) {
            System.out.println("Error exporting users: " + e.getMessage());
        }
    }
}
