package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.RecommendationInteraction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("mysql-test")
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
@Transactional
class RecommendationInteractionRepositoryTest {
    @Autowired
    private RecommendationInteractionRepository interactionRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private PlaceRepository placeRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testRecommendationInteractionCRUD() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Role role = new Role("INT_" + suffix, "Test role");
        role = roleRepository.save(role);
        User user = new User();
        user.setRole(role);
        user.setUsername("int_" + suffix);
        user.setEmail("int_" + suffix + "@example.com");
        user.setPasswordHash("testPasswordHash");
        user.setFullName("Test User");
        user = userRepository.save(user);
        Category category = new Category(
            "INT_" + suffix, "Test category"
        );
        category = categoryRepository.save(category);
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName("Test Place " + suffix);
        place.setAddress("Bhubaneswar");
        place = placeRepository.save(place);
        // CREATE
        RecommendationInteraction interaction =
            new RecommendationInteraction();
        interaction.setUser(user);
        interaction.setPlace(place);
        interaction.setInteractionType("VIEW");
        interaction.setRecommendationSource("Test");
        RecommendationInteraction saved =
            interactionRepository.saveAndFlush(interaction);
        Long id = saved.getInteractionId();
        assertNotNull(id);
        entityManager.clear();
        // READ
        RecommendationInteraction found =
            interactionRepository.findById(id).orElseThrow();

        assertEquals("VIEW", found.getInteractionType());
        // UPDATE
        found.setRecommendationSource("Updated");
        interactionRepository.saveAndFlush(found);
        entityManager.clear();
        assertEquals(
            "Updated",
            interactionRepository.findById(id)
                .orElseThrow().getRecommendationSource()
        );
        // DELETE
        interactionRepository.deleteById(id);
        interactionRepository.flush();
        entityManager.clear();
        assertFalse(interactionRepository.existsById(id));
    }
}