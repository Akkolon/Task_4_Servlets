package com.bazylev.bookshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BookOrder {

  private static final DateTimeFormatter DISPLAY_FORMATTER =
      DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

  private long id;
  private long userId;
  private long bookId;
  private String bookTitle;
  private int quantity;
  private BigDecimal totalPrice;
  private OrderStatus status;
  private LocalDateTime createdAt;

  public BookOrder() {}

  public long getId() { return id; }
  public void setId(long id) { this.id = id; }

  public long getUserId() { return userId; }
  public void setUserId(long userId) { this.userId = userId; }

  public long getBookId() { return bookId; }
  public void setBookId(long bookId) { this.bookId = bookId; }

  public String getBookTitle() { return bookTitle; }
  public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

  public int getQuantity() { return quantity; }
  public void setQuantity(int quantity) { this.quantity = quantity; }

  public BigDecimal getTotalPrice() { return totalPrice; }
  public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

  public OrderStatus getStatus() { return status; }
  public void setStatus(OrderStatus status) { this.status = status; }

  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

  public String getFormattedCreatedAt() {
    if (createdAt == null) {
      return "";
    }
    return createdAt.format(DISPLAY_FORMATTER);
  }

  @Override
  public String toString() {
    return "BookOrder{id=" + id + ", userId=" + userId
        + ", bookId=" + bookId + ", status=" + status + "}";
  }
}
