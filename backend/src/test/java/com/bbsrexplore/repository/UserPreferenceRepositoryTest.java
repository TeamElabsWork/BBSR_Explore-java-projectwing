package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.UserPreference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("mysql-test")
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
@Transactional
class UserPreferenceRepositoryTest {
    @Autowired
    private UserPreferenceRepository preferenceRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testUserPreferenceCRUD() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Role role = new Role(
            "PREF_" + suffix, "Test role"
        );
        role = roleRepository.save(role);
        User user = new User();
        user.setRole(role);
        user.setUsername("pref_" + suffix);
        user.setEmail("pref_" + suffix + "@example.com");
        user.setPasswordHash("testPasswordHash");
        user.setFullName("Test User");
        user = userRepository.save(user);
        Category category = new Category(
            "PREF_" + suffix, "Test category"
        );
        category = categoryRepository.save(category);
        // CREATE
        UserPreference preference = new UserPreference();
        preference.setUser(user);
        preference.setCategory(category);
        preference.setPreferenceScore(new BigDecimal("1.00"));
        UserPreference saved =
            preferenceRepository.saveAndFlush(preference);
        Long id = saved.getPreferenceId();
        assertNotNull(id);
        entityManager.clear();
        // READ
        UserPreference found =
            preferenceRepository.findById(id).orElseThrow();
        assertEquals(
            new BigDecimal("1.00"),
            found.getPreferenceScore()
        );
        // UPDATE
        found.setPreferenceScore(new BigDecimal("2.00"));
        preferenceRepository.saveAndFlush(found);
        entityManager.clear();
        assertEquals(
            new BigDecimal("2.00"),
            preferenceRepository.findById(id)
                .orElseThrow().getPreferenceScore()
        );
        // DELETE
        preferenceRepository.deleteById(id);
        preferenceRepository.flush();
        entityManager.clear();
        assertFalse(preferenceRepository.existsById(id));
    }
}
