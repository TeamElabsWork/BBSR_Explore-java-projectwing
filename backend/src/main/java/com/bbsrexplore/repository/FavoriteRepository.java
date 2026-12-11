package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
}