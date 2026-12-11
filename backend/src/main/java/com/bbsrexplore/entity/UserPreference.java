package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name = "user_preferences", uniqueConstraints = {
    @UniqueConstraint(
        name = "uq_user_preference",
        columnNames = {"user_id", "category_id"}
    )
})
public class UserPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "preference_id")
    private Long preferenceId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @Column(name = "preference_score", precision = 4, scale = 2)
    private BigDecimal preferenceScore = new BigDecimal("1.00");
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    // Default constructor
    public UserPreference() {
    }
    // Getters and setters
    public Long getPreferenceId() {
        return preferenceId;
    }
    public void setPreferenceId(Long preferenceId) {
        this.preferenceId = preferenceId;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }
    public BigDecimal getPreferenceScore() {
        return preferenceScore;
    }
    public void setPreferenceScore(BigDecimal preferenceScore) {
        this.preferenceScore = preferenceScore;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}