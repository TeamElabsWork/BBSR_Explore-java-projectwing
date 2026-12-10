package com.bbsrexplore.repository;
import com.bbsrexplore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<User, Long> {
}