package com.library.model;

// Encapsulation: fields are private and accessed through getters/setters.
public class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private int quantity;
    private int available;

    public Book(int id, String title, String author, String category,
                int quantity, int available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.quantity = quantity;
        this.available = available;
    }

    public Book(String title, String author, String category, int quantity) {
        this(0, title, author, category, quantity, quantity);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public int getAvailable() { return available; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setAvailable(int available) { this.available = available; }
}
