package com.perutravel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "favorites",
        uniqueConstraints = @UniqueConstraint(name = "uk_favorites_user_place", columnNames = {"user_id", "place_id"})
)
public class FavoriteEntity {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "place_id", nullable = false, length = 80)
    private String placeId;

    public FavoriteEntity() {}

    public FavoriteEntity(String id, String userId, String placeId) {
        this.id = id;
        this.userId = userId;
        this.placeId = placeId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
}
