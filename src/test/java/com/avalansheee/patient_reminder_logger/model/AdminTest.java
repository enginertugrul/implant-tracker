
package com.avalansheee.patient_reminder_logger.model;


import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;


class AdminTest {

    private final String validHash = "x".repeat(60);
    private final String validUsername = "admin";


    @Test
    void shouldThrowException_whenUsernameIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( ()-> new Admin(null, validHash))
                .withMessageContaining("Kullanıcı adı boş bırakılamaz!");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( () -> new Admin("  ", validHash))
                .withMessageContaining("Kullanıcı adı boş bırakılamaz!");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new Admin("abcd", validHash)) // insufficient length of username
                .withMessageContaining("Güvenlik için kullanıcı adı en az 5 karakter olmalıdır!");

    }


    @Test
    void shouldThrowException_whenPasswordIsInvalid() {

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( () -> new Admin( validUsername,null))
                .withMessageContaining("Şifre hashlenemedi! Lütfen yazılım sağlayıcınıza danışınız...");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( () -> new Admin( validUsername,"  "))
                .withMessageContaining("Şifre hashlenemedi! Lütfen yazılım sağlayıcınıza danışınız...");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy( () -> new Admin( validUsername, "8_$qWeasDsS@1as#YRs"))  // insufficient length of hash
                .withMessageContaining("Yetersiz/eksik şifre hash'leme. Lütfen yazılım sağlayıcınıza danışınız...");
    }


    @Test
    void shouldCreateAdmin_whenInputIsValid() {
        assertThatNoException().isThrownBy( () -> new Admin(validUsername, validHash));
    }


}