package com.avalansheee.patient_reminder_logger.model;


import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PatientTest {

    private final String validCitizenNumber = "12345678901";
    private final String validFullName = "John Doe";
    private final String validPhoneNumber = "9871239821";



    @Test
    void shouldThrowException_whenCitizenNumberIsInvalid(){

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Patient("123",validFullName,validPhoneNumber))
                .withMessageContaining("Geçersiz TC kimlik numarası. TC kimlik numarası 11 haneli olmalıdır.");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Patient("ASDsdsa",validFullName,validPhoneNumber))
                .withMessageContaining("Geçersiz TC kimlik numarası. TC kimlik numarası 11 haneli olmalıdır.");
    }


    @Test
    void shouldThrowException_whenFullNameIsInvalid(){

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Patient(validCitizenNumber,"   ",validPhoneNumber))
                .withMessageContaining("İsim boş bırakılamaz!");
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Patient(validCitizenNumber,null,validPhoneNumber))
                .withMessageContaining("İsim boş bırakılamaz!");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(()-> new Patient(validCitizenNumber,"x".repeat(61),validPhoneNumber))
                .withMessageContaining("Tam isim 60 karakterden uzun olamaz!");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(()-> new Patient(validCitizenNumber,"xx",validPhoneNumber))
                .withMessageContaining("Hasta tam ismi 2 karakterden fazla olmalıdır!");

    }

    @Test
    void shouldThrowException_whenPhoneNumberIsInvalid(){
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(()-> new Patient(validCitizenNumber,validFullName,"123456"))
                .withMessageContaining("Geçersiz telefon numarası. Telefon numarası 10 haneli olmalıdır.");
    }

    @Test
    void shouldCreatePatient_whenInputIsValid() {
        assertThatNoException().isThrownBy( ()-> new Patient(validCitizenNumber,validFullName,validPhoneNumber));
    }


}