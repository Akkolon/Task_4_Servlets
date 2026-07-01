package com.bazylev.bookshop.entity;

import java.math.BigDecimal;

public class Book {

  private long id;
  private String title;
  private String author;
  private String genre;
  private BigDecimal price;
  private int stockQuantity;

  public Book() {}

  public Book(long id, String title, String author,
      String genre, BigDecimal price, int stockQuantity) {
    this.id = id;
    this.title = title;
    this.author = author;
    this.genre = genre;
    this.price = price;
    this.stockQuantity = stockQuantity;
  }

  public long getId() { return id; }
  public void setId(long id) { this.id = id; }

  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }

  public String getAuthor() { return author; }
  public void setAuthor(String author) { this.author = author; }

  public String getGenre() { return genre; }
  public void setGenre(String genre) { this.genre = genre; }

  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }

  public int getStockQuantity() { return stockQuantity; }
  public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

  @Override
  public String toString() {
    return "Book{id=" + id + ", title='" + title + "', author='" + author + "'}";
  }
}
