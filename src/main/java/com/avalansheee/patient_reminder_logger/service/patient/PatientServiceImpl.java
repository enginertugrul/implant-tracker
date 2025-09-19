package com.avalansheee.patient_reminder_logger.service.patient;


import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

public class PatientServiceImpl implements IPatientService {

    private final EntityManagerFactory emf;
    private final IPatientRepository patientRepository;

    public PatientServiceImpl(EntityManagerFactory emf, IPatientRepository patientRepository) {
        this.emf = emf;
        this.patientRepository = patientRepository;
    }


    @Override
    public void createPatient(PatientFormDTO patientFormDTO) {


        long citizenNumber = Long.parseLong(patientFormDTO.getCitizenNumber());
        long phoneNumber = Long.parseLong(patientFormDTO.getPhoneNumber());

        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {

            tx = em.getTransaction();

            tx.begin();

            Patient newPatient = new Patient(citizenNumber, patientFormDTO.getFullName(), phoneNumber);

            patientRepository.save(newPatient, em);
            tx.commit();


        } catch (ConstraintViolationException cve) {
            throw new DuplicatePatientException("TC kimlik numarası: ` " + citizenNumber + " ` zaten kayıtlı.");
        }catch(IllegalArgumentException ie){
            throw ie;
        } catch (Exception e) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Hasta kaydedilirken");
        }


    }


    @Override
    public void deletePatient(int id) {

        EntityTransaction tx = null;
        try(EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            patientRepository.delete(id,em);
            tx.commit();
        }catch(Exception e){
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Hasta  silinirken");
        }

    }

    @Override
    public void updatePatient(PatientFormDTO updatedPatientDTO) {

        long citizenNumber = Long.parseLong(updatedPatientDTO.getCitizenNumber());
        long phoneNumber = Long.parseLong(updatedPatientDTO.getPhoneNumber());

        EntityTransaction tx = null;
        try(EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Patient updatedPatient = patientRepository.findByCitizenNumber(citizenNumber,em);
            updatedPatient.changePatientInfo(citizenNumber, updatedPatientDTO.getFullName(), phoneNumber);

            patientRepository.update(updatedPatient,em);
            tx.commit();

        }catch(IllegalArgumentException ie){
            throw ie;
        }
        catch(Exception e){
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Hasta güncelleme işlemi esnasında");
        }

    }

    @Override
    public Long getNumberOfPatients() {
        try(EntityManager em = emf.createEntityManager()) {
            return patientRepository.count(em);
        }catch (Exception e){
            throw new ServiceException("Hasta sayısı alınırken");
        }
    }


    @Override
    public List<PatientViewDTO> searchPatients(String search) {
        if (search.length() < 3) { // Prevent searches with less than 3 characters to avoid performance overload
            return null;
        }
        try (EntityManager em = emf.createEntityManager()) {
            List<Patient> patients = patientRepository.findBySearch(search, em);
            return patients.stream().map(patient ->
                    new PatientViewDTO(patient.getId(),
                            patient.getFullName(),
                            patient.getCitizenNumber(),
                            patient.getPhoneNumber())).toList();
        } catch (Exception e) {
            throw new ServiceException("Hasta arama işlemi sırasında");
        }
    }

    @Override
    public Patient getPatientById(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            return patientRepository.findById(id, em);
        } catch (Exception e) {
            throw new ServiceException("Hasta bilgisi alınırken");
        }
    }


}
