package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "place_images")
public class PlaceImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long imageId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
    @Column(name = "caption", length = 255)
    private String caption;
    @Column(name = "is_primary")
    private Boolean primary = false;
    @Column(name = "uploaded_at",
            insertable = false, updatable = false)
    private LocalDateTime uploadedAt;
    // Default constructor
    public PlaceImage() {
    }
    // Getters and setters
    public Long getImageId() {
        return imageId;
    }
    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }
    public Place getPlace() {
        return place;
    }
    public void setPlace(Place place) {
        this.place = place;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public String getCaption() {
        return caption;
    }
    public void setCaption(String caption) {
        this.caption = caption;
    }
    public Boolean getPrimary() {
        return primary;
    }
    public void setPrimary(Boolean primary) {
        this.primary = primary;
    }
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}