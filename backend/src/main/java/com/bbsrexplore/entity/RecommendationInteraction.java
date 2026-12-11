package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "recommendation_interactions")
public class RecommendationInteraction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "interaction_id")
    private Long interactionId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
    @Column(name = "interaction_type", nullable = false,
            length = 50)
    private String interactionType;
    @Column(name = "recommendation_source", length = 100)
    private String recommendationSource;
    @Column(name = "interacted_at",
            insertable = false, updatable = false)
    private LocalDateTime interactedAt;
    // Default constructor
    public RecommendationInteraction() {
    }
    // Getters and setters
    public Long getInteractionId() {
        return interactionId;
    }
    public void setInteractionId(Long interactionId) {
        this.interactionId = interactionId;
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
    public String getInteractionType() {
        return interactionType;
    }
    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }
    public String getRecommendationSource() {
        return recommendationSource;
    }
    public void setRecommendationSource(String recommendationSource) {
        this.recommendationSource = recommendationSource;
    }
    public LocalDateTime getInteractedAt() {
        return interactedAt;
    }
}