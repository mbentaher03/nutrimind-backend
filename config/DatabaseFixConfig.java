package com.nutrimind.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseFixConfig {

    @Bean
    public CommandLineRunner fixDatabaseSchema(JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                // This forces the mood_type column to be a standard VARCHAR instead of a rigid ENUM
                jdbcTemplate.execute("ALTER TABLE mood_logs MODIFY COLUMN mood_type VARCHAR(50);");
                System.out.println("==================================================");
                System.out.println("SUCCESS: Database mood_type column has been fixed!");
                System.out.println("==================================================");
            } catch (Exception e) {
                System.out.println("Database fix skipped or already applied.");
            }
        };
    }
}
