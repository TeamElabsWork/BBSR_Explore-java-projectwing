package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PlaceRepository extends JpaRepository<Place, Long> {
}