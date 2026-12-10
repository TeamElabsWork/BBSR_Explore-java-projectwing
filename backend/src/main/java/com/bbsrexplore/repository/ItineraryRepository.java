package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {
}