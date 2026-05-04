package com.enginertugrul.implant_tracker.service.unit;

import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.transaction.TransactionalOperation;
import com.enginertugrul.implant_tracker.exception.AuthenticationException;
import com.enginertugrul.implant_tracker.exception.DuplicateAdminException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminViewDTO;
import com.enginertugrul.implant_tracker.model.entity.Admin;
import com.enginertugrul.implant_tracker.repository.admin.IAdminRepository;
import com.enginertugrul.implant_tracker.security.PasswordHasher;
import com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl;

import jakarta.persistence.FlushModeType;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import jakarta.persistence.EntityManager;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;



@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private EntityManager emMock;
    @Mock
    private IAdminRepository repoMock;
    @Mock
    private PasswordHasher passwordHasherMock;
    @Mock
    private TransactionRunner txRunnerMock;

    @InjectMocks
    private AdminServiceImpl underTest;


    private final String hashedPassword = "x".repeat(60);

    @BeforeEach
    void setUp() {

        lenient().when(txRunnerMock.executeInTransaction(any())).thenAnswer(invocation -> {
            TransactionalOperation<?> operation = invocation.getArgument(0);
            return operation.execute(emMock);
        });
        lenient().when(txRunnerMock.executeReadOnly(any())).thenAnswer(invocation -> {
            TransactionalOperation<?> operation = invocation.getArgument(0);
            return operation.execute(emMock);
        });
    }


    @Nested
    @DisplayName("Register Admin Tests")
    class RegisterAdminTests{

        @Test
        @DisplayName("Should register admin when valid input is provided")
        void register_whenValidInput_thenAdminIsCreated() {

            // Given
            String rawPassword = "secret1";
            AdminFormDTO dto = new AdminFormDTO("  UserName  ", rawPassword);

            // When
            when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);
            ArgumentCaptor<Admin> captor = ArgumentCaptor.forClass(Admin.class);
            underTest.register(dto);


            // Then
            verify(passwordHasherMock).hash(rawPassword);
            verify(txRunnerMock).executeInTransaction(any());
            verify(repoMock).save(captor.capture(), eq(emMock));

            Admin saved = captor.getValue();
            assertThat(saved.getUsername())
                    .isEqualTo("username");
            assertThat(saved.getPasswordHash())
                    .isEqualTo(hashedPassword);

        }

        @Test
        @DisplayName("Should throw DuplicateAdminException when username already exists.")
        void register_whenUsernameExists_thenThrowsDuplicateException() {

            String rawPassword = "secret1";
            String targetUsername = "valid_user";
            AdminFormDTO dto = new AdminFormDTO(targetUsername, rawPassword);
            when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);


            doThrow(new ConstraintViolationException("dup", new SQLException(), "constraint"))
                    .when(repoMock).save( argThat(admin -> admin.getUsername().equals(targetUsername) ), eq(emMock));

            assertThatExceptionOfType(DuplicateAdminException.class)
                    .isThrownBy( ()-> underTest.register(dto));

        }

        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during register()")
        void register_whenUnexpected_thenThrowsServiceException() {

            String rawPassword = "rawPass";
            AdminFormDTO dto = new AdminFormDTO("validUser", rawPassword);

            when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);

            doThrow(new RuntimeException()).when(repoMock).save(any(Admin.class), eq(emMock));

                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy(() -> underTest.register(dto))
                        .withMessageContaining("Admin eklenirken");
        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when weak or empty password input.")
        void register_whenWeakPassword_thenThrowsIllegalArgumentException() {

            AdminFormDTO emptyPwdDTO = new AdminFormDTO("validUser", "");
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(emptyPwdDTO))
                    .withMessage("Şifre boş bırakılamaz!");

            AdminFormDTO spacedPwdDTO = new AdminFormDTO("validUser", "   ");
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(spacedPwdDTO))
                    .withMessage("Şifre boş bırakılamaz!");

            AdminFormDTO nullPwdDTO = new AdminFormDTO("validUser", null);
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(nullPwdDTO))
                    .withMessage("Şifre boş bırakılamaz!");

            AdminFormDTO weakPwdDTO = new AdminFormDTO("validUser", "1234");
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(weakPwdDTO))
                    .withMessage("Güvenlik için şifre en az 5 karakter olmalıdır!");


        }


    }



    @Nested
    @DisplayName("Login Admin Tests")
    class LoginAdminTests{

        @Test
        @DisplayName("Should login successfully and updates lastLogin when correct credentials provided")
        void login_whenCorrectCredentials_thenLoginSuccessfully(){

            // Given
            String rawPassword = "secret1";
            int adminId = 28;
            Admin admin = createDefaultAdmin(adminId);

            // When
            when(repoMock.findByUsername(eq("adminuser"), eq(emMock))).thenReturn(Optional.of(admin));
            when(passwordHasherMock.check(rawPassword, hashedPassword)).thenReturn(true);
            boolean result = underTest.login(new AdminFormDTO(" AdminUser ", rawPassword));

            // Then
            verify(txRunnerMock).executeInTransaction(any());
            verify(emMock).setFlushMode(FlushModeType.COMMIT);
            verify(repoMock).findByUsername(eq("adminuser"), eq(emMock));
            verify(passwordHasherMock).check(rawPassword, hashedPassword);
            verify(repoMock).updateLastLogin(eq(adminId), any(LocalDateTime.class), eq(emMock));
            verify(emMock).detach(eq(admin));

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should throw AuthException when username couldn't be found with provided username")
        void login_whenNoSuchUsername_thenThrowsAuthenticationException() {

            AdminFormDTO dto = new AdminFormDTO("noSuch", "secret1");
            when(repoMock.findByUsername(eq("nosuch"), eq(emMock))).thenReturn(Optional.empty());

                assertThatExceptionOfType(AuthenticationException.class)
                        .isThrownBy( () -> underTest.login(dto));
        }

        @Test
        @DisplayName("Should throw AuthException when password is wrong.")
        void login_whenWrongPassword_thenThrowsAuthException(){

            AdminFormDTO dto = new AdminFormDTO("validUser", "1234");

            Admin existingAdmin = createDefaultAdmin(3);


            when(repoMock.findByUsername(anyString() , eq(emMock))).thenReturn(Optional.of(existingAdmin));
            when(passwordHasherMock.check(dto.getRawPassword(),existingAdmin.getPasswordHash())).thenReturn(false);

            assertThatExceptionOfType(AuthenticationException.class)
                    .isThrownBy(() -> underTest.login(dto));



        }



        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during login()")
        void login_whenUnexpected_thenThrowsServiceException() {

            AdminFormDTO dto = new AdminFormDTO("some", "pw");
            when(repoMock.findByUsername(eq("some"), eq(emMock))).thenThrow(new RuntimeException());

                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy(() -> underTest.login(dto))
                        .withMessageContaining("Giriş yapılırken");
        }


    }


    @Nested
    @DisplayName("Delete Admin Tests")
    class DeleteAdminTests {

        @Test
        @DisplayName("Should delete admin when corresponding username is found")
        void deleteAdmin_whenAdminExists_thenAdminIsDeleted() {

            // Given
            int adminId = 5;
            Optional<Admin> adminOpt = Optional.of( createDefaultAdmin(adminId) );
            String existingUsername = adminOpt.get().getUsername();

            // When
            when(repoMock.findByUsername(eq(existingUsername),eq(emMock))).thenReturn(adminOpt);
            doNothing().when(repoMock).delete(eq(adminOpt.get()), eq(emMock));
            underTest.deleteAdmin(existingUsername);


            // Then
            verify(txRunnerMock).executeInTransaction(any());
            verify(repoMock).findByUsername(eq("admin"), eq(emMock));
            verify(repoMock).delete(eq(adminOpt.get()), eq(emMock));

        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when there is no such username found to delete.")
        void deleteAdmin_whenUsernameNotFound_thenThrowsIllegalArgumentException() {


            when(repoMock.findByUsername(eq("nonexistent"), eq(emMock))).thenReturn(Optional.empty());

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.deleteAdmin("nonExistent"))
                    .withMessage("Silmek istediğiniz admin bulunamadı!");


        }

        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during deleteAdmin()")
        void deleteAdmin_whenUnexpected_thenThrowsServiceException() {

            int targetId = 2;
            Optional<Admin> adminOpt = Optional.of(createDefaultAdmin(targetId));

            String targetUsername = adminOpt.get().getUsername();

            when(repoMock.findByUsername(eq(targetUsername), eq(emMock))).thenReturn(adminOpt);

            doThrow(new RuntimeException()).when(repoMock).delete(eq(adminOpt.get()), eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( () -> underTest.deleteAdmin(targetUsername) )
                    .withMessageContaining("Admin silme işlemi sırasında");

        }


    }



    @Nested
    @DisplayName("Admin Read Tests")
    class AdminReadTests {

        @Test
        @DisplayName("Should successfully returns list of AdminViewDTO.")
        void getAdmins_success_shouldReturnList(){

            // Given
            Admin a1 = new Admin("UserOne", hashedPassword);
            Admin a2 = new Admin("UserTwo", hashedPassword);
            when(repoMock.getAll(eq(emMock))).thenReturn(List.of(a1, a2));

            // When
            List<AdminViewDTO> result = underTest.getAdmins();


            // Then

            verify(txRunnerMock).executeReadOnly(any());
            verify(repoMock).getAll(eq(emMock));


            assertThat(result)
                    .extracting(AdminViewDTO::getUsername)
                    .containsExactlyInAnyOrder("userone", "usertwo")
                    .hasSize(2);


        }

        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getAdmins()")
        void getAdmins_whenUnexpected_thenThrowsServiceException() {
            when(repoMock.getAll(eq(emMock))).thenThrow(new RuntimeException());
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( () -> underTest.getAdmins())
                    .withMessageContaining("Admin bilgileri yüklenirken");
        }



        @Test
        @DisplayName("Should successfully returns long value of adminCount")
        void getAdminCount_whenRequested_thenReturnsCorrectValue() {

            // Given
            Long expectedCount = 42L;
            when(repoMock.count(eq(emMock))).thenReturn(expectedCount);

            // When
            long actualCount = underTest.getAdminCount();

            // Then
            assertThat(actualCount).isEqualTo(expectedCount);
            verify(repoMock).count(eq(emMock));
            verify(txRunnerMock).executeReadOnly(any());

        }

        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getAdminCount()")
        void getAdminCount_whenException_thenThrowsServiceException() {

            when(repoMock.count(eq(emMock))).thenThrow(new RuntimeException());
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> underTest.getAdminCount())
                    .withMessageContaining("Admin sayısı yüklenirken");

        }


    }




    private Admin createDefaultAdmin(int idNumber) {   // Helper method to create Admin instance with id field
        try {
            Admin admin = new Admin("admin", hashedPassword);
            Field idField = Admin.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(admin, idNumber);
            return admin;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }




}
