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
        // Prefer Spring-style env vars first, then DB_* and finally DATABASE_URL
        String envSpringUrl = System.getenv("SPRING_DATASOURCE_URL");
        String envSpringUsername = System.getenv("SPRING_DATASOURCE_USERNAME");
        String envSpringPassword = System.getenv("SPRING_DATASOURCE_PASSWORD");

        String dbUrl = (envSpringUrl != null && !envSpringUrl.isBlank()) ? envSpringUrl : System.getenv("DB_URL");
        String dbUsername = (envSpringUsername != null && !envSpringUsername.isBlank()) ? envSpringUsername : System.getenv("DB_USERNAME");
        String dbPassword = (envSpringPassword != null && !envSpringPassword.isBlank()) ? envSpringPassword : System.getenv("DB_PASSWORD");

        // If Render/Heroku set DATABASE_URL, prefer it when DB_URL/SPRING_DATASOURCE_URL is not provided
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

        // If any of the properties still contain an unresolved placeholder like ${DB_USERNAME}, fail early with clear log
        if (dbUsername != null && dbUsername.contains("${")) {
            log.error("DB username appears to contain an unresolved placeholder ({}). Check Render environment variables.", dbUsername);
        }
        if (dbPassword != null && dbPassword.contains("${")) {
            log.error("DB password appears to contain an unresolved placeholder. Check Render environment variables.");
        }

        // Only allow H2 when explicitly requested via FORCE_USE_H2=true. Otherwise require proper datasource config.
        boolean forceH2 = "true".equalsIgnoreCase(System.getenv("FORCE_USE_H2"));
        if (forceH2) {
            String h2Url = "jdbc:h2:mem:contactdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_UPPER=false";
            System.setProperty("spring.datasource.url", h2Url);
            System.setProperty("spring.datasource.username", "sa");
            System.setProperty("spring.datasource.password", "");
            System.setProperty("spring.datasource.driver-class-name", "org.h2.Driver");
            System.setProperty("spring.jpa.database-platform", "org.hibernate.dialect.H2Dialect");
            System.setProperty("DB_URL", h2Url);
            System.setProperty("DB_USERNAME", "sa");
            System.setProperty("DB_PASSWORD", "");
            log.info("FORCE_USE_H2=true — forcing H2 in-memory database for demo/testing.");
        } else {
            // Validate that the app has a usable DB configuration and set spring.datasource.* only afterwards
            if (dbUrl == null || dbUrl.isBlank()) {
                log.error("No DB URL found and FORCE_USE_H2 not set. Set SPRING_DATASOURCE_URL or DATABASE_URL with credentials, or set FORCE_USE_H2=true to run with H2. Aborting startup.");
                System.exit(1);
            }
            boolean looksLikePostgres = dbUrl.startsWith("jdbc:postgresql://") || dbUrl.startsWith("postgres://") || dbUrl.startsWith("postgresql://");
            if (looksLikePostgres && (dbUsername == null || dbUsername.isBlank() || dbPassword == null || dbPassword.isBlank())) {
                log.error("Postgres JDBC URL found but credentials are missing. Set SPRING_DATASOURCE_USERNAME/PASSWORD or include user:pass in DATABASE_URL. Aborting startup.");
                System.exit(1);
            }

            // Set properties for Spring Boot (only when non-null)
            if (dbUrl != null) System.setProperty("DB_URL", dbUrl);
            if (dbUsername != null) System.setProperty("DB_USERNAME", dbUsername);
            if (dbPassword != null) System.setProperty("DB_PASSWORD", dbPassword);

            // Only set spring.datasource.* system properties if the user did not provide SPRING_DATASOURCE_* env vars
            if (dbUrl != null && (envSpringUrl == null || envSpringUrl.isBlank()) && System.getProperty("spring.datasource.url") == null) {
                System.setProperty("spring.datasource.url", dbUrl);
            }
            if (dbUsername != null && (envSpringUsername == null || envSpringUsername.isBlank()) && System.getProperty("spring.datasource.username") == null) {
                System.setProperty("spring.datasource.username", dbUsername);
            }
            if (dbPassword != null && (envSpringPassword == null || envSpringPassword.isBlank()) && System.getProperty("spring.datasource.password") == null) {
                System.setProperty("spring.datasource.password", dbPassword);
            }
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
