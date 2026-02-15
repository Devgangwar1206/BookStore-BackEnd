package com.store.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "BOOK")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private int id;

    @Column(name = "NAME", nullable = false)
    private String name;

    @Column(name = "AUTHOR")
    private String author;

    @Column(name = "PRICE")
    private float price;

    @Column(name = "DESCRIPTION", length = 500)
    private String description;

    // ✅ Store only file name
    @Column(name = "IMAGE")
    private String image;

    // ✅ No-arg constructor
    public Book() {
        super();
    }

    // ✅ Parameterized constructor
    public Book(int id, String name, String author, float price, String description, String image) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.price = price;
        this.description = description;
        this.image = image;
    }

    // ✅ Optional: All-args constructor without ID for creating new books
    public Book(String name, String author, float price, String description, String image) {
        this.name = name;
        this.author = author;
        this.price = price;
        this.description = description;
        this.image = image;
    }
}
