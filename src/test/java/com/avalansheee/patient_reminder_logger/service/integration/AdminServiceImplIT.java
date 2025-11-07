package com.avalansheee.patient_reminder_logger.service.integration;

import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.repository.admin.AdminRepositoryImpl;
import com.avalansheee.patient_reminder_logger.repository.admin.IAdminRepository;
import com.avalansheee.patient_reminder_logger.security.JBCryptPasswordHasher;
import com.avalansheee.patient_reminder_logger.security.PasswordHasher;
import com.avalansheee.patient_reminder_logger.service.admin.AdminServiceImpl;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class AdminServiceImplIT {

    private static EntityManagerFactory emf;

    private static IAdminRepository adminRepo;
    private static PasswordHasher pwHasher;
    private static IAdminService adminService;

    @BeforeAll
    static void init() {
        emf = Persistence.createEntityManagerFactory("test");
        adminRepo = new AdminRepositoryImpl();
        pwHasher = new JBCryptPasswordHasher();
        adminService = new AdminServiceImpl(emf,adminRepo,pwHasher);
    }

    @AfterAll
    static void destroy() {
        if(emf != null) {
            emf.close();
        }
    }




    @BeforeEach
    void cleanDB() {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.createQuery("DELETE FROM Admin ").executeUpdate();
            tx.commit();
        } catch (RuntimeException re) {
            if(tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw re;
        }
    }

    @Test
    void register_login_and_getAdmins() {

        AdminFormDTO adminFormDTO = new AdminFormDTO("admin","admin123");
        assertThatNoException().isThrownBy( ()-> adminService.register(adminFormDTO));

        List<AdminViewDTO> admins = adminService.getAdmins();
        assertThat(admins.stream().anyMatch(adminViewDTO -> adminViewDTO.getUsername().equals("admin"))).isTrue();


        assertThatNoException().isThrownBy( ()-> adminService.login(adminFormDTO));

        assertThat(adminService.getAdmins().size()).isEqualTo(1);

    }



    @Test
    void register_count_delete() {

        AdminFormDTO adminFormDTO = new AdminFormDTO("Admin","admin123");
        assertThatNoException().isThrownBy( ()-> adminService.register(adminFormDTO));


        assertThat(adminService.getAdminCount()).isEqualTo(1);

        adminService.deleteAdmin(adminFormDTO.getUsername());
        assertThat(adminService.getAdminCount()).isEqualTo(0);

    }



    @Test
    void register_wrongInputs() {

        AdminFormDTO nullPswFormDTO = new AdminFormDTO("nullPsw", null);
        assertThatException().isThrownBy(() -> adminService.register(nullPswFormDTO))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Şifre boş bırakılamaz!");

        AdminFormDTO blankPswFormDTO = new AdminFormDTO("blankPsw", "   ");
        assertThatException().isThrownBy(()-> adminService.register(blankPswFormDTO))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Şifre boş bırakılamaz!");

        AdminFormDTO weakPswFormDTO = new AdminFormDTO("weakPsw", "1234");
        assertThatException().isThrownBy(() -> adminService.register(weakPswFormDTO))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Güvenlik için şifre en az 5 karakter olmalıdır!");


        // duplicate admin check
        AdminFormDTO adminFormDTO = new AdminFormDTO("Admin", "admin123");
        adminService.register(adminFormDTO);

        AdminFormDTO dupAdminFormDTO = new AdminFormDTO("AdmiN", "adminPassw");
        assertThatException().isThrownBy(() -> adminService.register(dupAdminFormDTO))
                .isExactlyInstanceOf(DuplicateAdminException.class);

    }

    @Test
    void login_delete_wrongInputs() {

        AdminFormDTO adminFormDTO = new AdminFormDTO("Admin","admin123");
        assertThatNoException().isThrownBy( ()-> adminService.register(adminFormDTO));

        AdminFormDTO nonExistentDTO = new AdminFormDTO("nonExistent", "nonExistent123");
        assertThatException().isThrownBy(() -> adminService.login(nonExistentDTO))
                .isExactlyInstanceOf(AuthenticationException.class);

        AdminFormDTO wrongPswDTO = new AdminFormDTO("admin", "wrongPsw123");
        assertThatException().isThrownBy(() -> adminService.login(wrongPswDTO))
                .isExactlyInstanceOf(AuthenticationException.class);

        assertThatException().isThrownBy( ()-> adminService.deleteAdmin(nonExistentDTO.getUsername()) )
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Silmek istediğiniz admin bulunamadı!");
    }

    @Test
    void unexpectedExceptions() {

        AdminFormDTO dto = new AdminFormDTO("WillThrow", "ServiceException");
        EntityManagerFactory brokenEmf = Persistence.createEntityManagerFactory("broken");
        IAdminService brokenService = new AdminServiceImpl(brokenEmf,adminRepo,pwHasher);
         // ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^ //
        // simulating a technical problem //

        brokenEmf.close();

        assertThatException().isThrownBy(() -> brokenService.register(dto))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy(brokenService::getAdmins)
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy(() -> brokenService.deleteAdmin(dto.getUsername()))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy(brokenService::getAdminCount)
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy(() -> brokenService.login(dto))
                .isExactlyInstanceOf(ServiceException.class);

    }






}
