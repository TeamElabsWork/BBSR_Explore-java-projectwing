package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "favorites", uniqueConstraints = {
    @UniqueConstraint(
        name = "uq_user_favorite",
        columnNames = {"user_id", "place_id"}
    )
})
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long favoriteId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    // Default constructor
    public Favorite() {
    }
    // Getters and setters
    public Long getFavoriteId() {
        return favoriteId;
    }
    public void setFavoriteId(Long favoriteId) {
        this.favoriteId = favoriteId;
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
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}