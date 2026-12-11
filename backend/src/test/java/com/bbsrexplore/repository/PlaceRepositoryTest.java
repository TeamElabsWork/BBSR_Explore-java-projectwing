package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
@ActiveProfiles("mysql-test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
class PlaceRepositoryTest {
    @Autowired
    private PlaceRepository placeRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testPlaceCRUD() {
        // Create required category
        Category category = new Category(
                "TEST_PLACE_CATEGORY", "Test category");
        category = categoryRepository.saveAndFlush(category);
        // CREATE
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName("Test Place");
        place.setDescription("Test description");
        place.setAddress("Bhubaneswar, Odisha");
        place.setLatitude(new BigDecimal("20.2961000"));
        place.setLongitude(new BigDecimal("85.8245000"));
        place.setMinPrice(new BigDecimal("100.00"));
        place.setMaxPrice(new BigDecimal("500.00"));
        Place savedPlace = placeRepository.saveAndFlush(place);
        Long placeId = savedPlace.getPlaceId();
        assertNotNull(placeId);
        entityManager.clear();
        // READ
        Place foundPlace = placeRepository
                .findById(placeId)
                .orElseThrow();
        assertEquals("Test Place",
                foundPlace.getPlaceName());
        // UPDATE
        foundPlace.setPlaceName("Updated Place");
        placeRepository.saveAndFlush(foundPlace);
        entityManager.clear();
        Place updatedPlace = placeRepository
                .findById(placeId)
                .orElseThrow();
        assertEquals("Updated Place",
                updatedPlace.getPlaceName());
        // DELETE
        placeRepository.delete(updatedPlace);
        placeRepository.flush();
        assertFalse(placeRepository.existsById(placeId));
    }
}
