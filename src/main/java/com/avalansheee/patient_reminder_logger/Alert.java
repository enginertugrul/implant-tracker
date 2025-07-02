package com.avalansheee.patient_reminder_logger;

public class Alert {

    private final AlertType alertType;
    private final String alertHeadline;
    private final String alertHeader;
    private final String alertContent;


    Alert(AlertType alertType, String alertHeadline, String alertHeader, String alertContent) {
        this.alertType = alertType;
        this.alertHeadline = alertHeadline;
        this.alertHeader = alertHeader;
        this.alertContent = alertContent;
    }



    public String getAlertHeadline() {
        return alertHeadline;
    }

    public String getAlertHeader() {
        return alertHeader;
    }

    public String getAlertContent() {
        return alertContent;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public static class Builder {
        private final AlertType alertType;
        private String alertHeadline;
        private String alertHeader;
        private String alertContent;

        public Builder(AlertType alertType) {
            this.alertType = alertType;
        }

        public Builder headline(String headline) {
            this.alertHeadline = headline;
            return this;
        }

        public Builder header(String header) {
            this.alertHeader = header;
            return this;
        }

        public Builder content(String content) {
            this.alertContent = content;
            return this;
        }

        public Alert build() {
            return new Alert(alertType, alertHeadline, alertHeader, alertContent);
        }
    }

    public static class Templates {

        public static Alert selectionError(String processName, String entity) {
            return new Builder(AlertType.ERROR)
                    .headline("Hata")
                    .header(entity + " Seçilmedi")
                    .content("Lütfen " + processName + " işlemini gerçekleştirmek istediğiniz satırı seçiniz.")
                    .build();
        }

        public static Alert invalidInput(String processName, String errorMessage) {
            return new Builder(AlertType.ERROR)
                    .headline("Eksik Bilgi")
                    .header(processName + " İşlemi Başarısız")
                    .content(errorMessage)
                    .build();
        }

        public static Alert deleteConfirmation(String patientName) {
            return new Builder(AlertType.CONFIRMATION)
                    .headline("Silme İşlemi")
                    .header("Randevu Silinmek Üzere !!!")
                    .content("'' " + patientName + " '' isimli hastanın seçtiğiniz randevusu tamamen silinecek, emin misiniz?")
                    .build();
        }

        public static Alert processSucceed(String processName,String patientName) {
            return new Builder(AlertType.APPROVED)
                    .headline("Başarılı")
                    .header(processName + " İşlemi Gerçekleşti")
                    .content("'' "+ patientName + " '' isimli hastanın " + processName + " işlemi başarıyla gerçekleşti.")
                    .build();
        }

    }


}

