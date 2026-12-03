package com.example.library.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Book {

    private String id;
    private String title = "";
    private String author = "";

    // --- Новые поля для резюме ---
    private String summary = ""; // Краткое резюме
    // ------------------------------

    private int totalPages = 0;
    private int pagesRead = 0;
    private String addedDate;
    private boolean read = false;
    private String startDate;
    private String endDate;
    private String type = "Книга";
    private String coverUrl = "";
    private String coverFile;
    private List<String> categories = new ArrayList<>();
    private String format = "бумажная";

    public Book() {
        this.id = UUID.randomUUID().toString();
    }

    public Book(String id) {
        this.id = id;
    }

    // Конструктор с резюме (удобно для тестов и ручного создания)
    public Book(String title, String author, String summary) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.author = author;
        this.summary = summary;
    }

    public double getProgress() {
        if (totalPages <= 0) return 0;
        return Math.min(1.0, (double) pagesRead / totalPages);
    }

    public int getProgressPercent() {
        return (int) Math.round(getProgress() * 100);
    }

    public String getProgressText() {
        if (totalPages <= 0) return "0 / 0 (0%)";
        return pagesRead + " / " + totalPages + " (" + getProgressPercent() + "%)";
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    // --- Геттер и сеттер для резюме ---
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    // ---------------------------------

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public int getPagesRead() { return pagesRead; }
    public void setPagesRead(int pagesRead) { this.pagesRead = pagesRead; }

    public String getAddedDate() { return addedDate; }
    public void setAddedDate(String addedDate) { this.addedDate = addedDate; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public String getCoverFile() { return coverFile; }
    public void setCoverFile(String coverFile) { this.coverFile = coverFile; }

    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    @Override
    public String toString() {
        return title + " — " + author;
    }
}