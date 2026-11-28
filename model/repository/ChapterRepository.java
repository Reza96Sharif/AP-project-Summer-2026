package Ap.Sut.model.repository;


import Ap.Sut.model.chapters.*;

import java.util.*;

public class ChapterRepository {

    private List<Chapter> chapters;

    public ChapterRepository() {
        this.chapters = new ArrayList<>();
        loadAllChapters();
    }

    private void loadAllChapters() {
        chapters.add(new AncientEgypt());
        chapters.add(new FrostbiteCaves());
        chapters.add(new BigWaveBeach());
        chapters.add(new DarkAges());
    }

    public Chapter getChapter(int index) {
        if (index >= 0 && index < chapters.size()) {
            return chapters.get(index);
        }
        return null;
    }

    public Chapter getChapterByName(String name) {
        for (Chapter ch : chapters) {
            if (ch.getName().equalsIgnoreCase(name)) {
                return ch;
            }
        }
        return null;
    }

    public List<Chapter> getAllChapters() {
        return new ArrayList<>(chapters);
    }

    public int getChapterCount() {
        return chapters.size();
    }
}
