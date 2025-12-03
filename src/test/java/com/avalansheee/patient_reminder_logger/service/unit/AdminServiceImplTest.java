package com.avalansheee.patient_reminder_logger.service.unit;

import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import com.avalansheee.patient_reminder_logger.repository.admin.IAdminRepository;
import com.avalansheee.patient_reminder_logger.security.PasswordHasher;
import com.avalansheee.patient_reminder_logger.service.admin.AdminServiceImpl;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;

import jakarta.persistence.FlushModeType;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


import static org.assertj.core.api.AssertionsForClassTypes.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;



@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private EntityManagerFactory emfMock;
    @Mock
    private EntityManager emMock;
    @Mock
    private EntityTransaction txMock;
    @Mock
    private IAdminRepository repoMock;
    @Mock
    private PasswordHasher passwordHasherMock;

    @InjectMocks
    private AdminServiceImpl underTest;


    private final String hashedPassword = "x".repeat(60);

    @BeforeEach
    void setUp() {
        lenient().when(emfMock.createEntityManager()).thenReturn(emMock);
        lenient().when(emMock.getTransaction()).thenReturn(txMock);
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
            underTest.register(dto);
            InOrder inOrder = inOrder(emfMock, emMock, passwordHasherMock, txMock, repoMock);
            ArgumentCaptor<Admin> captor = ArgumentCaptor.forClass(Admin.class);

            // Then
            inOrder.verify(passwordHasherMock).hash(rawPassword);
            inOrder.verify(emfMock).createEntityManager();
            inOrder.verify(emMock).getTransaction();
            inOrder.verify(txMock).begin();
            inOrder.verify(repoMock).save(captor.capture(), eq(emMock));

            Admin saved = captor.getValue();
            assertThat(saved.getUsername())
                    .isEqualTo("username");
            assertThat(saved.getPasswordHash())
                    .isEqualTo(hashedPassword);

            inOrder.verify(txMock).commit();
        }

        @Test
        @DisplayName("Should throw DuplicateAdminException and rolls back tx when username already exists.")
        void register_whenUsernameExists_thenThrowsDuplicateException() {

            String rawPassword = "secret1";
            AdminFormDTO dto = new AdminFormDTO("validUser", rawPassword);
            when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);


            doThrow(new ConstraintViolationException("dup", new SQLException(), "constraint")).when(repoMock).save(any(Admin.class), eq(emMock));

            assertThatExceptionOfType(DuplicateAdminException.class)
                    .isThrownBy( ()-> underTest.register(dto));

            verify(txMock).begin();
            verify(txMock, never()).commit();
        }

        @Test
        @DisplayName("Should throw ServiceException and rolls back tx when unexpected exception occurs during register()")
        void register_whenUnexpected_thenThrowsServiceException() {

            String rawPassword = "rawPass";
            AdminFormDTO dto = new AdminFormDTO("validUser", rawPassword);

            when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);

            doThrow(new RuntimeException()).when(repoMock).save(any(Admin.class), eq(emMock));

            try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy(() -> underTest.register(dto))
                        .withMessageContaining("Admin eklenirken");
                jpaMock.verify(() -> JPAUtil.rollBackTransaction(txMock), times(1));
                verify(txMock).begin();
                verify(txMock, never()).commit();
            }
        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when weak or empty password input.")
        void register_whenWeakPassword_thenThrowsIllegalArgumentException() {

            AdminFormDTO emptyPwdDTO = new AdminFormDTO("validUser", "   ");
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.register(emptyPwdDTO))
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
            InOrder inOrder = inOrder(emfMock,emMock,repoMock,passwordHasherMock,txMock);

            inOrder.verify(emfMock).createEntityManager();
            inOrder.verify(emMock).setFlushMode(FlushModeType.COMMIT);
            inOrder.verify(emMock).getTransaction();
            inOrder.verify(txMock).begin();
            inOrder.verify(repoMock).findByUsername(eq("adminuser"), eq(emMock));
            inOrder.verify(passwordHasherMock).check(rawPassword, hashedPassword);
            inOrder.verify(repoMock).updateLastLogin(eq(adminId), any(LocalDateTime.class), eq(emMock));
            inOrder.verify(txMock).commit();
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should throw AuthException when username couldn't be found with provided username")
        void login_whenNoSuchUsername_thenThrowsAuthenticationException() {

            AdminFormDTO dto = new AdminFormDTO("noSuch", "secret1");
            when(repoMock.findByUsername(eq("nosuch"), eq(emMock))).thenReturn(Optional.empty());

            try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
                assertThatExceptionOfType(AuthenticationException.class)
                        .isThrownBy( () -> underTest.login(dto));
                jpaMock.verifyNoInteractions();
                verify(txMock).begin();
                verify(txMock, never()).commit();
            }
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

            verify(txMock).begin();
            verify(txMock, never()).commit();


        }



        @Test
        @DisplayName("Should throw ServiceException and rollback tx when unexpected exception occurs during login()")
        void login_whenUnexpected_thenThrowsServiceException() {

            AdminFormDTO dto = new AdminFormDTO("some", "pw");
            when(repoMock.findByUsername(eq("some"), eq(emMock))).thenThrow(new RuntimeException());

            try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy(() -> underTest.login(dto))
                        .withMessageContaining("Giriş yapılırken");
                jpaMock.verify(() -> JPAUtil.rollBackTransaction(txMock), times(1));
                verify(txMock).begin();
                verify(txMock, never()).commit();
            }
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

            // When
            when(repoMock.findByUsername(eq("admin"),eq(emMock))).thenReturn(adminOpt);
            doNothing().when(repoMock).delete(eq(adminId), eq(emMock));
            underTest.deleteAdmin("admin");
            InOrder inOrder = inOrder(emMock, repoMock,emfMock,txMock);


            // Then
            inOrder.verify(emfMock).createEntityManager();
            inOrder.verify(emMock).getTransaction();
            inOrder.verify(txMock).begin();
            inOrder.verify(repoMock).findByUsername(eq("admin"), eq(emMock));
            inOrder.verify(repoMock).delete(eq(adminOpt.get().getId()), eq(emMock));
            inOrder.verify(txMock).commit();
        }



        @Test
        @DisplayName("Should throw IllegalArgumentException when there is no such username found to delete.")
        void deleteAdmin_whenUsernameNotFound_thenThrowsIllegalArgumentException() {

            try(MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {

                when(repoMock.findByUsername(eq("nonexistent"),eq(emMock))).thenReturn(Optional.empty());

                assertThatExceptionOfType(IllegalArgumentException.class)
                        .isThrownBy( () -> underTest.deleteAdmin("nonExistent"))
                        .withMessage("Silmek istediğiniz admin bulunamadı!");
                jpaMock.verify(() -> JPAUtil.rollBackTransaction(txMock), times(1));
                verify(txMock).begin();
                verify(txMock, never()).commit();
            }


        }

        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during deleteAdmin()")
        void deleteAdmin_whenUnexpected_thenThrowsServiceException() {

            Optional<Admin> adminOpt = Optional.of( createDefaultAdmin(2));

            when(repoMock.findByUsername(anyString(),eq(emMock))).thenReturn(adminOpt);
            doThrow(new RuntimeException()).when(repoMock).delete(anyInt(), eq(emMock));

            try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {

                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( () -> underTest.deleteAdmin("admin") )
                        .withMessageContaining("Admin silme işlemi sırasında");

                jpaMock.verify( () -> JPAUtil.rollBackTransaction(txMock), times(1));
                verify(txMock).begin();
                verify(txMock, never()).commit();
            }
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
            assertThat(result.size())
                    .isEqualTo(2);

            assertThat(result.get(0).getUsername())
                    .isEqualTo("userone");

            assertThat(result.get(1).getUsername())
                    .isEqualTo("usertwo");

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
        void getAdminCount_whenRequested_thenReturnsValue() {
            when(repoMock.count(eq(emMock))).thenReturn(42L);
            assertThat(underTest.getAdminCount()).isEqualTo(42L);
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
