package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.Review;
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
class ReviewRepositoryTest {
    @Autowired
    private ReviewRepository reviewRepository;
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
    void testReviewCRUD() {
        // Create required role
        Role role = new Role(
                "TEST_REVIEW_ROLE", "Test role");
        role = roleRepository.saveAndFlush(role);
        // Create required user
        User user = new User();
        user.setRole(role);
        user.setUsername("reviewuser");
        user.setEmail("reviewuser@example.com");
        user.setPasswordHash("test_password_hash");
        user.setFullName("Review User");
        user = userRepository.saveAndFlush(user);
        // Create required category
        Category category = new Category(
                "TEST_REVIEW_CATEGORY", "Test category");
        category = categoryRepository.saveAndFlush(category);
        // Create required place
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName("Test Review Place");
        place.setDescription("Test description");
        place.setAddress("Bhubaneswar, Odisha");
        place.setLatitude(new BigDecimal("20.2961000"));
        place.setLongitude(new BigDecimal("85.8245000"));
        place = placeRepository.saveAndFlush(place);
        // CREATE
        Review review = new Review();
        review.setUser(user);
        review.setPlace(place);
        review.setRating((byte) 4);
        review.setReviewText("Test review");
        Review savedReview =
                reviewRepository.saveAndFlush(review);
        Long reviewId = savedReview.getReviewId();
        assertNotNull(reviewId);
        entityManager.clear();
        // READ
        Review foundReview = reviewRepository
                .findById(reviewId)
                .orElseThrow();
        assertEquals("Test review",
                foundReview.getReviewText());
        // UPDATE
        foundReview.setRating((byte) 5);
        foundReview.setReviewText("Updated review");
        reviewRepository.saveAndFlush(foundReview);
        entityManager.clear();
        Review updatedReview = reviewRepository
                .findById(reviewId)
                .orElseThrow();
        assertEquals((byte) 5,
                updatedReview.getRating().byteValue());
        assertEquals("Updated review",
                updatedReview.getReviewText());
        // DELETE
        reviewRepository.delete(updatedReview);
        reviewRepository.flush();
        assertFalse(reviewRepository.existsById(reviewId));
    }
}