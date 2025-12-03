package com.avalansheee.patient_reminder_logger.repository;

import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import com.avalansheee.patient_reminder_logger.repository.admin.AdminRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class AdminRepositoryImplIT {

    private static EntityManagerFactory emf;
    private static AdminRepositoryImpl underTest;

    private EntityManager em;
    private EntityTransaction tx;
    private final String hashed = "x".repeat(60); // valid fake hash length

    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        underTest = new AdminRepositoryImpl();
    }

    @AfterAll
    static void tearDownAfterClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
        tx = em.getTransaction();
        tx.begin();
    }

    @AfterEach
    void tearDown() {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    private void createAdmins() {
        Admin a1 = new Admin("firstAdmin", hashed);
        Admin a2 = new Admin("admin", hashed);
        Admin a3 = new Admin("johndoe", hashed);

        em.persist(a1);
        em.persist(a2);
        em.persist(a3);
        em.flush();
    }

    @Nested
    @DisplayName("Save and getAll Admin Tests")
    class SaveAndGetAllTests {

        @Test
        @DisplayName("Should save admin and return all admins ordered by id")
        void shouldSaveAndGetAll() {

            // Given
            createAdmins();

            Admin newAdmin = new Admin("newadmin", hashed);
            underTest.save(newAdmin, em);

            // When
            em.flush();
            em.clear();

            List<Admin> admins = underTest.getAll(em);


            // Then
            assertThat(admins).hasSize(4);
            assertThat(admins.stream().anyMatch(a -> a.getUsername().equals("newadmin"))).isTrue();
        }
    }

    @Nested
    @DisplayName("Find and delete Admin Tests")
    class FindAndDeleteTests {

        @Test
        @DisplayName("Should find admin by normalized username, delete and count remaining")
        void shouldFindDeleteAndCount() {

            createAdmins();
            em.clear();

            Optional<Admin> adminOpt = underTest.findByUsername("firstadmin", em);
            assertThat(adminOpt).isPresent();

            Admin found = adminOpt.get();
            underTest.delete(found.getId(), em);
            em.flush();
            em.clear();

            Long totalAdminCount = underTest.count(em);
            assertThat(totalAdminCount).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should return Optional.empty() when username not found")
        void shouldReturnEmptyOptionalWhenNotFound() {
            createAdmins();
            em.clear();

            Optional<Admin> adminOpt = underTest.findByUsername("nonExistentAdmin", em);

            assertThat(adminOpt).isEmpty();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when deleting non-existing admin id")
        void deleteShouldThrowExceptionWhenNotFound() {
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.delete(99999, em))
                    .withMessage("Silinecek olan admin bulunumadı!");
        }
    }

    @Nested
    @DisplayName("Count Admin Tests")
    class CountAdminTests {

        @Test
        @DisplayName("Should return 0 when there is no admin")
        void shouldReturnZeroWhenNoAdmin() {
            Long adminCount = underTest.count(em);
            assertThat(adminCount).isEqualTo(0L);
        }

        @Test
        @DisplayName("Should count the admins")
        void shouldCountAdmins() {
            createAdmins();
            em.clear();

            Long adminCount = underTest.count(em);
            assertThat(adminCount).isEqualTo(3L);
        }
    }

    @Nested
    @DisplayName("Update Last Login Tests")
    class UpdateLastLoginTests {

        @Test
        @DisplayName("Should update lastLogin field via bulk update")
        void shouldUpdateLastLogin() {
            createAdmins();
            em.clear();

            // Get one admin id
            List<Admin> admins = underTest.getAll(em);
            assertThat(admins).isNotEmpty();
            Admin target = admins.getFirst();
            int id = target.getId();

            LocalDateTime expectedTime = LocalDateTime.of(2025, 1, 1, 1, 1, 1);

            underTest.updateLastLogin(id, expectedTime, em);
            em.flush();
            em.clear();

            Admin updatedAdmin = em.find(Admin.class, id);
            assertThat(updatedAdmin.getLastLogin()).isEqualTo(expectedTime);
        }
    }

    @Nested
    @DisplayName("Integration Scenario Tests")
    class IntegrationScenarioTests {

        @Test
        @DisplayName("Save, find, update lastLogin, delete and count admins scenario")
        void shouldHandleCompleteCRUDScenario() {
            Admin a1 = new Admin("scenarioAdmin", hashed);
            underTest.save(a1, em);
            em.flush();
            em.clear();

            Optional<Admin> reloadedOpt = underTest.findByUsername("scenarioadmin", em);
            assertThat(reloadedOpt).isPresent();
            Admin reloaded = reloadedOpt.get();

            LocalDateTime lastLogin = LocalDateTime.of(2025, 2, 2, 2, 2, 2);
            underTest.updateLastLogin(reloaded.getId(), lastLogin, em);
            em.flush();
            em.clear();

            Admin updated = em.find(Admin.class, reloaded.getId());
            assertThat(updated.getLastLogin()).isEqualTo(lastLogin);

            underTest.delete(updated.getId(), em);
            em.flush();
            em.clear();

            assertThat(underTest.count(em)).isZero();
        }
    }
}
