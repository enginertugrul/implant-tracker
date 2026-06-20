package com.enginertugrul.implant_tracker.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


/**
 * <p>Performs MySQL database backups by invoking {@code mysqldump} with credentials loaded from {@code config.properties}.
 * Loads {@code db.url}, {@code db.user}, and {@code db.password} from the application configuration resource and derives the
 * database name, host, and port from a {@code jdbc:mysql://host:port/database} URL format before executing the external dump
 * process.
 *
 * <p>Creates a dump file at the caller-provided {@code Path} and captures the command output for error reporting when the
 * process exits with a non-zero status.
 *
 * @implNote Each invocation loads {@code config.properties} anew, searches for {@code mysqldump} via the system {@code PATH}
 * first, and then recursively under {@code %ProgramFiles%\MySQL} and {@code %ProgramFiles(x86)%\MySQL} for
 * {@code bin\mysqldump.exe} before constructing the command with {@code --result-file}.
 *
 * @apiNote Callers should ensure {@code mysqldump} is installed and that {@code db.url} is a MySQL JDBC URL containing
 * an explicit host and port; otherwise backup execution will fail with an {@link java.io.IOException}.
 *
 */
public class DatabaseBackupUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseBackupUtil.class);


    public static void backupDB(Path targetPath) throws IOException, InterruptedException {
        Properties props = new Properties();
        try (InputStream input = DatabaseBackupUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IOException("config.properties not found");
            }
            props.load(input);
        }

        String jdbcUrl = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // Extract database connection info
        String dbName = jdbcUrl.substring(jdbcUrl.lastIndexOf("/") + 1);
        String host = extractHost(jdbcUrl);
        String port = extractPort(jdbcUrl);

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
        command.add(host);
        command.add("-P");
        command.add(port);
        command.add("-u");
        command.add(user);
        command.add("-p" + password);
        command.add("--result-file=" + targetPath.toAbsolutePath());
        command.add(dbName);

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);

        LOGGER.info("Executing backup command...");
        Process process = pb.start();

        // Capture output for debugging
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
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
            String found = searchForMysqldump(Paths.get(programFilesX86, "MySQL"));
            if (found != null) return found;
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

    private static String extractHost(String jdbcUrl) {
        String withoutPrefix = jdbcUrl.replace("jdbc:mysql://", "");
        return withoutPrefix.split(":")[0];
    }

    private static String extractPort(String jdbcUrl) {
        String withoutPrefix = jdbcUrl.replace("jdbc:mysql://", "");
        String portAndDb = withoutPrefix.split(":")[1];
        return portAndDb.split("/")[0];
    }


}