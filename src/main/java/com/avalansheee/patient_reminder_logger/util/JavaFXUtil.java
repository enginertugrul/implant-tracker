package com.avalansheee.patient_reminder_logger.util;

import com.avalansheee.patient_reminder_logger.DatabaseConfig;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public class JavaFXUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaFXUtil.class);

    @Getter
    public static class ValidationData {
        private final Predicate<String> fieldPredicate;
        private final Optional<String> originalData;

        public ValidationData(Predicate<String> fieldPredicate, Optional<String> originalData) {
            this.fieldPredicate = fieldPredicate;
            this.originalData = originalData;
        }

    }


    public static List<Runnable> highlightInputForPredicates(HashMap<TextInputControl, ValidationData> inputControlValidationMap) {

        List<Runnable> listenersList = new ArrayList<>();

        for (TextInputControl key : inputControlValidationMap.keySet()) {

            ChangeListener<String> listener = (observableValue,oldValue , newValue) -> {

                key.getStyleClass().removeLast();

                if (inputControlValidationMap.get(key).getFieldPredicate().test(newValue)) {
                    key.getStyleClass().add("invalid-text-input");
                } else {

                    if (inputControlValidationMap.get(key).getOriginalData().isPresent() && !(inputControlValidationMap.get(key).getOriginalData().get().equals(newValue))) {
                        key.getStyleClass().add("changed-text-input");
                        return;
                    }

                    key.getStyleClass().add("valid-text-input");
                }
            };

            key.getStyleClass().removeLast();
            key.getStyleClass().add("initial-text-input");

            key.textProperty().addListener(listener);
            listenersList.add(()-> key.textProperty().removeListener(listener));
        }
        return listenersList;
    }


    public static void setNumericTextFormatter(TextField textField, int maxLength,boolean restrictZeroForInitial) {
        textField.setTextFormatter(new TextFormatter<>(c -> {
            String newText = c.getControlNewText();

            if (newText.matches("\\d{0," + maxLength + "}") ) {
                if (restrictZeroForInitial) {
                    return (newText.isEmpty() || newText.charAt(0) != '0') ? c : null;
                }
                    return c;
            } else {
                return null;
            }
        }));
    }



    public static String formatPhoneNumber(Long phoneNumber) {
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < phoneNumber.toString().length(); i++) {
            formatted.append(phoneNumber.toString().charAt(i));
            if ((i == 2 || i == 5 || i == 7) && i < phoneNumber.toString().length() - 1) {
                formatted.append(" ");
            }
        }
        return formatted.toString();
    }




    public static void setPhoneNumberFormatter(TextField textField) {
        final int MAX_DIGITS = 10;

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String oldText = change.getControlText();

            // Backspace just after a space -> also remove the previous digit
            if (change.isDeleted()
                    && change.getRangeStart() == change.getRangeEnd()
                    && change.getRangeStart() > 0) {
                int pos = change.getRangeStart();
                if (oldText.charAt(pos - 1) == ' ') {
                    change.setRange(pos - 1, change.getRangeEnd());
                }
            }

            // Proposed text before our reformatting
            String proposed = change.getControlNewText();

            // Allow only digits in the value; formatting handled below
            String digits = proposed.replaceAll("\\D", "");
            if (digits.length() > MAX_DIGITS) {
                return null; // reject if exceeds max digits
            }

            // Deny if first digit is '0'
            if (!digits.isEmpty() && digits.charAt(0) == '0') {
                return null;
            }

            // Format as 3-3-2-2 with spaces: 123 456 78 90
            String formatted = formatAsPhone(digits);

            // Compute caret based on "number of digits before the caret" in proposed text
            int proposedCaret = change.getCaretPosition();
            int digitsBeforeCaret = countDigits(proposed.substring(0, Math.min(proposedCaret, proposed.length())));
            int newCaret = indexAfterNDigits(formatted, digitsBeforeCaret);

            // Replace the whole text with the formatted content
            change.setRange(0, oldText.length());
            change.setText(formatted);
            change.setCaretPosition(newCaret);
            change.setAnchor(newCaret);
            return change;
        };

        textField.setTextFormatter(new TextFormatter<>(filter));
    }

    private static String formatAsPhone(String digits) {
        int[] blocks = {3, 3, 2, 2};
        StringBuilder sb = new StringBuilder(digits.length() + 3);
        int idx = 0;
        for (int b = 0; b < blocks.length && idx < digits.length(); b++) {
            int take = Math.min(blocks[b], digits.length() - idx);
            if (take <= 0) break;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(digits, idx, idx + take);
            idx += take;
        }
        return sb.toString();
    }

    private static int countDigits(String s) {
        int c = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) c++;
        }
        return c;
    }

    // Returns the caret index in `formatted` right after the Nth digit (N can be 0..digitsCount)
    private static int indexAfterNDigits(String formatted, int n) {
        if (n <= 0) return 0;
        int count = 0;
        for (int i = 0; i < formatted.length(); i++) {
            if (Character.isDigit(formatted.charAt(i))) {
                count++;
                if (count == n) {
                    // Place caret right after this digit
                    return i + 1;
                }
            }
        }
        // If N exceeds digit count, caret goes to end
        return formatted.length();
    }


    public static void popAppCrashAlert() {
        String crashMessage = "Uygulama beklenmedik bir hatayla karşılaştı. Lütfen yazılım sağlayıcınızla iletişime geçiniz.";
        String contactEmail = "";

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("");
        alert.setHeaderText("Hata");


        try(InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            contactEmail = prop.getProperty("dev.email");
        } catch (IOException ioe) {
            LOGGER.error("Unable to load config.properties", ioe);
            alert.setContentText(crashMessage);
            alert.showAndWait();
        }

        alert.setContentText(crashMessage + "\n" + contactEmail);
        alert.showAndWait();
    }


    }

