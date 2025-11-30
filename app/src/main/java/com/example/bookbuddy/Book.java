package com.example.bookbuddy;
public class Book {
    private String id;
    private String title;
    private String author;
    private String status; // "À lire", "En cours", "Terminé"
    private float rating; // 0-5
    private String comment;
    private String userId;
    private long timestamp;
    private String coverUrl;

    // Constructeur vide requis pour Firebase
    public Book() {
    }

    public Book(String title, String author, String status, float rating, String comment, String userId) {
        this.title = title;
        this.author = author;
        this.status = status;
        this.rating = rating;
        this.comment = comment;
        this.userId = userId;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getStatus() { return status; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
    public String getUserId() { return userId; }
    public long getTimestamp() { return timestamp; }
    public String getCoverUrl() { return coverUrl; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setStatus(String status) { this.status = status; }
    public void setRating(float rating) { this.rating = rating; }
    public void setComment(String comment) { this.comment = comment; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
}