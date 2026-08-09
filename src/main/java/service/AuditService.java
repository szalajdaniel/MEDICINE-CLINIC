package service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public class AuditService {
    private static final Path AUDIT_LOG_PATH = Paths.get("audit-log.txt");

    public static void logAction(String action) {
        String logEntry = LocalDateTime.now() + " | " + action + System.lineSeparator();

        try (BufferedWriter writer = Files.newBufferedWriter(
                AUDIT_LOG_PATH,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(logEntry);

        } catch (IOException e) {
            System.err.println("Błąd zapisu do logu audytu: " + e.getMessage());
        }
    }
}
