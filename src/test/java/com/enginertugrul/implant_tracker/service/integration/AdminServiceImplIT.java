package com.enginertugrul.implant_tracker.service.integration;

import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.exception.AuthenticationException;
import com.enginertugrul.implant_tracker.exception.DuplicateAdminException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminViewDTO;
import com.enginertugrul.implant_tracker.repository.admin.AdminRepositoryImpl;
import com.enginertugrul.implant_tracker.repository.admin.IAdminRepository;
import com.enginertugrul.implant_tracker.security.JBCryptPasswordHasher;
import com.enginertugrul.implant_tracker.security.PasswordHasher;
import com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class AdminServiceImplIT {

    private static EntityManagerFactory emf;
    private static IAdminRepository adminRepository;
    private static PasswordHasher passwordHasher;

    private static AdminServiceImpl underTest;
    private AdminServiceImpl brokenService;

    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        adminRepository = new AdminRepositoryImpl();
        passwordHasher = new JBCryptPasswordHasher();
        TransactionRunner txRunner = new TransactionRunner(emf);
        underTest = new AdminServiceImpl(txRunner, adminRepository, passwordHasher);
    }

    @AfterAll
    static void tearDownAfterClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @AfterEach
    void tearDown() {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.createQuery("DELETE FROM Admin a").executeUpdate();
            tx.commit();
        } catch (RuntimeException re) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw re;
        }
    }

    @Nested
    @DisplayName("Register Admin Tests")
    class RegisterAdminTests {

        @Test
        @DisplayName("Should register admin with valid data")
        void shouldRegisterAdmin() {
            // Given
            AdminFormDTO dto = new AdminFormDTO("admin1", "secret1");

            // When
            underTest.register(dto);

            // Then
            assertThat(underTest.getAdminCount()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when password is null or blank")
        void shouldThrowIllegalArgument_whenPasswordInvalid() {
            AdminFormDTO nullPassword = new AdminFormDTO("admin1", null);
            AdminFormDTO blankPassword = new AdminFormDTO("admin2", "  ");

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(nullPassword));

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(blankPassword));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when password is shorter than 5 characters")
        void shouldThrowIllegalArgument_whenPasswordTooShort() {
            AdminFormDTO shortPassword = new AdminFormDTO("admin1", "1234");

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(shortPassword));
        }

        @Test
        @DisplayName("Should throw DuplicateAdminException when username already exists")
        void shouldThrowDuplicateAdminException() {
            // Given
            AdminFormDTO dto1 = new AdminFormDTO("admin1", "secret1");
            AdminFormDTO dto2 = new AdminFormDTO("admin1", "secret2");

            // When
            underTest.register(dto1);

            // Then
            assertThatExceptionOfType(DuplicateAdminException.class)
                    .isThrownBy(() -> underTest.register(dto2));
        }

        @Test
        @DisplayName("Should throw ServiceException when database error occurs during registration")
        void shouldThrowServiceException_onRegister() {
            // Given
            AdminFormDTO dto = new AdminFormDTO("admin1", "secret1");
            brokenService = createBrokenService();

            // Then
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> brokenService.register(dto));
        }
    }

    @Nested
    @DisplayName("Login Admin Tests")
    class LoginAdminTests {

        @Test
        @DisplayName("Should login successfully with correct credentials")
        void shouldLoginSuccessfully() {
            // Given
            AdminFormDTO registerDto = new AdminFormDTO("admin1", "secret1");
            underTest.register(registerDto);

            AdminFormDTO loginDto = new AdminFormDTO("admin1", "secret1");

            // When
            boolean result = underTest.login(loginDto);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should normalize username on login")
        void shouldNormalizeUsernameOnLogin() {
            // Given
            AdminFormDTO registerDto = new AdminFormDTO("AdminUser", "secret1");
            underTest.register(registerDto);

            AdminFormDTO loginDto = new AdminFormDTO("  adminuser  ", "secret1");

            // When
            boolean result = underTest.login(loginDto);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should throw AuthenticationException when username does not exist")
        void shouldThrowAuthentication_whenUsernameNotFound() {
            AdminFormDTO loginDto = new AdminFormDTO("nonexistent", "secret1");

            assertThatExceptionOfType(AuthenticationException.class)
                    .isThrownBy(() -> underTest.login(loginDto));
        }

        @Test
        @DisplayName("Should throw AuthenticationException when password is incorrect")
        void shouldThrowAuthentication_whenPasswordIncorrect() {
            // Given
            AdminFormDTO registerDto = new AdminFormDTO("admin1", "secret1");
            underTest.register(registerDto);

            AdminFormDTO loginDto = new AdminFormDTO("admin1", "wrongpass");

            // Then
            assertThatExceptionOfType(AuthenticationException.class)
                    .isThrownBy(() -> underTest.login(loginDto));
        }

        @Test
        @DisplayName("Should throw ServiceException when database error occurs during login")
        void shouldThrowServiceException_onLogin() {
            // Given
            AdminFormDTO dto = new AdminFormDTO("admin1", "secret1");
            brokenService = createBrokenService();

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> brokenService.login(dto));
        }
    }

    @Nested
    @DisplayName("Get Admins Tests")
    class GetAdminsTests {

        @Test
        @DisplayName("Should return all admins as AdminViewDTO")
        void shouldReturnAllAdmins() {
            // Given
            underTest.register(new AdminFormDTO("admin1", "secret1"));
            underTest.register(new AdminFormDTO("admin2", "secret2"));
            underTest.register(new AdminFormDTO("admin3", "secret3"));

            // When
            List<AdminViewDTO> admins = underTest.getAdmins();

            // Then
            assertThat(admins).hasSize(3);
            assertThat(admins).extracting(AdminViewDTO::getUsername)
                    .containsExactlyInAnyOrder("admin1", "admin2", "admin3");
        }

        @Test
        @DisplayName("Should return empty list when there is no admin")
        void shouldReturnEmptyList_whenNoAdmins() {
            List<AdminViewDTO> admins = underTest.getAdmins();
            assertThat(admins).isEmpty();
        }

        @Test
        @DisplayName("Should throw ServiceException when database error occurs on getAdmins")
        void shouldThrowServiceException_onGetAdmins() {
            brokenService = createBrokenService();

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> brokenService.getAdmins());
        }
    }

    @Nested
    @DisplayName("Delete Admin Tests")
    class DeleteAdminTests {

        @Test
        @DisplayName("Should delete an existing admin")
        void shouldDeleteAdmin() {
            // Given
            underTest.register(new AdminFormDTO("admin1", "secret1"));

            // When
            underTest.deleteAdmin("admin1");

            // Then
            assertThat(underTest.getAdminCount()).isZero();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when deleting non-existing admin")
        void shouldThrowIllegalArgument_whenAdminNotFound() {
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.deleteAdmin("nonexistent"));
        }

        @Test
        @DisplayName("Should throw ServiceException when database error occurs during deletion")
        void shouldThrowServiceException_onDelete() {
            // Given
            underTest.register(new AdminFormDTO("admin1", "secret1"));

            brokenService = createBrokenService();

            // Then
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> brokenService.deleteAdmin("admin1"));

            assertThat(underTest.getAdminCount()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("Admin Count Tests")
    class AdminCountTests {

        @Test
        @DisplayName("Should return correct number of admins")
        void shouldCountAdmins() {
            underTest.register(new AdminFormDTO("admin1", "secret1"));
            underTest.register(new AdminFormDTO("admin2", "secret2"));
            underTest.register(new AdminFormDTO("admin3", "secret3"));

            assertThat(underTest.getAdminCount()).isEqualTo(3L);
        }

        @Test
        @DisplayName("Should return 0 when there is no admin on DB")
        void shouldReturnZero_whenNoAdmins() {
            assertThat(underTest.getAdminCount()).isZero();
        }

        @Test
        @DisplayName("Should throw ServiceException when database error occurs during counting")
        void shouldThrowServiceException_onCount() {
            brokenService = createBrokenService();

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> brokenService.getAdminCount());
        }
    }

    @Nested
    @DisplayName("Integration Scenario Tests")
    class IntegrationScenarioTests {

        @Test
        @DisplayName("Complete flow for admin")
        void shouldHandleFlowForAdmin() {
            // Register a few admins
            underTest.register(new AdminFormDTO("admin1", "secret1"));
            underTest.register(new AdminFormDTO("admin2", "secret2"));
            underTest.register(new AdminFormDTO("admin3", "secret3"));

            assertThat(underTest.getAdminCount()).isEqualTo(3L);

            // Login one of them
            boolean loginResult = underTest.login(new AdminFormDTO("admin1", "secret1"));
            assertThat(loginResult).isTrue();

            // List admins
            List<AdminViewDTO> admins = underTest.getAdmins();
            assertThat(admins).hasSize(3);

            // Delete one
            underTest.deleteAdmin("admin2");
            assertThat(underTest.getAdminCount()).isEqualTo(2L);
        }
    }

    AdminServiceImpl createBrokenService() {
        EntityManagerFactory brokenEmf = Persistence.createEntityManagerFactory("broken");
        brokenEmf.close();
        TransactionRunner brokenTxRunner = new TransactionRunner(brokenEmf);
        return new AdminServiceImpl(brokenTxRunner, adminRepository, passwordHasher);
    }
}
