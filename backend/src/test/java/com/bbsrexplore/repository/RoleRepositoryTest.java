package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
@ActiveProfiles("mysql-test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@EnabledIfEnvironmentVariable(
    named = "RUN_MYSQL_TESTS", matches = "true"
)
class RoleRepositoryTest {
    @Autowired
    private RoleRepository roleRepository;
    @Test
    void testRoleCRUD() {
        // CREATE
        Role role = new Role("TEST_ROLE", "Test description");
        Role savedRole = roleRepository.saveAndFlush(role);
        assertNotNull(savedRole.getRoleId());
        // READ
        Role foundRole = roleRepository
                .findById(savedRole.getRoleId())
                .orElseThrow();

        assertEquals("TEST_ROLE", foundRole.getRoleName());
        // UPDATE
        foundRole.setDescription("Updated description");
        Role updatedRole = roleRepository.saveAndFlush(foundRole);
        assertEquals("Updated description",
                updatedRole.getDescription());
        // DELETE
        Integer roleId = updatedRole.getRoleId();
        roleRepository.delete(updatedRole);
        roleRepository.flush();
        assertFalse(roleRepository.existsById(roleId));
    }
}