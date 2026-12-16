package com.enginertugrul.implant_tracker.util;

import com.enginertugrul.implant_tracker.config.AppConfig;
import com.mysql.cj.conf.ConnectionUrl;
import com.mysql.cj.conf.HostInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


/**
 * <p>Performs MySQL database backups by invoking {@code mysqldump} with the credentials from {@link AppConfig}.
 * Reads the host, port, and database name from {@code db.url} before executing the external dump process.
 *
 * <p>Creates a dump file at the caller-provided {@code Path} and captures the error output of the command for error reporting
 * when the process exits with a non-zero status.
 *
 * @implNote Each invocation searches for {@code mysqldump} via the system {@code PATH}
 * first, and then recursively under {@code %ProgramFiles%\MySQL} and {@code %ProgramFiles(x86)%\MySQL} for
 * {@code bin\mysqldump.exe} before constructing the command. Java opens the dump file and redirects the standard output of
 * {@code mysqldump} into it. {@code --result-file} is not used, because {@code mysqldump} cannot open a path with letters that
 * are missing in the Windows code page, such as {@code ş} on a Windows with an English system locale. The URL is parsed by
 * {@link ConnectionUrl}, the parser of the MySQL driver itself, so a backup always reads {@code db.url} in the same way
 * as the database connection. {@code ConnectionUrl} is not part of the JDBC API, so a driver update can change it.
 *
 * @apiNote Callers should ensure {@code mysqldump} is installed; otherwise backup execution will fail with an
 * {@link java.io.IOException}. Connection parameters in {@code db.url} are not passed to {@code mysqldump}.
 *
 */
public class DatabaseBackupUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseBackupUtil.class);


    /**
     * Writes a dump of the configured database to the given file and waits until {@code mysqldump} finishes.
     *
     * @param config the loaded application settings; must not be {@code null}
     * @param targetPath the dump file to write; must not be {@code null}
     * @throws IOException if {@code mysqldump} cannot be found or started, or exits with a non-zero status
     * @throws InterruptedException if the current thread is interrupted while waiting for {@code mysqldump}
     */
    public static void backupDB(AppConfig config, Path targetPath) throws IOException, InterruptedException {
        HostInfo database = parseUrl(config.dbUrl());
        String user = config.dbUser();
        String password = config.dbPassword();

        // Try to find mysqldump executable
        String mysqldumpPath = findMysqldump();

        if (mysqldumpPath == null) {
            throw new IOException("mysqldump executable not found!\n");
        }

        LOGGER.info("Using mysqldump at: {}", mysqldumpPath);

        // Build the mysqldump command
        List<String> command = new ArrayList<>();
        command.add(mysqldumpPath);
        command.add("-h");
        command.add(database.getHost());
        command.add("-P");
        command.add(String.valueOf(database.getPort()));
        command.add("-u");
        command.add(user);
        command.add("-p" + password);
        command.add(database.getDatabase());

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectOutput(targetPath.toFile());

        LOGGER.info("Executing backup command...");
        Process process = pb.start();

        // Capture error messages for debugging
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                LOGGER.debug(line);
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            LOGGER.error("mysqldump failed with exit code {}: {}", exitCode, output);
            throw new IOException("Backup failed: " + output);
        }

        LOGGER.info("Database backup created successfully at: {}", targetPath);
    }

    private static String findMysqldump() {
        // First, try to use mysqldump from PATH
        if (isMysqldumpInPath()) {
            return "mysqldump";
        }

        // Try to find MySQL installation directory dynamically
        String programFiles = System.getenv("ProgramFiles");
        String programFilesX86 = System.getenv("ProgramFiles(x86)");

        if (programFiles != null) {
            String found = searchForMysqldump(Paths.get(programFiles, "MySQL"));
            if (found != null) return found;
        }

        if (programFilesX86 != null) {
            return searchForMysqldump(Paths.get(programFilesX86, "MySQL"));
        }

        return null;
    }

    // Check if mysqldump is available in system PATH
    private static boolean isMysqldumpInPath() {
        try {
            Process process = new ProcessBuilder("mysqldump", "--version").start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }


    // Recursively search for mysqldump.exe in MySQL directory
    private static String searchForMysqldump(Path directory) {
        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            return null;
        }

        try {
            Path binPath = directory.resolve("bin").resolve("mysqldump.exe");
            if (Files.exists(binPath)) {
                return binPath.toString();
            }

            if (Files.isDirectory(directory)) {
                try (var stream = Files.list(directory)) {
                    for (Path subDir : stream.toList()) {
                        if (Files.isDirectory(subDir)) {
                            String found = searchForMysqldump(subDir);
                            if (found != null) return found;
                        }
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error searching directory: {}", directory, e);
        }

        return null;
    }

    /**
     * Reads the host, the port and the database name from a MySQL JDBC URL.
     *
     * @param jdbcUrl the value of {@code db.url}; must not be {@code null}
     * @return the first host of the URL with its port and database name; the port is 3306 when the URL has none
     * @throws com.mysql.cj.exceptions.CJException if {@code jdbcUrl} is not a valid MySQL JDBC URL
     */
    static HostInfo parseUrl(String jdbcUrl) {
        return ConnectionUrl.getConnectionUrlInstance(jdbcUrl, new Properties()).getMainHost();
    }


}