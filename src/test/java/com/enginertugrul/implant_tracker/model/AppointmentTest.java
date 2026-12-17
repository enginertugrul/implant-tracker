package com.enginertugrul.implant_tracker.model;


import com.enginertugrul.implant_tracker.model.entity.Appointment;
import com.enginertugrul.implant_tracker.model.entity.Patient;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class AppointmentTest {

    private final String validDescription = "Implant for tooth #4";
    private final LocalDate validRecordDate = LocalDate.now();
    private final String validDoctorName = "Doctor X";
    private final String validImplantBrand = "Brand X";
    private final LocalDate validScheduledDate = LocalDate.now().plusDays(12);
    private final Patient validPatient = new Patient("12345678901","John Doe","1234567890");


    @Test
    void description_shouldThrowException_whenInputIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment("  ", validRecordDate,validDoctorName,validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Açıklama boş bırakılamaz.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(null, validRecordDate,validDoctorName,validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Açıklama boş bırakılamaz.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment("x".repeat(256), validRecordDate,validDoctorName,validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Açıklama 255 karakterden fazla olmamaz.");

    }

    @Test
    void recordDate_shouldThrowException_whenInputIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, null,validDoctorName,validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Randevu tarihi seçilmedi.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, LocalDate.now().plusDays(1),validDoctorName,validImplantBrand,true,validScheduledDate,validPatient))
                .withMessageContaining("Henüz kayıt tarihine ulaşılmamış bir randevu için, 'Randevu Bilgisi Verildi' işaretlenemez.");
    }




    @Test
    void doctorName_shouldThrowException_whenInputIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,null,validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Doktor adı seçilmedi.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,"   ",validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Doktor adı seçilmedi.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,"x".repeat(51),validImplantBrand,false,validScheduledDate,validPatient))
                .withMessageContaining("Doktor adı 50 karakterden fazla olamaz.");


    }

    @Test
    void implantBrand_shouldThrowException_whenInputIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,validDoctorName,null,false,validScheduledDate,validPatient))
                .withMessageContaining("İmplant markası seçilmedi.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,validDoctorName,"   ",false,validScheduledDate,validPatient))
                .withMessageContaining("İmplant markası seçilmedi.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,validDoctorName,"x".repeat(51),false,validScheduledDate,validPatient))
                .withMessageContaining("İmplant markası 50 karakterden fazla olamaz.");

    }

    @Test
    void scheduledDate_shouldThrowException_whenInputIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,validDoctorName,validImplantBrand,false,null,validPatient))
                .withMessageContaining("Planlanan tarih boş bırakılamaz !");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,validDoctorName,validImplantBrand,false,validRecordDate.minusDays(1),validPatient))
                .withMessageContaining("Alarmlı randevular için; planladığınız tarih, randevu eklenme tarihinden sonra olmalıdır!");


        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate,validDoctorName,validImplantBrand,true,LocalDate.now().plusDays(1),validPatient))
                .withMessageContaining("Planlanan tarihi henüz gelmeyen randevu için 'Randevu Bilgisi Verildi' işaretlenemez! ");


    }

    @Test
    void status_shouldThrowException_whenInputIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Appointment(validDescription, validRecordDate , validDoctorName, validImplantBrand, null, validScheduledDate, validPatient))
                .withMessageContaining("Randevu bilgisi boş bırakılamaz!");

    }

    @Test
    void shouldCreateAppointment_whenInputsAreValid() {

        assertThatNoException().isThrownBy(()-> new Appointment(validDescription,validRecordDate,validDoctorName,validImplantBrand,false,validScheduledDate,validPatient));

        assertThatNoException().isThrownBy(()-> new Appointment(validDescription,validRecordDate,validDoctorName,validImplantBrand,true,validRecordDate.minusDays(1),validPatient));

        assertThatNoException().isThrownBy(()-> new Appointment(validDescription,validRecordDate,validDoctorName,validImplantBrand,false,LocalDate.now().plusDays(1),validPatient));

    }


    @Test
    void shouldCalculateRemaining() {
        Appointment appointment = new Appointment(validDescription,validRecordDate,validDoctorName,validImplantBrand,false,validScheduledDate,validPatient);
        assertThat(appointment.calculateRemainingForScheduleDate(LocalDate.now())).isEqualTo( (short) 12);

    }












}