package com.enginertugrul.implant_tracker.service.admin;



import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.exception.AuthenticationException;
import com.enginertugrul.implant_tracker.exception.DuplicateAdminException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminViewDTO;
import com.enginertugrul.implant_tracker.model.entity.Admin;
import com.enginertugrul.implant_tracker.repository.admin.IAdminRepository;
import com.enginertugrul.implant_tracker.security.PasswordHasher;
import jakarta.persistence.*;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Implements the {@link IAdminService} contract for admin account registration, authentication, retrieval, counting, and deletion.
 * <p>
 * Coordinates persistence via {@link com.enginertugrul.implant_tracker.repository.admin.IAdminRepository} and transactional
 * boundaries via {@link com.enginertugrul.implant_tracker.transaction.TransactionRunner}, while delegating password hashing
 * and verification to {@link com.enginertugrul.implant_tracker.security.PasswordHasher}.
 * <p>
 * Translates persistence-layer uniqueness violations into {@link com.enginertugrul.implant_tracker.exception.DuplicateAdminException}
 * and wraps unexpected failures in {@link com.enginertugrul.implant_tracker.exception.ServiceException}, consistent with the
 * interface contract.
 *
 * @implNote The implementation executes repository calls inside {@code TransactionRunner} callbacks, uses {@code PasswordHasher}
 * to hash and verify credentials, and logs operational outcomes with {@link org.slf4j.Logger}.
 * @see IAdminService
 * @see com.enginertugrul.implant_tracker.repository.admin.IAdminRepository
 * @see com.enginertugrul.implant_tracker.transaction.TransactionRunner
 * @see com.enginertugrul.implant_tracker.security.PasswordHasher
 */
public class AdminServiceImpl implements IAdminService {


    private final IAdminRepository adminRepository;
    private final TransactionRunner txRunner;
    private final PasswordHasher passwordHasher;


    private static final Logger LOGGER = LoggerFactory.getLogger(AdminServiceImpl.class);


    public AdminServiceImpl(TransactionRunner txRunner, IAdminRepository adminRepository, PasswordHasher passwordHasher) {
        this.txRunner = txRunner;
        this.adminRepository = adminRepository;
        this.passwordHasher = passwordHasher;
    }



    /**
     * {@inheritDoc}
     */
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

        try {
            txRunner.executeInTransaction(em -> {
                Admin candidateAdmin = new Admin(adminFormDTO.getUsername(), hashedPassword);
                adminRepository.save(candidateAdmin,em);
                em.flush();
                LOGGER.info("Admin with username: {} registered successfully!", candidateAdmin.getUsername());
                return null;
            });


        } catch (ConstraintViolationException cve) {
            throw new DuplicateAdminException();
        } catch (RuntimeException re) {
            LOGGER.error("Failed to register admin: {} ", adminFormDTO.getUsername(), re);
            throw new ServiceException("Admin eklenirken");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public boolean login(AdminFormDTO adminFormDTO) {

        String normalizedUsername = adminFormDTO.getUsername().trim().toLowerCase();

        try {

            boolean result = txRunner.executeInTransaction(em -> {
                em.setFlushMode(FlushModeType.COMMIT);

                Admin admin = adminRepository.findByUsername(normalizedUsername, em)
                        .orElseThrow(AuthenticationException::new);

                if (!passwordHasher.check(adminFormDTO.getRawPassword(), admin.getPasswordHash())) {
                    throw new AuthenticationException();
                } // if password does not match

                adminRepository.updateLastLogin(admin.getId(), LocalDateTime.now(), em);
                em.detach(admin);

                return true;
            });

            LOGGER.info("Admin with username: '{}' logged in.", normalizedUsername);
            return result;

        } catch (AuthenticationException ae) {
            throw ae;
        } catch (RuntimeException re) {
            LOGGER.error("Failed to login admin with username: {} ", adminFormDTO.getUsername(), re);
            throw new ServiceException("Giriş yapılırken");
        }
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public List<AdminViewDTO> getAdmins() {

        try {
            return txRunner.executeReadOnly( em -> adminRepository.getAll(em).stream()
                    .map(admin -> new AdminViewDTO(
                            admin.getUsername(),
                            admin.getCreatedAt(),
                            admin.getLastLogin())).collect(Collectors.toList())
            );


        }catch (RuntimeException re) {
            LOGGER.error("Failed to retrieve admin data.");
            throw new ServiceException("Admin bilgileri yüklenirken" , re);
        }
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteAdmin(String username) {


        String normalizedUsername = username.toLowerCase().trim();

        try {

            txRunner.executeInTransaction(em -> {

                Admin admin = adminRepository.findByUsername(normalizedUsername, em)
                        .orElseThrow( ()-> {
                            LOGGER.warn("Admin to be deleted: '{}' not found.", normalizedUsername);
                            return new IllegalArgumentException("Silmek istediğiniz admin bulunamadı!");
                        });
                adminRepository.delete(admin,em);

                return null;
            });

            LOGGER.info("Admin with username: '{}' deleted.", normalizedUsername);

        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (RuntimeException re) {
            LOGGER.error("Failed to delete admin: {} .", normalizedUsername , re);
            throw new ServiceException("Admin silme işlemi sırasında");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public long getAdminCount() {
        try{
            return txRunner.executeReadOnly(adminRepository::count);
        }catch(RuntimeException re){
            LOGGER.error("Failed to count admins.");
            throw new ServiceException("Admin sayısı yüklenirken" , re);
        }
    }
}
