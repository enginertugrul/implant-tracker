package com.enginertugrul.implant_tracker.config;

import com.enginertugrul.implant_tracker.exception.ConfigurationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.*;


class AppConfigTest {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/implant_tracker";
    private static final String DB_USER = "test_user";
    private static final String DB_PASSWORD = "gizli-şifre";

    @TempDir
    private Path tempDir;

    private Path configFile;


    @BeforeEach
    void setUp() {
        configFile = tempDir.resolve("config.properties");
    }


    @Nested
    @DisplayName("Finding the config file")
    class FindFileTests {

        // Written out instead of using AppConfig.CONFIG_PATH_PROPERTY, because pom.xml depends on this exact name.
        private static final String PATH_PROPERTY = "implant.config";

        private String originalPath;

        @BeforeEach
        void rememberPathProperty() {
            originalPath = System.getProperty(PATH_PROPERTY);
        }

        @AfterEach
        void restorePathProperty() {
            if (originalPath == null) {
                System.clearProperty(PATH_PROPERTY);
            } else {
                System.setProperty(PATH_PROPERTY, originalPath);
            }
        }


        @Test
        @DisplayName("Should load the file named by the system property and return it from get() and find()")
        void shouldLoadFileFromSystemProperty() throws IOException {
            writeValidConfig();
            System.setProperty(PATH_PROPERTY, configFile.toString());

            AppConfig config = AppConfig.load();

            assertThat(config.path()).isEqualTo(configFile);
            assertThat(config.dbUser()).isEqualTo(DB_USER);
            assertThat(AppConfig.get()).isSameAs(config);
            assertThat(AppConfig.find()).containsSame(config);
        }


        @Test
        @DisplayName("Should prefer the override to the default path")
        void shouldPreferOverride() {
            Path defaultPath = tempDir.resolve("default.properties");

            assertThat(AppConfig.resolvePath(configFile.toString(), defaultPath)).isEqualTo(configFile);
        }


        @Test
        @DisplayName("Should resolve a relative override against the working directory")
        void shouldResolveRelativeOverride() {
            Path defaultPath = tempDir.resolve("default.properties");

            assertThat(AppConfig.resolvePath("config.properties", defaultPath))
                    .isEqualTo(Path.of("").toAbsolutePath().resolve("config.properties"));
        }


        @Test
        @DisplayName("Should use the default path when the override is null or blank")
        void shouldUseDefaultPath_whenOverrideIsMissing() {
            Path defaultPath = tempDir.resolve("default.properties");

            assertThat(AppConfig.resolvePath(null, defaultPath)).isEqualTo(defaultPath);
            assertThat(AppConfig.resolvePath("  ", defaultPath)).isEqualTo(defaultPath);
        }
    }


    @Nested
    @DisplayName("Reading the values")
    class ReadValuesTests {

        @Test
        @DisplayName("Should read all values as UTF-8")
        void shouldReadAllValues() throws IOException {
            writeConfig("db.url=" + DB_URL, "db.user=" + DB_USER, "db.password=" + DB_PASSWORD,
                    "dev.email=support@example.com");

            AppConfig config = AppConfig.read(configFile);

            assertThat(config.path()).isEqualTo(configFile);
            assertThat(config.dbUrl()).isEqualTo(DB_URL);
            assertThat(config.dbUser()).isEqualTo(DB_USER);
            assertThat(config.dbPassword()).isEqualTo(DB_PASSWORD);
            assertThat(config.devEmail()).contains("support@example.com");
        }


        @Test
        @DisplayName("Should keep trailing spaces in the password and remove them from the other values")
        void shouldKeepTrailingSpacesOnlyInPassword() throws IOException {
            writeConfig("db.url=" + DB_URL + "  ", "db.user=" + DB_USER + "  ", "db.password=" + DB_PASSWORD + "  ",
                    "dev.email=support@example.com  ");

            AppConfig config = AppConfig.read(configFile);

            assertThat(config.dbUrl()).isEqualTo(DB_URL);
            assertThat(config.dbUser()).isEqualTo(DB_USER);
            assertThat(config.dbPassword()).isEqualTo(DB_PASSWORD + "  ");
            assertThat(config.devEmail()).contains("support@example.com");
        }


        @Test
        @DisplayName("Should skip the byte order mark that some Windows editors write")
        void shouldSkipByteOrderMark() throws IOException {
            writeConfig("\uFEFFdb.url=" + DB_URL, "db.user=" + DB_USER, "db.password=" + DB_PASSWORD);

            assertThat(AppConfig.read(configFile).dbUrl()).isEqualTo(DB_URL);
        }


