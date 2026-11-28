package Ap.Sut.model.news;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class News implements Serializable {  // ← این خط رو اضافه کنید

    private static final long serialVersionUID = 1L;  // ← اضافه کنید

    private String id;
    private String title;
    private String content;
    private LocalDateTime date;
    private boolean isRead;

    public News(String id, String title, String content, LocalDateTime date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.date = date;
        this.isRead = false;
    }

    // ===== Getters & Setters =====
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDateTime getDate() { return date; }
    public String getFormattedDate() {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    @Override
    public String toString() {
        return "[" + getFormattedDate() + "] " + title + "\n" + content;
    }
}
