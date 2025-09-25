package com.avalansheee.patient_reminder_logger.service.admin;



import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import com.avalansheee.patient_reminder_logger.repository.admin.IAdminRepository;
import com.avalansheee.patient_reminder_logger.utils.JPAUtil;
import jakarta.persistence.*;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdminServiceImpl implements IAdminService {


private final IAdminRepository adminRepository;
private final EntityManagerFactory emf;

    public AdminServiceImpl(EntityManagerFactory emf, IAdminRepository adminRepository) {
        this.emf = emf;
        this.adminRepository = adminRepository;
    }

    @Override
    public void register(AdminFormDTO adminFormDTO) {

        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {

            tx = em.getTransaction();
            tx.begin();

            Admin candidateAdmin = new Admin(adminFormDTO.getUsername(), adminFormDTO.getRawPassword());

            adminRepository.save(candidateAdmin, em);

            tx.commit();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (ConstraintViolationException cve) {
            throw new DuplicateAdminException("Kullanıcı adı zaten mevcut! Lütfen farklı bir kullanıcı adıyla kayıt olunuz.");
        } catch (Exception e) {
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
            if (adminOpt.isEmpty()) {
                throw new AuthenticationException();
            }

            Admin admin = adminOpt.get();


            admin.login(adminFormDTO.getRawPassword());
            adminRepository.updateLastLogin(admin.getId(), admin.getLastLogin() ,em);

            em.detach(admin);

            tx.commit();
            return true;
        } catch (IllegalArgumentException | AuthenticationException | DuplicateAdminException e) {
            throw e;
        } catch (Exception e) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Giriş yapılırken");
        }

    }

    @Override
    public List<AdminViewDTO> getAdmins() {
        try(EntityManager em =  emf.createEntityManager()){
            List<Admin> admins = adminRepository.getAll(em);
            return admins.stream().map(admin -> new AdminViewDTO(admin.getId(),
                    admin.getUsername(),
                    admin.getCreatedAt(),
                    admin.getLastLogin())).collect(Collectors.toList());
        }catch (Exception e) {
            throw new ServiceException("Admin bilgileri yüklenirken");
        }
    }

    @Override
    public void deleteAdmin(int id) {

        EntityTransaction tx = null;

        try(EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            adminRepository.delete(id,em);
            tx.commit();
        }catch(Exception e){
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Admin silme işlemi sırasında");
        }

    }

    @Override
    public long getAdminCount() {
        long adminCount;
        try(EntityManager em =  emf.createEntityManager()){
            adminCount = adminRepository.count(em);
        }catch(Exception e){
            throw new ServiceException("Admin sayısı yüklenirken");
        }
        return adminCount;
    }
}
