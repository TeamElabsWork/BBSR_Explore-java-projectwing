package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
@ActiveProfiles("mysql-test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testUserCRUD() {
        // Create required role
        Role role = new Role("TEST_USER_ROLE", "Test role");
        role = roleRepository.saveAndFlush(role);
        // CREATE
        User user = new User();
        user.setRole(role);
        user.setUsername("testuser");
        user.setEmail("testuser@example.com");
        user.setPasswordHash("test_password_hash");
        user.setFullName("Test User");
        User savedUser = userRepository.saveAndFlush(user);
        Long userId = savedUser.getUserId();
        assertNotNull(userId);
        entityManager.clear();
        // READ
        User foundUser = userRepository
                .findById(userId)
                .orElseThrow();
        assertEquals("testuser", foundUser.getUsername());
        assertEquals("testuser@example.com",
                foundUser.getEmail());
        // UPDATE
        foundUser.setFullName("Updated User");
        userRepository.saveAndFlush(foundUser);
        entityManager.clear();
        User updatedUser = userRepository
                .findById(userId)
                .orElseThrow();
        assertEquals("Updated User",
                updatedUser.getFullName());
        // DELETE
        userRepository.delete(updatedUser);
        userRepository.flush();
        assertFalse(userRepository.existsById(userId));
    }
}