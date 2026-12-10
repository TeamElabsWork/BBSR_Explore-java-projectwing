package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.Itinerary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("mysql-test")
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
@Transactional
class ItineraryRepositoryTest {
    @Autowired
    private ItineraryRepository itineraryRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testItineraryCRUD() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Role role = new Role(
            "ITI_" + suffix, "Test role"
        );
        role = roleRepository.save(role);
        User user = new User();
        user.setRole(role);
        user.setUsername("iti_" + suffix);
        user.setEmail("iti_" + suffix + "@example.com");
        user.setPasswordHash("testPasswordHash");
        user.setFullName("Test User");
        user = userRepository.save(user);
        // CREATE
        Itinerary itinerary = new Itinerary();
        itinerary.setUser(user);
        itinerary.setItineraryName("Test Itinerary");
        itinerary.setDescription("Test travel plan");
        itinerary.setTravelDate(LocalDate.now().plusDays(1));
        itinerary.setBudgetMin(new BigDecimal("500.00"));
        itinerary.setBudgetMax(new BigDecimal("2000.00"));
        Itinerary saved =
            itineraryRepository.saveAndFlush(itinerary);

        Long id = saved.getItineraryId();
        assertNotNull(id);
        entityManager.clear();
        // READ
        Itinerary found =
            itineraryRepository.findById(id).orElseThrow();
        assertEquals("Test Itinerary", found.getItineraryName());
        // UPDATE
        found.setItineraryName("Updated Itinerary");
        itineraryRepository.saveAndFlush(found);
        entityManager.clear();
        assertEquals(
            "Updated Itinerary",
            itineraryRepository.findById(id)
                .orElseThrow().getItineraryName()
        );
        // DELETE
        itineraryRepository.deleteById(id);
        itineraryRepository.flush();
        entityManager.clear();
        assertFalse(itineraryRepository.existsById(id));
    }
}