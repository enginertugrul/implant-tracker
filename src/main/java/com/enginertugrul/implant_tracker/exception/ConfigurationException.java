package com.enginertugrul.implant_tracker.exception;

import lombok.Getter;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Signals that the external configuration file could not be loaded or lacks required values.
 *
 * <p>{@code ConfigurationException} carries the config file path, a {@link Reason} and, for incomplete files, the keys
 * that have no value. Callers build the user-facing Turkish message from these fields; the exception message itself is
 * English and meant for the log. Neither ever contains a configuration value, so the exception is safe to log.
 *
 * <p>Instances are created only through {@link #fileNotFound(Path, Throwable)},
 * {@link #unreadableFile(Path, Throwable)} and {@link #missingValues(Path, List)}, so the reason always matches the
 * data the exception carries.
 *
 * <p>All fields are final and the missing keys are an unmodifiable copy, so the carried data is safe to read from any
 * thread.
 *
 * @see com.enginertugrul.implant_tracker.config.AppConfig
 * @see RuntimeException
 */
@Getter
public final class ConfigurationException extends RuntimeException {

    /**
     * Names the category of a configuration failure.
     *
     * <p>An enum, rather than message parsing or separate exception subclasses, lets callers handle every case with
     * one exhaustive {@code switch}.
     */
    public enum Reason {

        /** No file exists at the path. This is the only reason that means a template file can safely be created. */
        FILE_NOT_FOUND,

        /**
         * The file exists but could not be read or parsed, for example because access is denied, the content is not
         * valid UTF-8, or a value contains a malformed Unicode escape. The exception's cause holds the details.
         */
        UNREADABLE_FILE,

        /**
         * The file was read, but one or more required keys are missing or blank; see
         * {@link ConfigurationException#getMissingKeys()}.
         */
        MISSING_VALUES
    }

    private final Reason reason;
    private final Path configPath;
    private final List<String> missingKeys;

    private ConfigurationException(String message, Reason reason, Path configPath, List<String> missingKeys,
                                   Throwable cause) {
        super(message, cause);
        this.reason = reason;
        this.configPath = Objects.requireNonNull(configPath, "configPath");
        this.missingKeys = List.copyOf(missingKeys);
    }

    /**
     * Creates an exception for a config file that does not exist.
     *
     * @param configPath the path that was looked up; must not be {@code null}
     * @param cause      the {@link java.nio.file.NoSuchFileException} that reported it; may be {@code null}
     * @return a new exception with reason {@link Reason#FILE_NOT_FOUND}
     * @throws NullPointerException if {@code configPath} is {@code null}
     */
    public static ConfigurationException fileNotFound(Path configPath, Throwable cause) {
        return new ConfigurationException("Config file not found: " + configPath,
                Reason.FILE_NOT_FOUND, configPath, List.of(), cause);
    }

    /**
     * Creates an exception for a config file that exists but could not be read or parsed.
     *
     * @param configPath the path of the file; must not be {@code null}
     * @param cause      the {@link java.io.IOException} or {@link IllegalArgumentException} that stopped the read;
     *                   may be {@code null}
     * @return a new exception with reason {@link Reason#UNREADABLE_FILE}
     * @throws NullPointerException if {@code configPath} is {@code null}
     */
    public static ConfigurationException unreadableFile(Path configPath, Throwable cause) {
        return new ConfigurationException("Config file could not be read: " + configPath,
                Reason.UNREADABLE_FILE, configPath, List.of(), cause);
    }

    /**
     * Creates an exception for a config file that has no value for one or more required keys.
     *
     * @param configPath  the path of the file; must not be {@code null}
     * @param missingKeys the names of the missing or blank keys, such as {@code db.url}; must not be {@code null} or
     *                    contain {@code null}
     * @return a new exception with reason {@link Reason#MISSING_VALUES}
     * @throws NullPointerException if {@code configPath} or {@code missingKeys} is {@code null}, or
     *                              {@code missingKeys} contains {@code null}
     */
    public static ConfigurationException missingValues(Path configPath, List<String> missingKeys) {
        return new ConfigurationException(
                "Config file has no value for " + String.join(", ", missingKeys) + ": " + configPath,
                Reason.MISSING_VALUES, configPath, missingKeys, null);
    }


}