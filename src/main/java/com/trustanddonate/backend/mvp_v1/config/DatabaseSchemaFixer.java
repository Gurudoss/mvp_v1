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
        ensureColumn("student_requests", "is_parent_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "is_student_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "is_college_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "fee_receipt_path", "VARCHAR(500)");
        ensureColumn("student_requests", "receipt_uploaded_by", "VARCHAR(255)");
        ensureColumn("student_requests", "completion_thank_you_message", "VARCHAR(1000)");
        ensureColumn("student_requests", "completed_at", "TIMESTAMP");
        
        // New fields for Request Form
        ensureColumn("student_requests", "college_name", "VARCHAR(255)");
        ensureColumn("student_requests", "course", "VARCHAR(255)");
        ensureColumn("student_requests", "year", "VARCHAR(50)");
        ensureColumn("student_requests", "student_id_number", "VARCHAR(100)");
        
        // Enhanced fields for Trust (Identity & Family)
        ensureColumn("student_requests", "age", "INT");
        ensureColumn("student_requests", "phone_number", "VARCHAR(20)");
        ensureColumn("student_requests", "guardian_name", "VARCHAR(255)");
        ensureColumn("student_requests", "guardian_phone_number", "VARCHAR(20)");
        ensureColumn("student_requests", "linked_in_profile", "VARCHAR(255)");
        ensureColumn("student_requests", "contact_consent", "BOOLEAN DEFAULT FALSE");

        // College Verification & Payment
        ensureColumn("student_requests", "total_fees", "DECIMAL(12,2)");
        ensureColumn("student_requests", "college_payment_type", "VARCHAR(50)");
        ensureColumn("student_requests", "college_payment_details", "TEXT");
        ensureColumn("student_requests", "fee_structure_path", "VARCHAR(500)");
        ensureColumn("student_requests", "college_website", "VARCHAR(255)");
        ensureColumn("student_requests", "college_contact_number", "VARCHAR(50)");
        ensureColumn("student_requests", "college_bank_name", "VARCHAR(255)");
        ensureColumn("student_requests", "college_account_number", "VARCHAR(100)");
        ensureColumn("student_requests", "college_ifsc", "VARCHAR(20)");
        ensureColumn("student_requests", "college_upi_id", "VARCHAR(255)");
        ensureColumn("student_requests", "college_notice_path", "VARCHAR(500)");
        ensureColumn("student_requests", "college_payment_link", "VARCHAR(500)");
        
        // Text fields for Story
        ensureColumn("student_requests", "family_background", "TEXT");
        ensureColumn("student_requests", "consequence", "TEXT");
        ensureColumn("student_requests", "verification_notes", "TEXT");
        
        // Profile Photo for Campaign
        ensureColumn("student_requests", "profile_photo_path", "VARCHAR(500)");

        ensureColumn("student_requests", "declaration_confirmed", "BOOLEAN DEFAULT FALSE");

        // Fraud Detection Flags
        ensureColumn("student_requests", "duplicate_phone_flag", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "duplicate_document_flag", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "suspicious_activity_flag", "BOOLEAN DEFAULT FALSE");

        // 🔹 Status & Admin Workflow Fields (Ensuring Completeness)
        ensureColumn("student_requests", "rejection_reason", "VARCHAR(500)");
        ensureColumn("student_requests", "verified_at", "TIMESTAMP");
        ensureColumn("student_requests", "verified_by", "VARCHAR(255)");
        ensureColumn("student_requests", "disbursed", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "disbursed_at", "TIMESTAMP");
        ensureColumn("student_requests", "payment_proof", "VARCHAR(500)"); // Admin's proof of disbursement
        ensureColumn("student_requests", "urgency", "VARCHAR(50)");

        // Fix 'donations' table
        ensureColumn("donations", "transaction_id", "VARCHAR(255)"); // 🔹 Donor: Transaction Tracking
        ensureColumn("donations", "payment_screenshot_path", "VARCHAR(255)");
        ensureColumn("donations", "verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("donations", "anonymous_donor_name", "VARCHAR(255)");
        ensureColumn("donations", "anonymous_donor_email", "VARCHAR(255)");
        ensureColumn("donations", "razorpay_order_id", "VARCHAR(255)");
        ensureColumn("donations", "razorpay_payment_id", "VARCHAR(255)");
        
        // 🔹 Donor / User Verification
        ensureColumn("users", "is_verified_donor", "BOOLEAN DEFAULT FALSE");
        ensureColumn("users", "phone_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("users", "phone_number", "VARCHAR(20)");
        ensureColumn("users", "preferred_course", "VARCHAR(255)");
        ensureColumn("users", "preferred_location", "VARCHAR(255)");

        // Add new fields to 'student_profiles' for basic identity
        ensureColumn("student_profiles", "city", "VARCHAR(100)");
        ensureColumn("student_profiles", "state", "VARCHAR(100)");

        // Fix Postgres 'bytea' issue causing search failures
        fixPostgresTextType("student_requests", "purpose");
        fixPostgresTextType("users", "name");
        fixPostgresTextType("users", "email");
        fixPostgresTextType("student_requests", "family_background");
        fixPostgresTextType("student_requests", "consequence");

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