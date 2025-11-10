
package com.avalansheee.patient_reminder_logger.model;


import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.assertThatNoException;


class AdminTest {

    private final String validHash = "x".repeat(60);
    private final String validUsername = "admin";


    @Test
    void shouldThrowException_whenUsernameIsInvalid() {

        assertThatException().isThrownBy( ()-> new Admin(null, validHash))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Kullanıcı adı boş bırakılamaz!");

        assertThatException().isThrownBy( () -> new Admin("  ", validHash))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Kullanıcı adı boş bırakılamaz!");

        assertThatException().isThrownBy(() -> new Admin("abcd", validHash)) // insufficient length of username
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Güvenlik için kullanıcı adı en az 5 karakter olmalıdır!");

    }


    @Test
    void shouldThrowException_whenPasswordIsInvalid() {

        assertThatException().isThrownBy( () -> new Admin( validUsername,null))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Şifre hashlenemedi! Lütfen yazılım sağlayıcınıza danışınız...");

        assertThatException().isThrownBy( () -> new Admin( validUsername,"  "))
                .withMessage("Şifre hashlenemedi! Lütfen yazılım sağlayıcınıza danışınız...");

        assertThatException().isThrownBy( () -> new Admin( validUsername, "8_$qWeasDsS@1as#YRs"))  // insufficient length of hash
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .withMessage("Yetersiz/eksik şifre hash'leme. Lütfen yazılım sağlayıcınıza danışınız...");
    }


    @Test
    void shouldCreateAdmin_whenInputIsValid() {
        assertThatNoException().isThrownBy( () -> new Admin(validUsername, validHash));
    }


}