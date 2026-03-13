<<<<<<< HEAD
# Trust & Donate - Education Crowdfunding Platform (MVP)

## Overview
Trust & Donate is a backend platform designed to facilitate verified educational crowdfunding. It connects students in need with donors while ensuring transparency and trust. The platform acts as a facilitator, verifying student requests and ensuring funds are directed to educational institutions.

## Core Features

### Architecture Note
This project is a **backend-only** application that provides a REST API. It does not include any user interface (UI) code. A separate frontend application (e.g., a web app built with React, Vue, or Angular, or a mobile app) is required to interact with this API. The visual presentation, including responsiveness and alignment on different devices (PC, tablet, mobile), must be handled by the frontend client.

---

### 1. User Roles
*   **Student:** Can create profile, submit funding requests, and upload proof of completion.
*   **Donor:** Can view verified requests and make donations (via manual proof submission).
*   **Admin:** Verifies requests, manages users, verifies donations, and oversees fund disbursement.

### 2. Request Status Lifecycle
The platform provides end-to-end tracking of each funding request. The status transitions ensure transparency for students, donors, and administrators at every step.

*   `CREATED`: A student submits a new funding request. It is not yet public and is pending admin review.
*   `VERIFIED`: An admin has reviewed and approved the request, including all supporting documents. The request is now public and can receive donations.
*   `REJECTED`: An admin has rejected the request. The reason for rejection is recorded.
*   `FUNDED`: The total verified donations have met the amount requested. The request is no longer open for new donations.
*   `DISBURSED`: The admin has successfully transferred the collected funds to the student's educational institution.
*   `COMPLETED`: The student has uploaded the final fee payment receipt and a thank-you message, successfully closing the trust loop.
*   `EXPIRED`: The request's funding deadline has passed, and it was not fully funded. This is handled by an automated nightly task.

### 3. Application Workflow

#### Student Application
1.  **Profile Creation:** Students create a profile with personal, contact, and college details, including the institution's payment information (UPI/Bank Account).
2.  **Request Submission:** Students submit a funding request with the required amount, deadline, purpose, and supporting documents (ID, Fee Structure, etc.).
3.  **Urgency Calculation:** The system automatically calculates an urgency level (`LOW`, `MEDIUM`, `HIGH`) based on the deadline.
4.  **Status:** The request starts in the `CREATED` state, visible only to the student and admins.
5.  **Cancellation:** Students can delete their request if it is still in the `CREATED` status (e.g., to correct mistakes). This safely removes the record and all uploaded documents.

#### Admin Verification
1.  **Review:** An admin reviews the student's profile, request details, and all uploaded documents.
2.  **Verification Badges:** The admin marks specific checks as complete (`Identity Checked`, `College Confirmed`, `Fee Demand Verified`, `Guardian Contacted`).
3.  **Approval/Rejection:** The admin can either approve the request, changing its status to `VERIFIED`, or reject it with a reason.
4.  **Public Visibility:** Only `VERIFIED` requests are visible on the public platform for donors to see.

#### Donation Process (Concierge Model)
1.  **Public View:** Donors browse `VERIFIED` requests on a public page.
2.  **Offline Payment:** Donors make a payment directly to the institution's bank account or UPI ID displayed on the request page.
3.  **Proof Submission:** Donors upload a payment screenshot/receipt via the portal for the specific request they funded.
4.  **Admin Donation Verification:** An admin reviews the submitted donation proof.
5.  **Funding Update:** Upon verification, the admin marks the donation as verified. The system automatically updates the request's `fundedAmount`.
6.  **Fully Funded:** If `fundedAmount` meets or exceeds `amountRequested`, the request status automatically changes to `FUNDED`. A "Request fully funded!" event is added to the timeline.

#### Fund Release & Completion
1.  **Disbursement:** Once a request is `FUNDED`, an admin transfers the total amount to the college and marks the request as `DISBURSED`. A "Funds transferred to the institution" event is added to the timeline.
2.  **Student Confirmation:** The student is notified that funds have been disbursed.
3.  **Completion Proof:** The student pays their fees and uploads the final fee receipt and an optional thank-you message.
4.  **Final Status:** The request status moves to `COMPLETED`.
5.  **Full Transparency:** The public request page now shows the completion proof and thank-you message, closing the loop and building donor trust.

### 4. Automated Tasks
*   **Request Expiration:** A nightly scheduled task (`@Scheduled`) finds all `VERIFIED` requests where the deadline has passed and moves them to the `EXPIRED` status.

