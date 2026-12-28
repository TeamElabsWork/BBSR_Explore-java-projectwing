package com.bbsrexplore.repository;

import com.bbsrexplore.entity.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    Optional<Favorite> findByUser_UserIdAndPlace_PlaceId(Long userId, Long placeId);

    boolean existsByUser_UserIdAndPlace_PlaceId(Long userId, Long placeId);

    List<Favorite> findByUser_UserIdAndPlace_ActiveTrue(Long userId);

    long deleteByUser_UserIdAndPlace_PlaceId(Long userId, Long placeId);

    /** Rows of [placeId, number of users who favorited it]. */
    @Query("select f.place.placeId, count(f) from Favorite f group by f.place.placeId")
    List<Object[]> countFavoritesPerPlace();
}
