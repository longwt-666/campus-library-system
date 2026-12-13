package com.longwt.library.dto;

import jakarta.validation.constraints.*;

public class BookForm {
    private Long id;
    @NotBlank(message = "请输入书名") @Size(max = 120)
    private String title;
    @NotBlank(message = "请输入作者") @Size(max = 80)
    private String author;
    @NotBlank(message = "请输入ISBN") @Size(max = 30)
    private String isbn;
    @Size(max = 100)
    private String publisher;
    @NotBlank(message = "请输入图书简介") @Size(max = 1000)
    private String description;
    @Size(max = 80)
    private String shelfLocation;
    @Min(value = 0, message = "馆藏数量不能小于0") @Max(value = 9999, message = "馆藏数量过大")
    private int totalCopies;
    @NotNull(message = "请选择分类")
    private Long categoryId;
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
