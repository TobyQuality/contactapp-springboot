package com.example.contactapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class ContactappApplication {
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

        SpringApplication.run(ContactappApplication.class, args);
    }
}
