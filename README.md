# Trust & Donate - Education Crowdfunding Platform (MVP)

## Overview
Trust & Donate is a backend platform designed to facilitate verified educational crowdfunding. It connects students in need with donors while ensuring transparency and trust. The platform acts as a facilitator, verifying student requests and ensuring funds are directed to educational institutions.

## Core Features

### 1. User Roles
*   **Student:** Can create profile, submit funding requests, and upload proof of completion.
*   **Donor:** Can view verified requests and make donations (currently via manual proof submission).
*   **Admin:** Verifies requests, manages users, verifies donations, and oversees fund disbursement.

### 2. Student Application Workflow
1.  **Profile Creation:** Students create a profile with personal and college details.
2.  **Request Submission:** Students submit a funding request with amount, deadline, purpose, and supporting documents (ID, Fee Structure, etc.).
3.  **Urgency Calculation:** System automatically calculates urgency based on the deadline.
4.  **Status:** Request starts in `CREATED` state.

### 3. Admin Verification Process
1.  **Review:** Admin reviews student documents and details.
2.  **Verification:** Admin marks specific checks (Identity, College, Fee Demand, Guardian).
3.  **Approval:** Admin approves the request, changing status to `VERIFIED`.
4.  **Public Visibility:** Only `VERIFIED` requests are visible to donors.

### 4. Donation Process (Concierge MVP)
1.  **Public View:** Donors view verified requests on a public page.
2.  **Offline Payment:** Donors pay directly to the institution or platform account (offline).
3.  **Proof Submission:** Donors upload a payment screenshot via the portal.
4.  **Verification:** Admin verifies the payment against bank records.
5.  **Funding Update:** Admin marks donation as verified; request `fundedAmount` is updated.
6.  **Fully Funded:** If `fundedAmount` >= `amountRequested`, status changes to `FUNDED`.

### 5. Fund Release & Completion
1.  **Disbursement:** Admin transfers funds to the college/student and marks request as `DISBURSED`.
2.  **Completion Proof:** Student uploads fee receipt and thank you note.
3.  **Completion:** Request status moves to `COMPLETED`.
4.  **Transparency:** Public page shows the completion proof and thank you message.

### 6. Automated Tasks
*   **Expiration:** A nightly scheduled task moves `VERIFIED` requests past their deadline to `EXPIRED` status.

## Technical Stack
*   **Language:** Java 17+
*   **Framework:** Spring Boot 3
*   **Database:** MySQL / H2
*   **Security:** Spring Security with JWT Authentication
*   **Build Tool:** Maven

## Security Measures
*   **Role-Based Access Control (RBAC):** Strict endpoint protection based on roles.
*   **IDOR Prevention:** Ownership checks on all user-specific resources.
*   **File Security:** Validation of file types (MIME), size limits, and filename sanitization.
*   **ID Obfuscation:** Public-facing IDs are obfuscated to prevent enumeration.
*   **Secure Cookies:** HttpOnly cookies for refresh tokens.

## API Endpoints (Key)

### Public
*   `GET /public/request/{id}`: View request details.
*   `POST /public/request/{id}/donate`: Submit donation proof.

### Auth
*   `POST /auth/register`: Register new user.
*   `POST /auth/login`: Login and get JWT.
*   `POST /auth/refresh`: Refresh access token.

### Student
*   `POST /student/profile`: Create/Update profile.
*   `POST /student/request`: Create funding request.
*   `POST /student/request/{id}/complete`: Submit completion proof.

### Admin
*   `GET /admin/requests`: List all requests.
*   `POST /admin/verify/{id}`: Verify a request.
*   `POST /admin/donations/{id}/verify`: Verify a donation.

## Setup & Run
1.  Configure database settings in `application.properties`.
2.  Run `mvn clean install`.
3.  Start the application: `mvn spring-boot:run`.