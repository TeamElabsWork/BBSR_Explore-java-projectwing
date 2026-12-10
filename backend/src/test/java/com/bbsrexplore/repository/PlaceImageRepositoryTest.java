package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.PlaceImage;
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
class PlaceImageRepositoryTest {
    @Autowired
    private PlaceImageRepository placeImageRepository;
    @Autowired
    private PlaceRepository placeRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testPlaceImageCRUD() {
        // Create required category
        Category category = new Category(
                "TEST_IMAGE_CATEGORY", "Test category");
        category = categoryRepository.saveAndFlush(category);
        // Create required place
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName("Test Image Place");
        place.setDescription("Test description");
        place.setAddress("Bhubaneswar, Odisha");
        place.setLatitude(new BigDecimal("20.2961000"));
        place.setLongitude(new BigDecimal("85.8245000"));
        place = placeRepository.saveAndFlush(place);
        // CREATE
        PlaceImage placeImage = new PlaceImage();
        placeImage.setPlace(place);
        placeImage.setImageUrl("https://example.com/test.jpg");
        placeImage.setCaption("Test image");
        PlaceImage savedImage =
                placeImageRepository.saveAndFlush(placeImage);
        Long imageId = savedImage.getImageId();
        assertNotNull(imageId);
        entityManager.clear();
        // READ
        PlaceImage foundImage = placeImageRepository
                .findById(imageId)
                .orElseThrow();
        assertEquals("Test image", foundImage.getCaption());
        // UPDATE
        foundImage.setCaption("Updated image");
        placeImageRepository.saveAndFlush(foundImage);
        entityManager.clear();
        PlaceImage updatedImage = placeImageRepository
                .findById(imageId)
                .orElseThrow();
        assertEquals("Updated image",
                updatedImage.getCaption());
        // DELETE
        placeImageRepository.delete(updatedImage);
        placeImageRepository.flush();
        assertFalse(placeImageRepository.existsById(imageId));
    }
}