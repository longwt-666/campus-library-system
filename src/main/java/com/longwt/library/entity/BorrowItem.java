package com.longwt.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "borrow_items")
public class BorrowItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "order_id", nullable = false)
    private BorrowOrder order;
    @ManyToOne(optional = false) @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    @Column(nullable = false, length = 120)
    private String bookTitleSnapshot;
    @Column(nullable = false)
    private int quantity;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BorrowOrder getOrder() { return order; }
    public void setOrder(BorrowOrder order) { this.order = order; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getBookTitleSnapshot() { return bookTitleSnapshot; }
    public void setBookTitleSnapshot(String bookTitleSnapshot) { this.bookTitleSnapshot = bookTitleSnapshot; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
