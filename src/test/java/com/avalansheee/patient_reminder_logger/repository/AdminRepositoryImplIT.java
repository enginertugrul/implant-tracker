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

import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class AdminRepositoryImplIT {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private EntityTransaction tx;
    private AdminRepositoryImpl underTest;
    private final String hashed = "x".repeat(60); // valid fake hash length

    @BeforeAll
    static void setUpBeforeClass(){
        emf = Persistence.createEntityManagerFactory("test");
    }

    @AfterAll
    static void closeTest() {
        if (emf != null) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp(){
        em = emf.createEntityManager();
        tx =  em.getTransaction();
        underTest = new AdminRepositoryImpl();
    }

    @AfterEach
    void tearDown(){
        if (em != null && em.isOpen()) {
            em.close();
        }
        if(tx != null && tx.isActive()){
            tx.rollback();
            System.out.println("rolling back the transaction");
        }
    }




    void createAdmins() {
        Admin a1 = new Admin("firstAdmin",hashed);
        Admin a2 = new Admin("admin",hashed);
        Admin a3 = new Admin("johndoe",hashed);
        tx.begin();

        em.persist(a1);
        em.persist(a2);
        em.persist(a3);

        tx.commit();
    }




    @Test
    void save_and_getAll() {

        createAdmins();

        tx.begin();
        Admin admin = new Admin("newadmin",hashed);
        underTest.save(admin,em);
        List<Admin> admins = underTest.getAll(em);

        assertThat(admins.stream().anyMatch(a -> a.getUsername().equals("newadmin"))).isTrue();
        assertThat(admins.size()).isEqualTo(4);

        em.createQuery("DELETE FROM Admin ").executeUpdate();
        tx.commit();
    }




    @Test
    void delete_and_count() {

        createAdmins();

        tx.begin();

        Optional<Admin> adminOpt = underTest.findByUsername("firstadmin",em);
        assertThat(adminOpt).isPresent();
        underTest.delete(adminOpt.get().getId(),em);

        long totalAdminCount = underTest.count(em);
        assertThat(totalAdminCount).isEqualTo(2);


        em.createQuery("DELETE FROM Admin ").executeUpdate();

        tx.commit();

    }



    @Test
    void deleteShouldThrowIllegalArgumentException() {

        assertThatException().isThrownBy(()-> {
                    tx.begin();
                    underTest.delete(99999,em);
                    tx.commit();
                })
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Silinecek olan admin bulunumadı!");

    }



    @Test
    void findShouldReturnEmptyOptional() {
        Optional<Admin> adminOpt = underTest.findByUsername("nonExistentAdmin",em);
        assertThat(adminOpt).isEmpty();
    }



    @Test
    void updateLastLoginShouldExecute() {
        createAdmins();
        tx.begin();
        Optional<Admin> adminOpt = underTest.findByUsername("johndoe",em);
        assertThat(adminOpt).isPresent();
        Admin admin = adminOpt.get();
        underTest.updateLastLogin(admin.getId(), LocalDateTime.of(2025,1,1,1,1,1),em);
        em.flush();
        em.detach(admin);

        Admin updatedAdmin = em.find(Admin.class,admin.getId());
        assertThat(updatedAdmin.getLastLogin()).isEqualTo(LocalDateTime.of(2025,1,1,1,1,1));

        em.createQuery("DELETE FROM Admin ").executeUpdate();

        tx.commit();

    }







}
