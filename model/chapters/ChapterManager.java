package Ap.Sut.model.chapters;

import Ap.Sut.model.user.User;

import java.util.ArrayList;
import java.util.List;

public class ChapterManager {
    private User currentUser;
    private List<Chapter> chapters;
    private int currentChapterIndex;
    public ChapterManager(User user) {
        this.currentUser = user;
        this.chapters = new ArrayList<>();
        this.currentChapterIndex = 0;
        initializeChapters();
        applyUserUnlockStatus();
        // ← بعد از ساخت چپترها، وضعیت را از User اعمال کن
    }
    private void applyUserUnlockStatus() {
        if (currentUser == null) return;
        for (Chapter ch : chapters) {
            if (currentUser.isChapterUnlocked(ch.getName())) {
                ch.unlock();
            }
        }
    }

    private void initializeChapters() {
        addChapter(new AncientEgypt());
        addChapter(new FrostbiteCaves());
        addChapter(new BigWaveBeach());
        addChapter(new DarkAges());
    }

    public void addChapter(Chapter chapter) {
        chapters.add(chapter);
    }

    public Chapter getCurrentChapter() {
        if (currentChapterIndex < chapters.size()) {
            return chapters.get(currentChapterIndex);
        }
        return null;
    }

    public Chapter getChapter(int index) {
        if (index >= 0 && index < chapters.size()) {
            return chapters.get(index);
        }
        return null;
    }

    public Chapter getChapterByName(String name) {
        for (Chapter chapter : chapters) {
            if (chapter.getName().equalsIgnoreCase(name)) {
                return chapter;
            }
        }
        return null;
    }

    public void nextChapter() {
        if (currentChapterIndex < chapters.size() - 1) {
            Chapter next = chapters.get(currentChapterIndex + 1);
            next.unlock();
            System.out.println("🎉 " + next.getName() + " UNLOCKED!");
            currentChapterIndex++;
        }
    }

    // ========== کامل کردن یک چپتر ==========
    public void completeChapter(String chapterName) {
        Chapter chapter = getChapterByName(chapterName);
        if (chapter == null) return;

        // ========== چک کن همه استیج‌ها تموم شدن ==========
        if (chapter.isComplete()) {
            // ========== چپتر بعدی رو پیدا کن و آنلاک کن ==========
            int currentIndex = chapters.indexOf(chapter);
            if (currentIndex + 1 < chapters.size()) {
                Chapter nextChapter = chapters.get(currentIndex + 1);
                nextChapter.unlock();
                System.out.println("🎉 " + nextChapter.getName() + " UNLOCKED!");
            }
        }
    }

    // ========== کامل کردن یک استیج ==========
    public void completeStage(String chapterName, int stageIndex) {
        Chapter chapter = getChapterByName(chapterName);
        if (chapter == null) return;

        chapter.completeStage(stageIndex);

        // ========== اگه چپتر کامل شد، چپتر بعدی رو آنلاک کن ==========
        if (chapter.isComplete()) {
            int currentIndex = chapters.indexOf(chapter);
            if (currentIndex + 1 < chapters.size()) {
                Chapter nextChapter = chapters.get(currentIndex + 1);
                nextChapter.unlock();
                System.out.println("🎉 " + nextChapter.getName() + " UNLOCKED!");
            }
        }
    }

    public List<Chapter> getChapters() { return chapters; }
    public int getCurrentChapterIndex() { return currentChapterIndex; }
}
