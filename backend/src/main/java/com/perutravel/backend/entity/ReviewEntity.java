package com.perutravel.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "reviews",
        uniqueConstraints = @UniqueConstraint(name = "uk_reviews_place_user", columnNames = {"place_id", "user_id"})
)
public class ReviewEntity {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "place_id", nullable = false, length = 80)
    private String placeId;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "user_name", nullable = false, length = 120)
    private String userName;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = 1200)
    private String comment;

    @Column(name = "created_at_iso", nullable = false, length = 40)
    private String createdAtIso;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public ReviewEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getCreatedAtIso() { return createdAtIso; }
    public void setCreatedAtIso(String createdAtIso) { this.createdAtIso = createdAtIso; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
