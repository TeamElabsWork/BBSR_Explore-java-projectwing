package com.bbsrexplore.repository;
import com.bbsrexplore.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {
}