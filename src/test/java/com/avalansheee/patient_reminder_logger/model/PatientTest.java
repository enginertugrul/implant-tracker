package com.avalansheee.patient_reminder_logger.model;


import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.assertThatNoException;

class PatientTest {

    private final String validCitizenNumber = "12345678901";
    private final String validFullName = "John Doe";
    private final String validPhoneNumber = "9871239821";

    @Test
    void shouldThrowException_whenCitizenNumberIsInvalid(){
        assertThatException()
                .isThrownBy( ()-> new Patient("123",validFullName,validPhoneNumber))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Geçersiz TC kimlik numarası. TC kimlik numarası 11 haneli olmalıdır.");

        assertThatException().isThrownBy( ()-> new Patient("ASDsdsa",validFullName,validPhoneNumber))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Geçersiz TC kimlik numarası. TC kimlik numarası 11 haneli olmalıdır.");
    }

    @Test
    void shouldThrowException_whenFullNameIsInvalid(){
        assertThatException()
                .isThrownBy( ()-> new Patient(validCitizenNumber,"   ",validPhoneNumber))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("İsim boş bırakılamaz!");
        assertThatException()
                .isThrownBy( ()-> new Patient(validCitizenNumber,null,validPhoneNumber))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("İsim boş bırakılamaz!");

        assertThatException()
                .isThrownBy(()-> new Patient(validCitizenNumber,"x".repeat(61),validPhoneNumber))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Tam isim 60 karakterden uzun olamaz!");

        assertThatException()
                .isThrownBy(()-> new Patient(validCitizenNumber,"xx",validPhoneNumber))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Hasta tam ismi 2 karakterden fazla olmalıdır!");

    }

    @Test
    void shouldThrowException_whenPhoneNumberIsInvalid(){
        assertThatException()
                .isThrownBy(()-> new Patient(validCitizenNumber,validFullName,"123456"))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Geçersiz telefon numarası. Telefon numarası 10 haneli olmalıdır.");
    }

    @Test
    void shouldCreatePatient_whenInputIsValid() {
        assertThatNoException().isThrownBy( ()-> new Patient(validCitizenNumber,validFullName,validPhoneNumber));
    }


}