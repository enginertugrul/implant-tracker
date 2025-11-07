package com.avalansheee.patient_reminder_logger.service;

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

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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


import static org.assertj.core.api.Assertions.assertThatException;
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
    private IAdminRepository adminRepositoryMock;
    @Mock
    private PasswordHasher passwordHasherMock;

    private AdminServiceImpl service;


    private final String hashedPassword = "x".repeat(60);

    @BeforeEach
    void setUp() {
        lenient().when(emfMock.createEntityManager()).thenReturn(emMock);
        lenient().when(emMock.getTransaction()).thenReturn(txMock);
        service = new AdminServiceImpl(emfMock, adminRepositoryMock, passwordHasherMock);
    }

    @Test
    @DisplayName("register() successfully saves the new admin.")
    void register_shouldSaveAdmin_whenSuccess() {


        String rawPassword = "rawPass";
        AdminFormDTO dto = new AdminFormDTO("  UserName  ", rawPassword);

        when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);

        assertThatNoException().isThrownBy( () -> service.register(dto) );

        ArgumentCaptor<Admin> captor = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepositoryMock).save(captor.capture(), eq(emMock));
        Admin saved = captor.getValue();
        assertThat(saved.getUsername())
                .isEqualTo("username");
        assertThat(saved.getPasswordHash())
                .isEqualTo(hashedPassword);

        verify(txMock).begin();
        verify(txMock).commit();
    }

    @Test
    @DisplayName("register() throws DuplicateAdminException and rolls back tx when username already exists.")
    void register_shouldThrowDuplicate_whenConstraintViolation() {

        String rawPassword = "rawPass";
        AdminFormDTO dto = new AdminFormDTO("validUser", rawPassword);
        when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);

        ConstraintViolationException cve = new ConstraintViolationException("dup", new SQLException(), "constraint");

        doThrow(cve).when(adminRepositoryMock).save(any(Admin.class), eq(emMock));

            assertThatException().isThrownBy( ()-> service.register(dto) )
                    .isExactlyInstanceOf(DuplicateAdminException.class);
            verify(txMock).begin();
            verify(txMock, never()).commit();
    }

    @Test
    @DisplayName("register() throws ServiceException and rolls back tx when unexpected exception occurs.")
    void register_shouldThrowServiceException() {

        String rawPassword = "rawPass";
        AdminFormDTO dto = new AdminFormDTO("validUser", rawPassword);

        when(passwordHasherMock.hash(rawPassword)).thenReturn(hashedPassword);

        doThrow(new RuntimeException()).when(adminRepositoryMock).save(any(Admin.class), eq(emMock));

        try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy(() -> service.register(dto))
                    .isExactlyInstanceOf(ServiceException.class)
                    .withMessage("Admin eklenirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");
            jpaMock.verify(() -> JPAUtil.rollBackTransaction(txMock), times(1));
            verify(txMock).begin();
            verify(txMock, never()).commit();
        }
    }


    @Test
    @DisplayName("register() throws IllegalArgumentException when weak or empty password input.")
    void register_shouldThrowIllegalArgumentException_whenWrongInput() {

        AdminFormDTO emptyPwdDTO = new AdminFormDTO("validUser", "   ");
        assertThatException().isThrownBy(() -> service.register(emptyPwdDTO))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Şifre boş bırakılamaz!");

        AdminFormDTO nullPwdDTO = new AdminFormDTO("validUser", null);
        assertThatException().isThrownBy(() -> service.register(nullPwdDTO))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Şifre boş bırakılamaz!");

        AdminFormDTO weakPwdDTO = new AdminFormDTO("validUser", "1234");
        assertThatException().isThrownBy(() -> service.register(weakPwdDTO))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Güvenlik için şifre en az 5 karakter olmalıdır!");


    }

    @Test
    @DisplayName("login() successful and updates lastLogin.")
    void login_whenSuccess(){

        String rawPassword = "rawPass";
        int adminId = 28;

        Admin admin = createDefaultAdmin(adminId);

        when(adminRepositoryMock.findByUsername(eq("adminuser"), eq(emMock))).thenReturn(Optional.of(admin));
        when(passwordHasherMock.check(rawPassword, hashedPassword)).thenReturn(true);

        boolean result = service.login(new AdminFormDTO(" AdminUser ", rawPassword));

        assertThat(result).isTrue();
        verify(adminRepositoryMock).updateLastLogin(eq(adminId), any(LocalDateTime.class), eq(emMock));
        verify(txMock).begin();
        verify(txMock).commit();
    }

    @Test
    @DisplayName("login() throws AuthException when no such admin found.")
    void login_shouldThrowAuthenticationException_whenNoSuchAdmin() {

        AdminFormDTO dto = new AdminFormDTO("noSuch", "pw");
        when(adminRepositoryMock.findByUsername(eq("nosuch"), eq(emMock))).thenReturn(Optional.empty());

        try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy( () -> service.login(dto))
                    .isExactlyInstanceOf(AuthenticationException.class);
            jpaMock.verifyNoInteractions();
            verify(txMock).begin();
            verify(txMock, never()).commit();
        }
    }

    @Test
    @DisplayName("login() throws AuthException when password is wrong.")
    void login_shouldThrowAuthException_whenWrongPassword(){

        AdminFormDTO dto = new AdminFormDTO("validUser", "1234");

        Admin loginCommittedAdmin = createDefaultAdmin(3);


        when(adminRepositoryMock.findByUsername(anyString() , eq(emMock))).thenReturn(Optional.of(loginCommittedAdmin));

        when(passwordHasherMock.check(dto.getRawPassword(),loginCommittedAdmin.getPasswordHash())).thenReturn(false);

        assertThatException().isThrownBy(() -> service.login(dto))
                .isExactlyInstanceOf(AuthenticationException.class);

        verify(txMock).begin();
        verify(txMock, never()).commit();


    }



    @Test
    @DisplayName("login() throws ServiceException and rollback tx when unexpected exception occurs.")
    void login_shouldThrowServiceException() {

        AdminFormDTO dto = new AdminFormDTO("some", "pw");
        when(adminRepositoryMock.findByUsername(eq("some"), eq(emMock))).thenThrow(new RuntimeException());

        try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy(() -> service.login(dto))
                    .isExactlyInstanceOf(ServiceException.class)
                    .withMessage("Giriş yapılırken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");
            jpaMock.verify(() -> JPAUtil.rollBackTransaction(txMock), times(1));
            verify(txMock).begin();
            verify(txMock, never()).commit();
        }
    }

    @Test
    @DisplayName("getAdmins() successfully returns List<AdminViewDTO>.")
    void getAdmins_success_shouldReturnList(){

        Admin a1 = new Admin("UserOne", hashedPassword);
        Admin a2 = new Admin("UserTwo", hashedPassword);

        when(adminRepositoryMock.getAll(eq(emMock))).thenReturn(List.of(a1, a2));

        List<AdminViewDTO> result = service.getAdmins();

        assertThat(result.size())
                .isEqualTo(2);

        assertThat(result.get(0).getUsername())
                .isEqualTo("userone");

        assertThat(result.get(1).getUsername())
                .isEqualTo("usertwo");


        verify(txMock, never()).begin();
        verify(txMock, never()).commit();
    }

    @Test
    @DisplayName("getAdmins() throws ServiceException when unexpected exception occurs.")
    void getAdmins_shouldThrowServiceException() {
        when(adminRepositoryMock.getAll(eq(emMock))).thenThrow(new RuntimeException());
        assertThatException().isThrownBy( () -> service.getAdmins())
                .isExactlyInstanceOf(ServiceException.class)
                .withMessage("Admin bilgileri yüklenirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");
    }

    @Test
    @DisplayName("deleteAdmin() successfully deletes.")
    void deleteAdmin_success() {

        int adminId = 5;

        Optional<Admin> adminOpt = Optional.of( createDefaultAdmin(adminId) );

        when(adminRepositoryMock.findByUsername(eq("admin"),eq(emMock))).thenReturn(adminOpt);
        doNothing().when(adminRepositoryMock).delete(eq(adminId), eq(emMock));
        assertThatNoException().isThrownBy( () -> service.deleteAdmin("admin"));
        verify(txMock).begin();
        verify(txMock).commit();
    }



    @Test
    @DisplayName("deleteAdmin() throws IllegalArgumentException when there is no such username found to delete.")
    void deleteAdmin_shouldThrowIllegalArgumentException() {

        try(MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {

            when(adminRepositoryMock.findByUsername(eq("nonexistent"),eq(emMock))).thenReturn(Optional.empty());

            assertThatException().isThrownBy( () -> service.deleteAdmin("nonExistent"))
                    .isExactlyInstanceOf(IllegalArgumentException.class)
                    .withMessage("Silmek istediğiniz admin bulunamadı!");
            jpaMock.verify(() -> JPAUtil.rollBackTransaction(txMock), times(1));
            verify(txMock).begin();
            verify(txMock, never()).commit();
        }


    }

    @Test
    @DisplayName("deleteAdmin() throws ServiceException when unexpected exception occurs.")
    void deleteAdmin_shouldThrowServiceException() {

        Optional<Admin> adminOpt = Optional.of( createDefaultAdmin(2));

        when(adminRepositoryMock.findByUsername(anyString(),eq(emMock))).thenReturn(adminOpt);
        doThrow(new RuntimeException()).when(adminRepositoryMock).delete(anyInt(), eq(emMock));
        try (MockedStatic<JPAUtil> jpaMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy( () -> service.deleteAdmin("admin") )
                    .isExactlyInstanceOf(ServiceException.class)
                    .withMessage("Admin silme işlemi sırasında teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

            jpaMock.verify( () -> JPAUtil.rollBackTransaction(txMock), times(1));
            verify(txMock).begin();
            verify(txMock, never()).commit();
        }
    }

    @Test
    @DisplayName("getAdminCount() successfully returns long value.")
    void getAdminCount_success_returnsValue() {

        when(adminRepositoryMock.count(eq(emMock))).thenReturn(42L);
        long count = service.getAdminCount();
        assertThat(count).isEqualTo(42L);
        verify(txMock, never()).begin();
        verify(txMock, never()).commit();
    }

    @Test
    @DisplayName("getAdminCount() throws ServiceException when unexpected exception occurs.")
    void getAdminCount_whenException_thenThrowsServiceException() {

        when(adminRepositoryMock.count(eq(emMock))).thenThrow(new RuntimeException());
        assertThatException().isThrownBy(() -> service.getAdminCount())
                .isExactlyInstanceOf(ServiceException.class)
                .withMessage("Admin sayısı yüklenirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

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
