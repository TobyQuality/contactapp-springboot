package com.example.contactapp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

@SpringBootApplication
public class ContactappApplication {
    private static final Logger log = LoggerFactory.getLogger(ContactappApplication.class);

    public static void main(String[] args) {
        // Load environment variables from Render first (support DATABASE_URL)
        String dbUrl = System.getenv("DB_URL");
        String dbUsername = System.getenv("DB_USERNAME");
        String dbPassword = System.getenv("DB_PASSWORD");

        // If Render/Heroku set DATABASE_URL, prefer it when DB_URL is not provided
        String databaseUrlEnv = System.getenv("DATABASE_URL");
        if ((dbUrl == null || dbUrl.isBlank()) && databaseUrlEnv != null && !databaseUrlEnv.isBlank()) {
            dbUrl = databaseUrlEnv;
        }

        // Fallback to .env file only if running locally
        if (dbUrl == null || dbUsername == null || dbPassword == null) {
            Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
            dbUrl = dbUrl != null ? dbUrl : dotenv.get("DB_URL");
            dbUsername = dbUsername != null ? dbUsername : dotenv.get("DB_USERNAME");
            dbPassword = dbPassword != null ? dbPassword : dotenv.get("DB_PASSWORD");
        }

        // Convert DATABASE_URL (postgres://user:pass@host:port/db) -> jdbc:postgresql://host:port/db
        if (dbUrl != null && (dbUrl.startsWith("postgres://") || dbUrl.startsWith("postgresql://"))) {
            try {
                java.net.URI dbUri = new java.net.URI(dbUrl);
                String userInfo = dbUri.getUserInfo();
                if (userInfo != null) {
                    String[] parts = userInfo.split(":", 2);
                    if ((dbUsername == null || dbUsername.isBlank()) && parts.length >= 1) dbUsername = parts[0];
                    if ((dbPassword == null || dbPassword.isBlank()) && parts.length >= 2) dbPassword = parts[1];
                }
                StringBuilder jdbc = new StringBuilder("jdbc:postgresql://");
                jdbc.append(dbUri.getHost());
                if (dbUri.getPort() != -1) jdbc.append(":").append(dbUri.getPort());
                jdbc.append(dbUri.getPath() == null ? "" : dbUri.getPath());
                String query = dbUri.getQuery();
                if (query == null || query.isBlank()) {
                    if (!"localhost".equalsIgnoreCase(dbUri.getHost()) && !"127.0.0.1".equals(dbUri.getHost())) {
                        jdbc.append("?sslmode=require");
                    }
                } else {
                    jdbc.append("?").append(query);
                }
                dbUrl = jdbc.toString();
            } catch (Exception ex) {
                // if parsing fails, keep original value (let Spring report the error)
            }
        }

        // Set properties for Spring Boot (only when non-null)
        if (dbUrl != null) System.setProperty("DB_URL", dbUrl);
        if (dbUsername != null) System.setProperty("DB_USERNAME", dbUsername);
        if (dbPassword != null) System.setProperty("DB_PASSWORD", dbPassword);

        // Also set Spring's datasource system properties so Spring Boot does not pick up unresolved placeholders
        if (dbUrl != null) System.setProperty("spring.datasource.url", dbUrl);
        if (dbUsername != null) System.setProperty("spring.datasource.username", dbUsername);
        if (dbPassword != null) System.setProperty("spring.datasource.password", dbPassword);

        // If any of the properties still contain an unresolved placeholder like ${DB_USERNAME}, fail early with clear log
        if (dbUsername != null && dbUsername.contains("${")) {
            log.error("DB username appears to contain an unresolved placeholder ({}). Check Render environment variables.", dbUsername);
        }
        if (dbPassword != null && dbPassword.contains("${")) {
            log.error("DB password appears to contain an unresolved placeholder. Check Render environment variables.");
        }

        // Diagnostic logging: show masked JDBC URL and try a quick TCP check of host:port
        try {
            log.info("Resolved JDBC URL: {}", maskDbUrl(dbUrl));
            log.info("DB username provided: {}", (dbUsername != null && !dbUsername.isBlank()) ? "yes" : "no");

            String host = null;
            int port = -1;
            if (dbUrl != null) {
                if (dbUrl.startsWith("jdbc:postgresql://")) {
                    String noPrefix = dbUrl.substring("jdbc:postgresql://".length());
                    String hostPortPart = noPrefix.split("/", 2)[0];
                    if (hostPortPart.contains(":")) {
                        String[] hp = hostPortPart.split(":", 2);
                        host = hp[0];
                        try { port = Integer.parseInt(hp[1]); } catch (NumberFormatException ignored) { port = 5432; }
                    } else {
                        host = hostPortPart;
                        port = 5432;
                    }
                }
            }

            if (host != null && port > 0) {
                log.info("Performing TCP reachability check to DB host {}:{} (timeout 3s)", host, port);
                try (Socket s = new Socket()) {
                    s.connect(new InetSocketAddress(host, port), 3000);
                    log.info("TCP connection to {}:{} succeeded", host, port);
                } catch (IOException ex) {
                    log.error("TCP connection to {}:{} failed: {}", host, port, ex.getMessage());
                    log.error("This usually means the DB host/port is not reachable from this environment (network/firewall), or the host value is incorrect. Verify your DATABASE_URL/DB_URL and that the database allows connections from Render.");
                }
            } else {
                log.info("DB host/port could not be parsed for reachability test; skipping TCP check.");
            }
        } catch (Exception ex) {
            log.warn("DB diagnostic check failed: {}", ex.getMessage());
        }

        SpringApplication.run(ContactappApplication.class, args);
    }

    private static String maskDbUrl(String url) {
        if (url == null) return "(none)";
        try {
            int idx = url.indexOf("://");
            int at = url.indexOf('@');
            if (idx >= 0 && at > idx) {
                return url.substring(0, idx + 3) + "****@" + url.substring(at + 1);
            }
            return url.replaceAll("(?i)(password=)[^&]+", "$1****");
        } catch (Exception e) {
            return "(masked)";
        }
    }
}
