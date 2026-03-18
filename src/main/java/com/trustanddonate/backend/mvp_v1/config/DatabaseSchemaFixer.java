package com.trustanddonate.backend.mvp_v1.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSchemaFixer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSchemaFixer.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaFixer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        log.info("Checking database schema for required columns and types...");

        // Fix 'student_requests' table
        ensureColumn("student_requests", "college_confirmed", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "fee_demand_letter_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "identity_checked", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "guardian_contacted", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "fee_receipt_path", "VARCHAR(500)");
        ensureColumn("student_requests", "receipt_uploaded_by", "VARCHAR(255)");
        ensureColumn("student_requests", "completion_thank_you_message", "VARCHAR(1000)");
        ensureColumn("student_requests", "completed_at", "TIMESTAMP");
        
        // New fields for Request Form
        ensureColumn("student_requests", "college_name", "VARCHAR(255)");
        ensureColumn("student_requests", "course", "VARCHAR(255)");
        ensureColumn("student_requests", "year", "VARCHAR(50)");
        ensureColumn("student_requests", "student_id_number", "VARCHAR(100)");
        // ensureColumn("student_requests", "college_city", "VARCHAR(100)"); // Removed from model
        // ensureColumn("student_requests", "total_fees", "DECIMAL(12,2)"); // Removed from model
        // ensureColumn("student_requests", "payment_method", "VARCHAR(50)"); // Removed from model
        // ensureColumn("student_requests", "college_upi_id", "VARCHAR(255)"); // Removed from model
        // ensureColumn("student_requests", "college_bank_account_details", "VARCHAR(500)"); // Removed from model
        
        // Text fields for Story
        // fixPostgresTextType("student_requests", "family_background"); // Removed from model
        // fixPostgresTextType("student_requests", "consequence"); // Removed from model
        ensureColumn("student_requests", "declaration_confirmed", "BOOLEAN DEFAULT FALSE");

        // Fix 'donations' table
        ensureColumn("donations", "payment_screenshot_path", "VARCHAR(255)");
        ensureColumn("donations", "verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("donations", "anonymous_donor_name", "VARCHAR(255)");
        ensureColumn("donations", "anonymous_donor_email", "VARCHAR(255)");
        ensureColumn("donations", "razorpay_order_id", "VARCHAR(255)");
        ensureColumn("donations", "razorpay_payment_id", "VARCHAR(255)");
        
        // Add new fields to 'student_profiles' for basic identity
        ensureColumn("student_profiles", "city", "VARCHAR(100)");
        ensureColumn("student_profiles", "state", "VARCHAR(100)");

        // Fix Postgres 'bytea' issue causing search failures
        fixPostgresTextType("student_requests", "purpose");
        fixPostgresTextType("users", "name");
        fixPostgresTextType("users", "email");

        // Fix 'admin_verified' column not-null constraint issue
        fixAdminVerifiedColumn();

        log.info("Database schema check completed.");
    }

    private void ensureColumn(String table, String column, String definition) {
        try {
            // Try to select the column to see if it exists
            jdbcTemplate.execute("SELECT " + column + " FROM " + table + " LIMIT 1");
        } catch (Exception e) {
            // If select fails, assume column is missing and add it
            try {
                log.info("   Adding missing column: {}.{}", table, column);
                jdbcTemplate.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            } catch (Exception ex) {
                log.error("   Failed to add column {}: {}", column, ex.getMessage());
            }
        }
    }

    private void fixAdminVerifiedColumn() {
        try {
            // Ensure admin_verified has a default value (FALSE) to prevent insert errors
            // if the entity doesn't explicitly map or set it.
            jdbcTemplate.execute("ALTER TABLE student_requests ALTER COLUMN admin_verified SET DEFAULT FALSE");
            log.info("   Fixed default value for: student_requests.admin_verified");
        } catch (Exception ignored) {
            // Ignore if column doesn't exist
        }
    }

    private void fixPostgresTextType(String table, String column) {
        try {
            // Attempt to convert bytea/oid columns to TEXT using UTF-8 decoding
            // This fixes "function lower(bytea) does not exist" errors
            jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN " + column + " TYPE TEXT USING convert_from(" + column + "::bytea, 'UTF8')");
            log.info("   Fixed text type for: {}.{}", table, column);
        } catch (Exception e) {
            // Fallback: If it's not binary or conversion fails, try simple cast
            try {
                jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN " + column + " TYPE TEXT USING " + column + "::text");
            } catch (Exception ignored) {
                // Ignore errors (e.g., if column is already correct)
            }
        }
    }
}