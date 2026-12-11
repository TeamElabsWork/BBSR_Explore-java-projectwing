package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RoleRepository extends JpaRepository<Role, Integer> {
}