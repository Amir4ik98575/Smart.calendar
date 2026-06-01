package com.example.smartcalendar;

public class Event {
    private long id;
    private String date;      // yyyy-MM-dd
    private String type;      // "note", "todo", "birthday"
    private String content;   // текст заметки / имя именинника / сериализованный список дел
    private boolean deleted;
    private long deletedAt;   // timestamp в миллисекундах

    public Event() {}

    public Event(String date, String type, String content) {
        this.date = date;
        this.type = type;
        this.content = content;
        this.deleted = false;
        this.deletedAt = 0;
    }

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public long getDeletedAt() { return deletedAt; }
    public void setDeletedAt(long deletedAt) { this.deletedAt = deletedAt; }
}