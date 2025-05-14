package com.avalansheee.patient_reminder_logger;

public class AppUtils {

    public static boolean isValidInput(Appointment appt) {

        if ((appt.getPhoneNumber().toString().isEmpty()) || !(appt.getPhoneNumber().toString().matches("\\d{10}")) ) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Hata", "İşlem tamamlanamadı", "Eksik bilgi girildi. Lütfen telefon numarasını 10 haneli giriniz");
            AlertManager.popUpAlert(alert);
            return false;
        }

        if ((appt.getTcNumber().toString().isEmpty()) || !(appt.getTcNumber().toString().matches("\\d{11}")) ) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Hata", "İşlem tamamlanamadı", "Eksik bilgi girildi. Lütfen TC numarasını 11 haneli giriniz");
            AlertManager.popUpAlert(alert);
            return false;
        }

        if (appt.getPatientNameSurname().isEmpty() || appt.getApptDescription().isEmpty() ||
            appt.getRecordDate() == null || appt.getPatientBirthDate().isEmpty() ||
            appt.getDoctorName() == null || appt.getImplantBrand() == null) {

            Alert alert = new Alert(Alert.AlertType.ERROR, "Hata", "İşlem tamamlanamadı", "Eksik bilgi girildi. Lütfen tüm alanları doldurunuz.");
            AlertManager.popUpAlert(alert);
            return false;
        }

        return true;
    }

}