## Technical Stack
*   **Language:** Java 17+
*   **Framework:** Spring Boot 3
*   **Database:** MySQL / H2 (for testing)
*   **Security:** Spring Security with JWT Authentication
*   **Build Tool:** Maven

## Security Measures
*   **Role-Based Access Control (RBAC):** Strict endpoint protection using `@PreAuthorize` based on user roles (`STUDENT`, `DONOR`, `ADMIN`).
*   **IDOR Prevention:** Ownership checks on all user-specific resources to ensure users can only access their own data.
*   **File Security:** Validation of file types (MIME), size limits, and filename sanitization.
*   **ID Obfuscation:** Public-facing request IDs are obfuscated using a simple XOR and radix conversion to prevent sequential enumeration.
*   **Secure Cookies & JWT:** Stateless authentication using JWT. Refresh tokens are stored securely and can be used to issue new access tokens.

## Configuration
The application can be configured through `src/main/resources/application.properties` and environment variables.

**`application.properties`:**
*   `spring.datasource.*`: Configure your MySQL database connection details (URL, username, password).
*   `app.base-url`: The base URL of the server, used for generating file links (e.g., `http://localhost:8080`).
*   `file.upload.dir`: The local directory for storing uploaded files. Defaults to `${user.home}/trust-and-donate-uploads`. It's recommended to use an absolute path in production.
*   `cors.allowed-origins`: Comma-separated list of frontend URLs allowed to access the API (e.g., `http://localhost:5173,https://your-frontend.com`).

**Important Notes:**
*   **File Serving:** The path in `WebConfig.java` (`.addResourceLocations("file:C:/uploads/")`) must be updated to match your `file.upload.dir` configuration for files to be served correctly. It is highly recommended to use a more robust file serving strategy in production (e.g., serving from a dedicated web server like Nginx or using a cloud storage service).
*   **Admin Password:** The default admin password in `DataInitializer.java` is `admin123`. This is insecure and should be changed immediately in a production environment.

## API Endpoints

#### Auth (Public)
*   `POST /auth/register`: Register new user.
*   `POST /auth/login`: Login and get JWT.
*   `POST /auth/refresh`: Refresh access token.

#### Public (No Auth Required)
*   `GET /public/request/{id}`: View the full public details of a single request, including its tracking timeline and completion proof.
*   `POST /public/request/{id}/donate`: Submit proof of an offline donation for a request.
*   `GET /files/{filename}`: Access uploaded files (e.g., donation screenshots, completion receipts).

#### Student (Role: `STUDENT`)
*   `POST /student/profile`: Create/Update profile.
*   `POST /student/request`: Create funding request.
*   `GET /student/request`: Get all requests for the logged-in student.
*   `DELETE /student/request/{id}`: Delete a request (only allowed if status is `CREATED`).
*   `POST /student/request/{id}/upload-receipt`: Submit completion proof (fee receipt).

#### Admin (Role: `ADMIN`)
*   `GET /admin/requests`: List all requests.
*   `POST /admin/verify/{id}`: Verify a request.
*   `POST /admin/reject/{id}`: Reject a `CREATED` request with a reason.
*   `GET /admin/donations/unverified`: Get a list of all donations awaiting verification.
*   `POST /admin/donations/{donationId}/verify`: Verify a submitted donation proof. This updates the request's funded amount.
*   `POST /admin/request/{requestId}/transfer-complete`: Mark a `FUNDED` request as `DISBURSED`.
*   `POST /admin/request/{requestId}/update`: Post a general message to a request's public timeline.

## Setup & Run
1.  **Prerequisites:** Java 17+, Maven.
2.  **Clone the repository.**
3.  **Configure the application:**
    *   Open `src/main/resources/application.properties`.
    *   Set your MySQL database connection details (`spring.datasource.url`, `username`, `password`).
    *   Set `cors.allowed-origins` to your frontend application's URL.
    *   (Optional) Change the `file.upload.dir` to a desired absolute path.
4.  **Update File Serving Path:**
    *   In `src/main/java/com/trustanddonate/backend/mvp_v1/config/WebConfig.java`, modify the path in `.addResourceLocations()` to match your `file.upload.dir`. For example: `file:/path/to/your/uploads/`.
5.  **Build the project:** `mvn clean install`.
6.  **Run the application:** `mvn spring-boot:run`.
7.  **First Login:** The application will start on `http://localhost:8080`. A default admin user is created with email `admin@trustanddonate.com` and password `admin123`. It is critical to change this password in a production environment.#   m v p  
 
=======
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
