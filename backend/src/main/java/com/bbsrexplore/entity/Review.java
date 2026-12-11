package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "reviews", uniqueConstraints = {
    @UniqueConstraint(
        name = "uq_user_place_review",
        columnNames = {"user_id", "place_id"}
    )
})
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long reviewId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
    @Column(name = "rating", nullable = false)
    private Byte rating;
    @Column(name = "review_text", columnDefinition = "TEXT")
    private String reviewText;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at",
            insertable = false, updatable = false)
    private LocalDateTime updatedAt;
    // Default constructor
    public Review() {
    }
    // Getters and setters
    public Long getReviewId() {
        return reviewId;
    }
    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Place getPlace() {
        return place;
    }
    public void setPlace(Place place) {
        this.place = place;
    }
    public Byte getRating() {
        return rating;
    }
    public void setRating(Byte rating) {
        this.rating = rating;
    }
    public String getReviewText() {
        return reviewText;
    }
    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}