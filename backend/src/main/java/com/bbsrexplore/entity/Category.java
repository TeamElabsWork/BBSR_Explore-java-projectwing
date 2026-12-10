package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;
    @Column(name = "category_name", nullable = false,
            unique = true, length = 100)
    private String categoryName;
    @Column(name = "description", length = 255)
    private String description;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    // Default constructor
    public Category() {
    }
    // Parameterized constructor
    public Category(String categoryName, String description) {
        this.categoryName = categoryName;
        this.description = description;
    }
    // Getters and setters
    public Integer getCategoryId() {
        return categoryId;
    }
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
    public String getCategoryName() {
        return categoryName;
    }
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}