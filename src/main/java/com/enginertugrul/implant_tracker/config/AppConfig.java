package com.enginertugrul.implant_tracker.config;

import com.enginertugrul.implant_tracker.exception.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Holds the application settings read from the external {@code config.properties} file.
 *
 * <p>{@link #load()} finds, reads and validates the file once and stores the result; {@link #get()} returns it
 * afterwards. The file is looked up in this order:
 * <ul>
 *   <li>the path in the system property {@code implant.config}, for development and tests;</li>
 *   <li>on Windows, {@code %ProgramData%\ImplantTracker\config.properties}, shared by all accounts of the computer;</li>
 *   <li>elsewhere, {@code $XDG_CONFIG_HOME/implant-tracker/config.properties}, or
 *       {@code ~/.config/implant-tracker/config.properties} when {@code XDG_CONFIG_HOME} is unset, blank or
 *       relative.</li>
 * </ul>
 *
 * <p>The file is read as UTF-8, and a leading byte order mark (U+FEFF, written by some Windows editors) is skipped.
 * The keys {@code db.url}, {@code db.user} and {@code db.password} are required; {@code dev.email} is optional.
 *
 * @implNote Loading is an explicit call instead of a static initializer. A static initializer that throws becomes an
 * {@link ExceptionInInitializerError}, which {@code catch (Exception)} blocks miss, and every later access to the class
 * fails with {@link NoClassDefFoundError}. An explicit {@code load()} lets the caller catch
 * {@link ConfigurationException} and show a clear message. The class is not a record, because a record's generated
 * {@code toString()} would include the database password; {@link #toString()} shows only the file path.
 *
 * <p>Thread safety: instances are immutable, and the loaded instance is published through a {@code volatile} field, so
 * every thread that calls {@code get()} after {@code load()} has returned sees the complete instance.
 *
 * @see ConfigurationException
 */
public final class AppConfig {

    static final String CONFIG_PATH_PROPERTY = "implant.config";
    static final String KEY_DB_URL = "db.url";
    static final String KEY_DB_USER = "db.user";
    static final String KEY_DB_PASSWORD = "db.password";
    static final String KEY_DEV_EMAIL = "dev.email";

    private static final String FILE_NAME = "config.properties";
    private static final String TEMPLATE_RESOURCE = "/config.properties.example";
    private static final List<String> REQUIRED_KEYS = List.of(KEY_DB_URL, KEY_DB_USER, KEY_DB_PASSWORD);
    private static final int BYTE_ORDER_MARK = 0xFEFF;
    private static final Logger LOGGER = LoggerFactory.getLogger(AppConfig.class);

    private static volatile AppConfig instance;

    private final Path path;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final String devEmail;

    private AppConfig(Path path, String dbUrl, String dbUser, String dbPassword, String devEmail) {
        this.path = path;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.devEmail = devEmail;
    }

    /**
     * Finds, reads and validates the config file, and makes the result available through {@link #get()}.
     *
     * <p>Calling it again reads the file again and replaces the stored settings.
     *
     * @return the loaded settings; never {@code null}
     * @throws ConfigurationException if the file does not exist
     *         ({@link ConfigurationException.Reason#FILE_NOT_FOUND}), cannot be read or parsed
     *         ({@link ConfigurationException.Reason#UNREADABLE_FILE}), or has no value for a required key
     *         ({@link ConfigurationException.Reason#MISSING_VALUES})
     * @throws java.nio.file.InvalidPathException if the {@code implant.config} system property is not a valid path
     * @apiNote Call it once at startup, before any code calls {@code get()}. If it throws, previously stored settings,
     *          if any, stay unchanged.
     */
    public static AppConfig load() {
        Path path = resolvePath(System.getProperty(CONFIG_PATH_PROPERTY), defaultPath());
        AppConfig config = read(path);
        instance = config;
        LOGGER.info("Loaded configuration from {}", path);
        return config;
    }

    /**
     * Returns the settings stored by the last successful {@link #load()}.
     *
     * @return the loaded settings; never {@code null}
     * @throws IllegalStateException if {@code load()} has not completed successfully yet
     */
    public static AppConfig get() {
        AppConfig config = instance;
        if (config == null) {
            throw new IllegalStateException("AppConfig.load() has not completed successfully");
        }
        return config;
    }

    /**
     * Returns the settings stored by the last successful {@link #load()}, if there are any.
     *
     * @return the loaded settings, or an empty {@code Optional} if {@code load()} has not completed successfully yet
     * @apiNote Use it in code that can run before or without a loaded configuration, such as the crash alert. Everywhere
     *          else, use {@code get()}.
     */
    public static Optional<AppConfig> find() {
        return Optional.ofNullable(instance);
    }

    /**
     * Creates a config file with empty values at the given path, together with any missing parent folders.
     *
     * <p>An existing file is never overwritten.
     *
     * @param path the absolute path of the file to create; must not be {@code null}
     * @throws IOException if the file already exists, or the folder or file cannot be created
     */
    public static void createTemplate(Path path) throws IOException {
        try (InputStream template = AppConfig.class.getResourceAsStream(TEMPLATE_RESOURCE)) {
            if (template == null) {
                throw new FileNotFoundException("Config template is missing from the application: " + TEMPLATE_RESOURCE);
            }
            Files.createDirectories(path.getParent());
            Files.copy(template, path);
        }
    }

    /**
     * Chooses the config file path: the override when it is set, otherwise the default.
     *
     * @param override    the value of the {@code implant.config} system property; may be {@code null} or blank
     * @param defaultPath the platform default from {@link #defaultPath()}; must not be {@code null}
     * @return the override as an absolute, normalized path, or {@code defaultPath} when the override is {@code null}
     *         or blank
     * @throws java.nio.file.InvalidPathException if {@code override} is not a valid path on this platform
     */
    static Path resolvePath(String override, Path defaultPath) {
        if (override == null || override.isBlank()) {
            return defaultPath;
        }
        return Path.of(override.strip()).toAbsolutePath().normalize();
    }

    /**
     * Returns the platform-specific location of the config file.
     *
     * @return {@code %ProgramData%\ImplantTracker\config.properties} on Windows; otherwise
     *         {@code $XDG_CONFIG_HOME/implant-tracker/config.properties}, falling back to {@code ~/.config} when
     *         {@code XDG_CONFIG_HOME} is unset, blank or relative
     */
    static Path defaultPath() {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (osName.startsWith("windows")) {
            String programData = System.getenv("ProgramData");
            Path base = isBlank(programData) ? Path.of("C:\\ProgramData") : Path.of(programData);
            return base.resolve("ImplantTracker").resolve(FILE_NAME);
        }
        String xdgConfigHome = System.getenv("XDG_CONFIG_HOME");
        Path base = isBlank(xdgConfigHome) || !Path.of(xdgConfigHome).isAbsolute()
                ? Path.of(System.getProperty("user.home"), ".config")
                : Path.of(xdgConfigHome);
        return base.resolve("implant-tracker").resolve(FILE_NAME);
    }

    /**
     * Reads and validates the config file at the given path without storing the result.
     *
     * @param path the file to read; must not be {@code null}
     * @return the validated settings; never {@code null}
     * @throws ConfigurationException with reason {@code FILE_NOT_FOUND}, {@code UNREADABLE_FILE} or
     *         {@code MISSING_VALUES}, as described in {@link #load()}
     */
    static AppConfig read(Path path) {
        Properties props = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            skipByteOrderMark(reader);
            props.load(reader);
        } catch (NoSuchFileException ex) {
            throw ConfigurationException.fileNotFound(path, ex);
        } catch (IOException | IllegalArgumentException ex) {
            throw ConfigurationException.unreadableFile(path, ex);
        }

        List<String> missingKeys = REQUIRED_KEYS.stream()
                .filter(key -> isBlank(props.getProperty(key)))
                .toList();
        if (!missingKeys.isEmpty()) {
            throw ConfigurationException.missingValues(path, missingKeys);
        }

        String devEmail = props.getProperty(KEY_DEV_EMAIL);

        return new AppConfig(
                path,
                props.getProperty(KEY_DB_URL).strip(),
                props.getProperty(KEY_DB_USER).strip(),
                props.getProperty(KEY_DB_PASSWORD),
                isBlank(devEmail) ? null : devEmail.strip());
    }

    private static void skipByteOrderMark(BufferedReader reader) throws IOException {
        reader.mark(1);
        if (reader.read() != BYTE_ORDER_MARK) {
            reader.reset();
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Returns the absolute path of the file these settings were read from.
     *
     * @return the config file path; never {@code null}
     */
    public Path path() {
        return path;
    }

    /**
     * Returns the JDBC URL of the database, for example {@code jdbc:mysql://localhost:3306/implant_tracker}.
     *
     * @return the value of {@code db.url} without surrounding whitespace; never {@code null} or blank
     */
    public String dbUrl() {
        return dbUrl;
    }

    /**
     * Returns the database user name.
     *
     * @return the value of {@code db.user} without surrounding whitespace; never {@code null} or blank
     */
    public String dbUser() {
        return dbUser;
    }

    /**
     * Returns the database password.
     *
     * @return the value of {@code db.password}; never {@code null} or blank. Trailing whitespace is kept, because it
     *         can be part of the password.
     * @apiNote Never log this value or include it in an exception message.
     */
    public String dbPassword() {
        return dbPassword;
    }

    /**
     * Returns the support email address shown in error messages and in the admin panel guides.
     *
     * @return the value of {@code dev.email} without surrounding whitespace, or an empty {@code Optional} if the key is
     *         missing or blank
     */
    public Optional<String> devEmail() {
        return Optional.ofNullable(devEmail);
    }

    /**
     * Returns a description that names the config file and leaves out every setting.
     *
     * @return {@code AppConfig[path=...]}; never contains the database password
     */
    @Override
    public String toString() {
        return "AppConfig[path=" + path + "]";
    }
}