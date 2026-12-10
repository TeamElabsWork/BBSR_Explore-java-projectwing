package com.bbsrexplore.repository;
import com.bbsrexplore.entity.*;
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
class FavoriteRepositoryTest {
    @Autowired
    private FavoriteRepository favoriteRepository;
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
    void testFavoriteCRUD() {
        // Create required role
        Role role = new Role(
                "TEST_FAVORITE_ROLE", "Test role");
        role = roleRepository.saveAndFlush(role);
        // Create required user
        User user = new User();
        user.setRole(role);
        user.setUsername("favoriteuser");
        user.setEmail("favoriteuser@example.com");
        user.setPasswordHash("test_password_hash");
        user.setFullName("Favorite User");
        user = userRepository.saveAndFlush(user);
        // Create required category
        Category category = new Category(
                "TEST_FAVORITE_CATEGORY", "Test category");
        category = categoryRepository.saveAndFlush(category);
        // Create required place
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName("Test Favorite Place");
        place.setDescription("Test description");
        place.setAddress("Bhubaneswar, Odisha");
        place.setLatitude(new BigDecimal("20.2961000"));
        place.setLongitude(new BigDecimal("85.8245000"));
        place = placeRepository.saveAndFlush(place);
        // CREATE
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setPlace(place);
        Favorite savedFavorite =
                favoriteRepository.saveAndFlush(favorite);
        Long favoriteId = savedFavorite.getFavoriteId();
        Long userId = user.getUserId();
        Long placeId = place.getPlaceId();
        assertNotNull(favoriteId);
        entityManager.clear();
        // READ
        Favorite foundFavorite = favoriteRepository
                .findById(favoriteId)
                .orElseThrow();
        assertEquals(userId,
                foundFavorite.getUser().getUserId());
        assertEquals(placeId,
                foundFavorite.getPlace().getPlaceId());
        // Create another place for UPDATE
        Place anotherPlace = new Place();
        anotherPlace.setCategory(
                foundFavorite.getPlace().getCategory());
        anotherPlace.setPlaceName("Another Favorite Place");
        anotherPlace.setAddress("Bhubaneswar, Odisha");
        anotherPlace.setLatitude(new BigDecimal("20.3000000"));
        anotherPlace.setLongitude(new BigDecimal("85.8200000"));
        anotherPlace = placeRepository.saveAndFlush(anotherPlace);
        Long anotherPlaceId = anotherPlace.getPlaceId();
        // UPDATE
        foundFavorite.setPlace(anotherPlace);
        favoriteRepository.saveAndFlush(foundFavorite);
        entityManager.clear();
        Favorite updatedFavorite = favoriteRepository
                .findById(favoriteId)
                .orElseThrow();
        assertEquals(anotherPlaceId,
                updatedFavorite.getPlace().getPlaceId());
        // DELETE
        favoriteRepository.delete(updatedFavorite);
        favoriteRepository.flush();
        assertFalse(
                favoriteRepository.existsById(favoriteId));
    }
}
