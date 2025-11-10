package com.avalansheee.patient_reminder_logger.service.admin;



import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import com.avalansheee.patient_reminder_logger.repository.admin.IAdminRepository;
import com.avalansheee.patient_reminder_logger.security.PasswordHasher;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;
import jakarta.persistence.*;
import org.hibernate.exception.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdminServiceImpl implements IAdminService {


private final IAdminRepository adminRepository;
private final EntityManagerFactory emf;
private final PasswordHasher passwordHasher;

    public AdminServiceImpl(EntityManagerFactory emf, IAdminRepository adminRepository, PasswordHasher passwordHasher) {
        this.emf = emf;
        this.adminRepository = adminRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void register(AdminFormDTO adminFormDTO) {

        String rawPassword = adminFormDTO.getRawPassword();

        if(rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Şifre boş bırakılamaz!");
        }
        if(rawPassword.length() < 5) {
            throw new IllegalArgumentException("Güvenlik için şifre en az 5 karakter olmalıdır!");
        }

        String hashedPassword = passwordHasher.hash(adminFormDTO.getRawPassword());
        Admin candidateAdmin = new Admin(adminFormDTO.getUsername(), hashedPassword);


        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {

            tx = em.getTransaction();
            tx.begin();


            adminRepository.save(candidateAdmin, em);

            tx.commit();
        } catch (ConstraintViolationException cve) {
            throw new DuplicateAdminException();
        } catch (RuntimeException re) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Admin eklenirken");
        }

    }


    @Override
    public boolean login(AdminFormDTO adminFormDTO) {

        String normalizedUsername = adminFormDTO.getUsername().trim().toLowerCase();
        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {

            em.setFlushMode(FlushModeType.COMMIT);

            tx = em.getTransaction();
            tx.begin();

            Optional<Admin> adminOpt = adminRepository.findByUsername(normalizedUsername, em);

            adminOpt.ifPresentOrElse(admin -> {  // if admin is present ( Consumer parameter of ifPresentOrElse() )
                if (!passwordHasher.check(adminFormDTO.getRawPassword(),admin.getPasswordHash())) {
                    throw new AuthenticationException();}
                adminRepository.updateLastLogin(admin.getId(), LocalDateTime.now() ,em);
                em.detach(admin);
                }
            , ()-> { throw new AuthenticationException();});  // if admin is not present on adminOpt ( Runnable parameter of ifPresentOrElse() )


            tx.commit();
            return true;
        } catch (AuthenticationException ae) {
            throw ae;
        } catch (RuntimeException re) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Giriş yapılırken");
        }

    }

    @Override
    public List<AdminViewDTO> getAdmins() {
        try(EntityManager em =  emf.createEntityManager()){
            List<Admin> admins = adminRepository.getAll(em);
            return admins.stream().map(admin -> new AdminViewDTO(
                    admin.getUsername(),
                    admin.getCreatedAt(),
                    admin.getLastLogin())).collect(Collectors.toList());
        }catch (RuntimeException re) {
            throw new ServiceException("Admin bilgileri yüklenirken");
        }
    }

    @Override
    public void deleteAdmin(String username) {


        String normalizedUsername = username.toLowerCase().trim();
        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            Optional<Admin> toBeDeletedOpt = adminRepository.findByUsername(normalizedUsername, em);
            toBeDeletedOpt.ifPresentOrElse(admin -> {
                        adminRepository.delete(admin.getId(), em);
                    },
                    () -> {
                        throw new IllegalArgumentException("Silmek istediğiniz admin bulunamadı!");
                    });

            tx.commit();
        } catch (IllegalArgumentException ire) {
            JPAUtil.rollBackTransaction(tx);
            throw ire;
        } catch (RuntimeException re) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Admin silme işlemi sırasında");
        }

    }

    @Override
    public long getAdminCount() {
        try(EntityManager em =  emf.createEntityManager()){
            return adminRepository.count(em);
        }catch(RuntimeException re){
            throw new ServiceException("Admin sayısı yüklenirken");
        }
    }
}
