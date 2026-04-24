package com.enginertugrul.implant_tracker.config;

import com.enginertugrul.implant_tracker.di.ServiceLocator;
import com.enginertugrul.implant_tracker.repository.admin.AdminRepositoryImpl;
import com.enginertugrul.implant_tracker.repository.admin.IAdminRepository;
import com.enginertugrul.implant_tracker.repository.appointment.AppointmentRepositoryImpl;
import com.enginertugrul.implant_tracker.repository.appointment.IAppointmentRepository;
import com.enginertugrul.implant_tracker.repository.patient.IPatientRepository;
import com.enginertugrul.implant_tracker.repository.patient.PatientRepositoryImpl;
import com.enginertugrul.implant_tracker.security.JBCryptPasswordHasher;
import com.enginertugrul.implant_tracker.security.PasswordHasher;
import com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl;
import com.enginertugrul.implant_tracker.service.admin.IAdminService;
import com.enginertugrul.implant_tracker.service.appointment.AppointmentServiceImpl;
import com.enginertugrul.implant_tracker.service.appointment.IAppointmentService;
import com.enginertugrul.implant_tracker.service.patient.IPatientService;
import com.enginertugrul.implant_tracker.service.patient.PatientServiceImpl;
import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import jakarta.persistence.EntityManagerFactory;

public class DependencyConfig {


    public static void configureDependencies(EntityManagerFactory emf) {

        TransactionRunner txRunner = new TransactionRunner(emf);

        IAdminRepository adminRepository = new AdminRepositoryImpl();
        PasswordHasher passwordHasher = new JBCryptPasswordHasher();
        IAdminService adminService = new AdminServiceImpl(txRunner, adminRepository, passwordHasher);

        IAppointmentRepository appointmentRepository = new AppointmentRepositoryImpl();
        IAppointmentService appointmentService = new AppointmentServiceImpl(txRunner, appointmentRepository);

        IPatientRepository patientRepository = new PatientRepositoryImpl();
        IPatientService patientService = new PatientServiceImpl(txRunner, patientRepository);


        ServiceLocator locator = ServiceLocator.getInstance();
        locator.registerService(IAdminService.class, adminService);
        locator.registerService(IAppointmentService.class, appointmentService);
        locator.registerService(IPatientService.class, patientService);
    }

}
