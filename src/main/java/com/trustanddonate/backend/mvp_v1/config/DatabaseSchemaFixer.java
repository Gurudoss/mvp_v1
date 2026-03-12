package com.trustanddonate.backend.mvp_v1.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSchemaFixer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaFixer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        System.out.println("Checking database schema for missing columns...");

        // Fix 'student_requests' table
        ensureColumn("student_requests", "college_confirmed", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "fee_demand_letter_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "identity_checked", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "guardian_contacted", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "fee_receipt_path", "VARCHAR(500)");
        ensureColumn("student_requests", "receipt_uploaded_by", "VARCHAR(255)");
        ensureColumn("student_requests", "completion_thank_you_message", "VARCHAR(1000)");
        ensureColumn("student_requests", "completed_at", "TIMESTAMP");

        // Fix 'donations' table
        ensureColumn("donations", "payment_screenshot_path", "VARCHAR(255)");
        ensureColumn("donations", "verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("donations", "anonymous_donor_name", "VARCHAR(255)");
        ensureColumn("donations", "anonymous_donor_email", "VARCHAR(255)");

        // Fix 'student_profiles' table for direct college payments
        ensureColumn("student_profiles", "college_upi_id", "VARCHAR(255)");
        ensureColumn("student_profiles", "college_bank_account_details", "VARCHAR(500)");

        System.out.println("Database schema check completed.");
    }

    private void ensureColumn(String table, String column, String definition) {
        try {
            // Try to select the column to see if it exists
            jdbcTemplate.execute("SELECT " + column + " FROM " + table + " LIMIT 1");
        } catch (Exception e) {
            // If select fails, assume column is missing and add it
            try {
                System.out.println("   Adding missing column: " + table + "." + column);
                jdbcTemplate.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            } catch (Exception ex) {
                System.err.println("   Failed to add column " + column + ": " + ex.getMessage());
            }
        }
    }
}