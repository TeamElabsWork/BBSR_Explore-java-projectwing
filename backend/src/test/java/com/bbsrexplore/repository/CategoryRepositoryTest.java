package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Category;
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
class CategoryRepositoryTest {
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private EntityManager entityManager;
    @Test
    void testCategoryCRUD() {
        // CREATE
        Category category = new Category(
                "TEST_CATEGORY", "Test description");
        Category savedCategory =
                categoryRepository.saveAndFlush(category);
        Integer categoryId = savedCategory.getCategoryId();
        assertNotNull(categoryId);
        entityManager.clear();
        // READ
        Category foundCategory = categoryRepository
                .findById(categoryId)
                .orElseThrow();
        assertEquals("TEST_CATEGORY",
                foundCategory.getCategoryName());
        // UPDATE
        foundCategory.setDescription("Updated description");
        categoryRepository.saveAndFlush(foundCategory);
        entityManager.clear();
        Category updatedCategory = categoryRepository
                .findById(categoryId)
                .orElseThrow();
        assertEquals("Updated description",
                updatedCategory.getDescription());
        // DELETE
        categoryRepository.delete(updatedCategory);
        categoryRepository.flush();
        assertFalse(categoryRepository.existsById(categoryId));
    }
}