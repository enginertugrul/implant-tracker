package com.enginertugrul.implant_tracker.ui.util;

import com.enginertugrul.implant_tracker.exception.ConfigurationException;
import javafx.application.HostServices;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

/**
 * Shows Turkish dialogs for problems that stop the application from starting.
 *
 * <p>Covers config file problems and database connection problems. Every dialog names the config file and, when its
 * folder exists, offers a button that opens the folder.
 *
 * <p><b>This class is not thread-safe. Call its methods only on the JavaFX application thread.</b>
 *
 * @see ConfigurationException
 * @see JavaFXUtil#popAppCrashAlert()
 */
public final class StartupErrorAlert {

    private static final int MYSQL_NO_DATABASE_ACCESS = 1044;
    private static final int MYSQL_UNKNOWN_DATABASE = 1049;

    private static final String ERROR_HEADER = "Uygulama başlatılamadı";
    private static final ButtonType OPEN_FOLDER = new ButtonType("Klasörü Aç", ButtonBar.ButtonData.LEFT);
    private static final ButtonType CLOSE = new ButtonType("Kapat", ButtonBar.ButtonData.CANCEL_CLOSE);

    private StartupErrorAlert() {
    }

    /**
     * Explains a config file problem and waits until the user closes the dialog.
     *
     * @param error           the problem to explain; must not be {@code null}
     * @param templateCreated {@code true} if a missing file was just created from the template
     * @param hostServices    opens the config folder; must not be {@code null}
     */
    public static void showConfigError(ConfigurationException error, boolean templateCreated,
                                       HostServices hostServices) {
        String message = switch (error.getReason()) {
            case FILE_NOT_FOUND -> templateCreated
                    ? "Veritabanı ayar dosyası oluşturuldu. Lütfen dosyadaki boş alanları doldurup uygulamayı yeniden başlatınız."
                    : "Veritabanı ayar dosyası bulunamadı ve oluşturulamadı. Bu klasöre yazma izniniz olmayabilir.";
            case UNREADABLE_FILE ->
                    "Veritabanı ayar dosyası okunamadı. Dosyaya erişim izniniz olmayabilir veya dosya UTF-8 olarak kaydedilmemiş olabilir.";
            case MISSING_VALUES ->
                    "Veritabanı ayar dosyasında eksik değerler var: \n" + String.join(",\n", error.getMissingKeys())
                            + ". \n\nLütfen dosyayı doldurup uygulamayı yeniden başlatınız.";
        };

        if (templateCreated) {
            show(Alert.AlertType.INFORMATION, "İlk kurulum", message, error.getConfigPath(), hostServices);
        } else {
            show(Alert.AlertType.ERROR, ERROR_HEADER, message, error.getConfigPath(), hostServices);
        }
    }

    /**
     * Explains a failed startup and waits until the user closes the dialog.
     *
     * <p>Known database connection problems get a specific message. Every other failure shows the general crash alert.
     *
     * @param error        the failure; must not be {@code null}
     * @param configPath   the absolute path of the config file; must not be {@code null}
     * @param hostServices opens the config folder; must not be {@code null}
     */
    public static void showStartupFailure(Throwable error, Path configPath, HostServices hostServices) {
        describeDatabaseError(error).ifPresentOrElse(
                message -> show(Alert.AlertType.ERROR, ERROR_HEADER, message, configPath, hostServices),
                JavaFXUtil::popAppCrashAlert);
    }

    private static Optional<String> describeDatabaseError(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException) {
                return describe(sqlException);
            }
        }
        return Optional.empty();
    }

    private static Optional<String> describe(SQLException error) {
        String sqlState = Objects.requireNonNullElse(error.getSQLState(), "");
        int errorCode = error.getErrorCode();

        // SQLState class 08: the server could not be reached. Class 28: wrong user name or password.
        if (sqlState.startsWith("08")) {
            return Optional.of("MySQL sunucusuna bağlanılamadı. Lütfen MySQL'in çalıştığını ve ayar dosyasındaki db.url değerini kontrol ediniz.");
        }
        if (sqlState.startsWith("28")) {
            return Optional.of("MySQL kullanıcı adı veya şifresi hatalı. Lütfen ayar dosyasındaki db.user ve db.password değerlerini kontrol ediniz.");
        }
        if (errorCode == MYSQL_NO_DATABASE_ACCESS || errorCode == MYSQL_UNKNOWN_DATABASE) {
            return Optional.of("Veritabanı bulunamadı veya bu kullanıcının erişim yetkisi yok. Lütfen ayar dosyasındaki db.url ve db.user değerlerini kontrol ediniz.");
        }
        return Optional.empty();
    }

    private static void show(Alert.AlertType type, String header, String message, Path configPath,
                             HostServices hostServices) {
        Path folder = configPath.getParent();

        Alert alert = new Alert(type, message + "\n\nDosya: " + configPath, CLOSE);
        alert.setTitle("Implant Takibi");
        alert.setHeaderText(header);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE); // Keeps long messages from being cut off.
        if (Files.isDirectory(folder)) {
            alert.getButtonTypes().addFirst(OPEN_FOLDER);
        }

        alert.showAndWait()
                .filter(OPEN_FOLDER::equals)
                .ifPresent(button -> hostServices.showDocument(folder.toUri().toString()));
    }
}