        @Test
        @DisplayName("Should return an empty email when dev.email is missing or blank")
        void shouldReturnEmptyEmail_whenMissingOrBlank() throws IOException {
            writeValidConfig();
            assertThat(AppConfig.read(configFile).devEmail()).isEmpty();

            writeConfig("db.url=" + DB_URL, "db.user=" + DB_USER, "db.password=" + DB_PASSWORD, "dev.email=  ");
            assertThat(AppConfig.read(configFile).devEmail()).isEmpty();
        }
    }


    @Nested
    @DisplayName("Reporting errors")
    class ErrorTests {

        @Test
        @DisplayName("Should report FILE_NOT_FOUND when the file does not exist")
        void shouldThrowException_whenFileIsMissing() {
            assertThatExceptionOfType(ConfigurationException.class)
                    .isThrownBy(() -> AppConfig.read(configFile))
                    .satisfies(ex -> {
                        assertThat(ex.getReason()).isEqualTo(ConfigurationException.Reason.FILE_NOT_FOUND);
                        assertThat(ex.getConfigPath()).isEqualTo(configFile);
                    });
        }


        @Test
        @DisplayName("Should report MISSING_VALUES with every required key that is missing or blank")
        void shouldThrowException_whenRequiredKeysAreMissing() throws IOException {
            writeConfig("db.url=" + DB_URL, "db.user=  ");

            assertThatExceptionOfType(ConfigurationException.class)
                    .isThrownBy(() -> AppConfig.read(configFile))
                    .satisfies(ex -> {
                        assertThat(ex.getReason()).isEqualTo(ConfigurationException.Reason.MISSING_VALUES);
                        assertThat(ex.getMissingKeys()).containsExactly("db.user", "db.password");
                    });
        }


        @Test
        @DisplayName("Should report UNREADABLE_FILE when the file is not valid UTF-8")
        void shouldThrowException_whenFileIsNotUtf8() throws IOException {
            Files.write(configFile, new byte[]{(byte) 0xC3, (byte) 0x28});

            assertThatExceptionOfType(ConfigurationException.class)
                    .isThrownBy(() -> AppConfig.read(configFile))
                    .satisfies(ex -> assertThat(ex.getReason())
                            .isEqualTo(ConfigurationException.Reason.UNREADABLE_FILE));
        }
    }


    @Nested
    @DisplayName("Creating the template")
    class TemplateTests {

        @Test
        @DisplayName("Should create the missing folder and a template without credentials")
        void shouldCreateTemplate() throws IOException {
            Path newFile = tempDir.resolve("ImplantTracker").resolve("config.properties");

            AppConfig.createTemplate(newFile);

            assertThat(newFile).isRegularFile();
            assertThatExceptionOfType(ConfigurationException.class)
                    .isThrownBy(() -> AppConfig.read(newFile))
                    .satisfies(ex -> assertThat(ex.getMissingKeys()).containsExactly("db.user", "db.password"));
        }


        @Test
        @DisplayName("Should never overwrite an existing file")
        void shouldNotOverwriteExistingFile() throws IOException {
            writeValidConfig();

            assertThatExceptionOfType(FileAlreadyExistsException.class)
                    .isThrownBy(() -> AppConfig.createTemplate(configFile));
            assertThat(AppConfig.read(configFile).dbPassword()).isEqualTo(DB_PASSWORD);
        }
    }


    @Nested
    @DisplayName("Protecting the password")
    class PasswordTests {

        @Test
        @DisplayName("Should leave the password out of toString()")
        void shouldHidePasswordInToString() throws IOException {
            writeValidConfig();

            assertThat(AppConfig.read(configFile).toString())
                    .contains(configFile.toString())
                    .doesNotContain(DB_PASSWORD);
        }


        @Test
        @DisplayName("Should leave the password out of the error message")
        void shouldHidePasswordInErrorMessage() throws IOException {
            writeConfig("db.url=" + DB_URL, "db.password=" + DB_PASSWORD);

            assertThatExceptionOfType(ConfigurationException.class)
                    .isThrownBy(() -> AppConfig.read(configFile))
                    .satisfies(ex -> assertThat(ex.toString()).contains("db.user").doesNotContain(DB_PASSWORD));
        }
    }


    private void writeValidConfig() throws IOException {
        writeConfig("db.url=" + DB_URL, "db.user=" + DB_USER, "db.password=" + DB_PASSWORD);
    }

    private void writeConfig(String... lines) throws IOException {
        Files.write(configFile, List.of(lines));
    }

}