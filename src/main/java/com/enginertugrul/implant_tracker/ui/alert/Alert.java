package com.enginertugrul.implant_tracker.ui.alert;

import lombok.Getter;


/**
 * Immutable alert data carrier for UI dialogs in the application.
 * <p>
 * Instances hold the {@link com.enginertugrul.implant_tracker.ui.alert.AlertType} and localized text that
 * {@code com.enginertugrul.implant_tracker.controller.alert.AlertController} consumes in
 * {@code com.enginertugrul.implant_tracker.controller.alert.AlertController#setupAlertLabels(Alert)}.
 *
 * @implNote The constructor stores values without validation; {@code null} inputs are preserved and may surface
 * as {@code null} text in UI rendering.
 *
 * @see com.enginertugrul.implant_tracker.ui.alert.AlertType
 */
@Getter
public class Alert {

    private final AlertType alertType;
    private final String title;
    private final String header;
    private final String content;


    Alert(AlertType alertType, String title, String header, String content) {
        this.alertType = alertType;
        this.title = title;
        this.header = header;
        this.content = content;
    }

        public static class Builder {
        private final AlertType alertType;
        private String title;
        private String header;
        private String content;

        public Builder(AlertType alertType) {
            this.alertType = alertType;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder header(String header) {
            this.header = header;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Alert build() {
            return new Alert(alertType, title, header, content);
        }
    }

    /**
     * Predefined {@link Alert} factory methods for common UI scenarios.
     *
     * @implNote Templates embed Turkish UI strings and rely on concatenation for parameter substitution.
     */
    public static class Templates {

        public static Alert selectionError(String processName, String entity) {
            return new Builder(AlertType.ERROR)
                    .title("Hata")
                    .header(entity + " Seçilmedi")
                    .content("Lütfen " + processName + " işlemini gerçekleştirmek istediğiniz satırı tablodan seçiniz.")
                    .build();
        }

        public static Alert processFailed(String processName, String errorMessage) {
            return new Builder(AlertType.ERROR)
                    .title("Hata")
                    .header(processName + " İşlemi Başarısız")
                    .content(errorMessage)
                    .build();
        }

        public static Alert deleteConfirmation(String entity, String contentMessage) {
            return new Builder(AlertType.CONFIRMATION)
                    .title("Silme İşlemi")
                    .header(entity +" Kalıcı Olarak Silinecek")
                    .content(contentMessage)
                    .build();
        }

        public static Alert processSucceed(String processName,String processContent) {
            return new Builder(AlertType.APPROVED)
                    .title("Başarılı")
                    .header(processName + " İşlemi Gerçekleşti")
                    .content(processContent)
                    .build();
        }

    }


}

