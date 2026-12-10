package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.Itinerary;
import com.bbsrexplore.entity.ItineraryStop;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("mysql-test")
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
@Transactional
class ItineraryStopRepositoryTest {
    @Autowired
    private ItineraryStopRepository stopRepository;
    @Autowired
    private ItineraryRepository itineraryRepository;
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
    void testItineraryStopCRUD() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Role role = new Role("STOP_" + suffix, "Test role");
        role = roleRepository.save(role);
        User user = new User();
        user.setRole(role);
        user.setUsername("stop_" + suffix);
        user.setEmail("stop_" + suffix + "@example.com");
        user.setPasswordHash("testPasswordHash");
        user.setFullName("Test User");
        user = userRepository.save(user);
        Category category = new Category(
            "STOP_" + suffix, "Test category"
        );
        category = categoryRepository.save(category);
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName("Test Place " + suffix);
        place.setAddress("Bhubaneswar");
        place = placeRepository.save(place);
        Itinerary itinerary = new Itinerary();
        itinerary.setUser(user);
        itinerary.setItineraryName("Test Itinerary");
        itinerary.setTravelDate(LocalDate.now().plusDays(1));
        itinerary = itineraryRepository.save(itinerary);
        // CREATE
        ItineraryStop stop = new ItineraryStop();
        stop.setItinerary(itinerary);
        stop.setPlace(place);
        stop.setStopOrder(1);
        stop.setPlannedArrivalTime(LocalTime.of(10, 0));
        stop.setPlannedDepartureTime(LocalTime.of(11, 0));
        stop.setNotes("Test stop");
        ItineraryStop saved =
            stopRepository.saveAndFlush(stop);
        Long id = saved.getStopId();
        assertNotNull(id);
        entityManager.clear();
        // READ
        ItineraryStop found =
            stopRepository.findById(id).orElseThrow();
        assertEquals(1, found.getStopOrder());
        assertEquals("Test stop", found.getNotes());
        // UPDATE
        found.setNotes("Updated stop");
        stopRepository.saveAndFlush(found);
        entityManager.clear();
        assertEquals(
            "Updated stop",
            stopRepository.findById(id)
                .orElseThrow().getNotes()
        );
        // DELETE
        stopRepository.deleteById(id);
        stopRepository.flush();
        entityManager.clear();
        assertFalse(stopRepository.existsById(id));
    }
}