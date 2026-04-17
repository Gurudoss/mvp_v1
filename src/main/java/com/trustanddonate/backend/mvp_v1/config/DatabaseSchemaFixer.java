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
        log.info("Checking database schema for required columns...");

        // ── student_requests ────────────────────────────────────────────────

        // Verification flags
        ensureColumn("student_requests", "college_confirmed",          "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "fee_demand_letter_verified", "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "identity_checked",           "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "guardian_contacted",         "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "is_parent_verified",         "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "is_student_verified",        "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "is_college_verified",        "BOOLEAN DEFAULT FALSE");

        // Completion fields
        ensureColumn("student_requests", "fee_receipt_path",              "VARCHAR(500)");
        ensureColumn("student_requests", "receipt_uploaded_by",           "VARCHAR(255)");

        // ✅ FIX: completion_message — services use setCompletionMessage() not setCompletionThankYouMessage()
        ensureColumn("student_requests", "completion_message",            "VARCHAR(1000)");
        // Keep old column for safe migration (existing rows may have data here)
        ensureColumn("student_requests", "completion_thank_you_message",  "VARCHAR(1000)");

        // ✅ FIX: completed_by — StudentRequestService and AdminService both set this
        ensureColumn("student_requests", "completed_by",                  "VARCHAR(255)");
        ensureColumn("student_requests", "completed_at",                  "TIMESTAMP");

        // ✅ FIX: payment_confirmed_at — AdminService.confirmPayment() sets this
        ensureColumn("student_requests", "payment_confirmed_at",          "TIMESTAMP");

        // Request form fields
        ensureColumn("student_requests", "college_name",       "VARCHAR(255)");
        ensureColumn("student_requests", "course",             "VARCHAR(255)");
        ensureColumn("student_requests", "year",               "VARCHAR(50)");
        ensureColumn("student_requests", "student_id_number",  "VARCHAR(100)");

        // Identity & family
        ensureColumn("student_requests", "age",                    "INT");
        ensureColumn("student_requests", "phone_number",           "VARCHAR(20)");
        ensureColumn("student_requests", "guardian_name",          "VARCHAR(255)");
        ensureColumn("student_requests", "guardian_phone_number",  "VARCHAR(20)");
        ensureColumn("student_requests", "linked_in_profile",      "VARCHAR(255)");
        ensureColumn("student_requests", "contact_consent",        "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "declaration_confirmed",  "BOOLEAN DEFAULT FALSE");

        // Fee details
        ensureColumn("student_requests", "total_fees",         "DECIMAL(12,2)");
        ensureColumn("student_requests", "college_payment_type",    "VARCHAR(50)");
        ensureColumn("student_requests", "college_payment_details", "TEXT");
        ensureColumn("student_requests", "fee_structure_path",      "VARCHAR(500)");
        ensureColumn("student_requests", "college_website",         "VARCHAR(255)");
        ensureColumn("student_requests", "college_contact_number",  "VARCHAR(50)");
        ensureColumn("student_requests", "college_bank_name",       "VARCHAR(255)");
        ensureColumn("student_requests", "college_account_number",  "VARCHAR(100)");
        ensureColumn("student_requests", "college_ifsc",            "VARCHAR(20)");
        ensureColumn("student_requests", "college_upi_id",          "VARCHAR(255)");
        ensureColumn("student_requests", "college_notice_path",     "VARCHAR(500)");
        ensureColumn("student_requests", "college_payment_link",    "VARCHAR(500)");

        // Story fields
        ensureColumn("student_requests", "family_background",    "TEXT");
        ensureColumn("student_requests", "consequence",          "TEXT");
        ensureColumn("student_requests", "verification_notes",   "TEXT");

        // Profile & fraud flags
        ensureColumn("student_requests", "profile_photo_path",        "VARCHAR(500)");
        ensureColumn("student_requests", "duplicate_phone_flag",      "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "duplicate_document_flag",   "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "suspicious_activity_flag",  "BOOLEAN DEFAULT FALSE");

        // Admin workflow
        ensureColumn("student_requests", "rejection_reason", "VARCHAR(500)");
        ensureColumn("student_requests", "verified_at",      "TIMESTAMP");
        ensureColumn("student_requests", "verified_by",      "VARCHAR(255)");
        ensureColumn("student_requests", "disbursed",        "BOOLEAN DEFAULT FALSE");
        ensureColumn("student_requests", "disbursed_at",     "TIMESTAMP");
        ensureColumn("student_requests", "payment_proof",    "VARCHAR(500)");
        ensureColumn("student_requests", "urgency",          "VARCHAR(50)");

        // ── donations ───────────────────────────────────────────────────────
        ensureColumn("donations", "transaction_id",          "VARCHAR(255)");
        ensureColumn("donations", "payment_screenshot_path", "VARCHAR(255)");
        ensureColumn("donations", "verified",                "BOOLEAN DEFAULT FALSE");
        ensureColumn("donations", "anonymous_donor_name",    "VARCHAR(255)");
        ensureColumn("donations", "anonymous_donor_email",   "VARCHAR(255)");
        ensureColumn("donations", "razorpay_order_id",       "VARCHAR(255)");
        ensureColumn("donations", "razorpay_payment_id",     "VARCHAR(255)");

        // ── users ────────────────────────────────────────────────────────────
        ensureColumn("users", "is_verified_donor",    "BOOLEAN DEFAULT FALSE");
        ensureColumn("users", "phone_verified",       "BOOLEAN DEFAULT FALSE");
        ensureColumn("users", "phone_number",         "VARCHAR(20)");
        ensureColumn("users", "preferred_course",     "VARCHAR(255)");
        ensureColumn("users", "preferred_location",   "VARCHAR(255)");

        // ── student_profiles ─────────────────────────────────────────────────
        ensureColumn("student_profiles", "city",        "VARCHAR(100)");
        ensureColumn("student_profiles", "state",       "VARCHAR(100)");
        // ✅ FIX: college_name and course added to profiles (StudentProfileService now saves these)
        ensureColumn("student_profiles", "college_name", "VARCHAR(255)");
        ensureColumn("student_profiles", "course",       "VARCHAR(255)");

        // ── type fixes ───────────────────────────────────────────────────────
        fixPostgresTextType("student_requests", "purpose");
        fixPostgresTextType("student_requests", "family_background");
        fixPostgresTextType("student_requests", "consequence");
        fixPostgresTextType("users", "name");
        fixPostgresTextType("users", "email");

        fixAdminVerifiedColumn();

        log.info("Database schema check completed.");
    }

    private void ensureColumn(String table, String column, String definition) {
        try {
            jdbcTemplate.execute("SELECT " + column + " FROM " + table + " LIMIT 1");
        } catch (Exception e) {
            try {
                log.info("Adding missing column: {}.{}", table, column);
                jdbcTemplate.execute(
                    "ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition
                );
            } catch (Exception ex) {
                log.error("Failed to add column {}.{}: {}", table, column, ex.getMessage());
            }
        }
    }

    private void fixAdminVerifiedColumn() {
        try {
            jdbcTemplate.execute(
                "ALTER TABLE student_requests ALTER COLUMN admin_verified SET DEFAULT FALSE"
            );
            log.info("Fixed default for student_requests.admin_verified");
        } catch (Exception ignored) {}
    }

    private void fixPostgresTextType(String table, String column) {
        try {
            jdbcTemplate.execute(
                "ALTER TABLE " + table + " ALTER COLUMN " + column +
                " TYPE TEXT USING convert_from(" + column + "::bytea, 'UTF8')"
            );
            log.info("Fixed text type for: {}.{}", table, column);
        } catch (Exception e) {
            try {
                jdbcTemplate.execute(
                    "ALTER TABLE " + table + " ALTER COLUMN " + column +
                    " TYPE TEXT USING " + column + "::text"
                );
            } catch (Exception ignored) {}
        }
    }
}