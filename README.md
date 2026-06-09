
# Trust & Donate - Education Crowdfunding Platform (MVP)

## Overview
Trust & Donate is a backend platform designed to facilitate verified educational crowdfunding. It connects students in need with donors while ensuring transparency and trust. The platform acts as a facilitator, verifying student requests and ensuring funds are directed to the student's educational institution.

## Architecture & Core Features

### Architecture Note
This project is a **backend-only** application that provides a REST API. It does not include any user interface (UI) code. A separate frontend application (e.g., a web app built with React, Vue, or Angular, or a mobile app) is required to interact with this API. The visual presentation, including responsiveness and alignment on different devices (PC, tablet, mobile), must be handled by the frontend client.

---

### 1. User Roles
*   **Student:** Can create profile, submit funding requests, and upload proof of completion.
*   **Donor:** Can view verified requests and make donations (via manual proof submission).
*   **Admin:** Verifies requests, manages users, verifies donations, and oversees fund disbursement.

### 2. Request Status Lifecycle
The platform provides end-to-end tracking of each funding request. The status transitions ensure transparency for students, donors, and administrators at every step. A request must be fully documented before it can be reviewed.

*   `CREATED`: A student submits a new funding request. It is not yet public and is pending admin review.
*   `READY_FOR_REVIEW`: The student has completed their profile, provided specific request details (college, course, etc.), and uploaded necessary documents.
*   `VERIFIED`: An admin has reviewed and approved the request, including all supporting documents. The request is now public and can receive donations.
*   `REJECTED`: An admin has rejected the request. The reason for rejection is recorded.
*   `FUNDED`: The total verified donations have met the amount requested. The request is no longer open for new donations.
*   `PAYMENT CONFIRMED`: The admin has successfully transferred the collected funds to the student's educational institution.
*   `COMPLETED`: The student has uploaded the final fee payment receipt and a thank-you message, successfully closing the trust loop.
*   `EXPIRED`: The request's funding deadline has passed, and it was not fully funded. This is handled by an automated nightly task.

### 4. Data Models
The platform is built on three core data models to manage the entire crowdfunding lifecycle.

#### 1. Student Data (Full Structure)
This model captures all information related to a student's funding request.

*   **Basic Info:** `full_name`, `age`, `phone` (private), `email`.
*   **Family Info:** `parent_name`, `parent_phone` (private).
*   **Education Info:** `college_name`, `course`, `year`, `student_id_number`.
*   **Fee Info (CORE):** `total_fee`, `pending_amount`, `deadline_date`, `fee_structure_file` (PDF/image).
*   **College Payment Info:** `college_payment_type` (bank/link), `college_payment_details`, `college_website`, `college_contact`.
*   **Proof Section:** `college_id_card`, `admission_letter`, `fee_receipt`, `video_proof`.
*   **Story:** A detailed narrative including background and consequences if not funded.
*   **Verification (ADMIN CONTROL):** `is_student_verified`, `is_parent_verified`, `is_college_verified`, `verification_notes`.
*   **Status:** `funding_status` (pending/partial/completed), `amount_raised`.

#### 2. Donor Data (Smart & Clean)
This model focuses on donor activity and transaction history.

*   **Basic Info:** `donor_id`, `name`, `phone` (OTP verified), `email`.
*   **Activity:** `total_donated_amount`, `students_supported_count`.
*   **Transaction Data:** `transaction_id`, `student_id` (linked), `amount_paid`, `payment_proof` (receipt upload), `payment_date`.
*   **Trust Layer:** `is_verified_donor` flag.

#### 3. Admin Data (Full Control System)
This model provides administrators with the tools for management and oversight.

*   **Admin Profile:** `admin_id`, `name`, `role` (super admin/verifier/support).
*   **Student Management:** Full access to view, approve, reject, and edit student data.
*   **Verification Logs:** A complete audit trail of all verification actions (`student_id`, `verified_by`, `verification_type`, `timestamp`).
*   **Fraud Detection Flags:** `duplicate_phone_flag`, `duplicate_document_flag`, `suspicious_activity_flag`.
*   **Transactions Monitoring:** View all donor payments and match them to student funding.
*   **Dashboard Metrics:** Aggregated data for `Total students`, `Total funded`, `Total money flow`, `Pending cases`.

### 3. Application Workflow
The platform is designed around three core user journeys, each optimized for speed, clarity, and trust.

#### 1. The Student Journey: Creating a Request (Goal: < 3 minutes)
The student journey is designed to be comprehensive, ensuring high-trust campaigns.

**Process:**
1.  **Profile Setup:** Student creates or updates their basic identity profile.
2.  **Initial Request:** Student creates a funding request (Status: `CREATED`).
3.  **Completion:** Student adds specific college/course details and uploads required documents (Status: `READY_FOR_REVIEW`).
4.  **Management:** The student can edit or delete the request only while the status is `CREATED`.
5.  **Validation:** Automated fraud checks (`duplicate_phone_flag`, etc.) are triggered during the review process.

#### 2. The Admin Journey: Verification Panel (Goal: < 1 minute decision)
The admin panel is optimized for quick and accurate decision-making.

**Review Process:**
*   Admins see a list of requests filtering for those `READY_FOR_REVIEW`.
*   Clicking a request opens a detailed view showing all submitted data, document previews, and the student's contact information.

**Verification Checklist:**
*   `[ ] Identity Checked` (`identityChecked`)
*   `[ ] College Confirmed` (`collegeConfirmed`)
*   `[ ] Fee Demand Verified` (`feeDemandLetterVerified`)
*   `[ ] Guardian Contacted` (`guardianContacted`)
*   `[ ] Parent Verified` (`parentVerified`)

**Actions:**
*   **Approve:** Changes status to `VERIFIED` and makes the request public. The request is locked from student edits.
*   **Reject:** Changes status to `REJECTED` and requires a reason.
*   **Request More Info:** Sends a notification to the student (future feature).

#### 3. The Donor Journey: The High-Trust Donation Page (Goal: Trust in < 5 seconds)
The public request page is designed to build immediate trust and encourage donations.

**Page Layout:**
*   **Top Section:** Partial Name (e.g., "Rahul K."), College, Course, and a clear Progress Bar showing Goal vs. Raised.
*   **Trust Section:** Prominent verification badges: `✔ Student Verified`, `✔ Documents Verified`, `✔ College Verified`.
*   **Story:** The student's short, compelling reason.
*   **Proof:** Secure links to public-facing proof documents like a video appeal or the final completion receipt. Private documents are never exposed.
*   **Payment Info:** A clear statement: "Funds go directly to the college."
*   **Donation Box:** Simple amount entry with a breakdown of platform/gateway fees.

#### 4. System Logic & Status Flow
The core flow is simple and transparent:
1.  **Student creates request** → Status becomes `CREATED`.
2.  **Student completes details/docs** → Status becomes `READY_FOR_REVIEW`.
3.  **Admin verifies** → Status becomes `VERIFIED`.
4.  **Donor views** the `VERIFIED` request and donates.
5.  **Admin verifies donation** → The `fundedAmount` is updated.
6.  **If `fundedAmount` >= `amountNeeded`** → Status becomes `FUNDED`.
6.  The full lifecycle is detailed in the "Request Status Lifecycle" section above.

### 5. Trust Rules & MVP Principles
*   **Mandatory Trust Rules:**
    *   Never show full personal data to the public.
    *   Always show verification badges on donor-facing pages.
    *   Always show funding progress.
    *   Always message that funds go directly to the college.
*   **MVP Limitations:**
    *   No heavy KYC during initial student signup.
    *   Only 2 documents are required to create a request.
    *   Verification of students and donations is a manual admin process.

### 6. Automated Tasks
*   **Request Expiration:** A nightly scheduled task (`@Scheduled`) finds all `VERIFIED` requests where the deadline has passed and moves them to the `EXPIRED` status.

## Technical Stack
*   **Language:** Java 17+
*   **Framework:** Spring Boot 3
*   **Database:** MySQL / H2 (for testing)
*   **Security:** Spring Security with JWT Authentication
*   **Build Tool:** Maven

## Security Architecture (Detailed)
This application implements a "Security First" approach, addressing common OWASP vulnerabilities through multiple defense layers.

### 1. Authentication & Authorization
*   **Stateless JWT:** Uses JSON Web Tokens (JWT) for authentication. No session state is stored on the server.
*   **Role-Based Access Control (RBAC):** Strictly enforces permissions via Spring Security.
    *   `STUDENT`: Can only access/modify their own data.
    *   `DONOR`: Can view public data and manage their own donations.
    *   `ADMIN`: Has elevated privileges for verification and oversight.
*   **Password Security:** Passwords are hashed using **BCrypt** (Strength 10).
*   **Brute Force Protection:** User accounts are temporarily locked after multiple consecutive failed login attempts to prevent credential stuffing.

### 2. Data & Privacy Protection
*   **IDOR (Insecure Direct Object References) Prevention:**
    *   **Files:** Access to `/files/{filename}` is **not static**. It is intercepted by `SecureFileController`, which checks database records to ensure the requester (User) actually owns the file or has Admin privileges before streaming the content.
    *   **API Resources:** Controllers validate that the `requestId` belongs to the logged-in `studentId` before returning sensitive details.
*   **User Enumeration Prevention:** Registration endpoints return a generic success response even if the email already exists, preventing attackers from scanning for valid email addresses.

### 3. File Upload Security
*   **Magic Number Validation:** The system reads the actual binary file header to verify the content type (PDF, JPG, PNG), preventing extension spoofing (e.g., uploading a `.exe` script renamed to `.jpg`).
*   **Path Traversal Protection:** Filenames are sanitized, and strict canonical path checks ensure file operations cannot escape the designated upload directory.
*   **Non-Executable Storage:** Files are stored outside the web root and served securely via code, preventing malicious script execution on the server.

### 4. Network Security
*   **CORS (Cross-Origin Resource Sharing):** Configured to allow requests only from trusted frontend domains (configurable via `cors.allowed-origins`).
*   **Security Headers:** `X-Frame-Options` and `X-Content-Type-Options` are enforced to prevent clickjacking and MIME-sniffing attacks.
*   **Information Leakage Prevention:** Global Exception Handling ensures stack traces and internal database errors are never exposed to the client.

## System Architecture & Data Flow

### 1. Request & Verification Flow
1.  **Submission:** Student submits data. Files are saved to disk with UUID-based filenames; paths are stored in the database.
2.  **Review:** Admin authenticates. `SecureFileController` grants Admin access to view private documents (ID cards, Fee structure).
3.  **Decision:** Admin verifies. Status updates to `VERIFIED`. Data becomes read-only for the student.

### 2. Secure Document Access Flow
When a user requests a file (e.g., `GET /files/xyz-123.pdf`):
1.  **Authentication:** JWT Filter validates the token and extracts the User context.
2.  **Authorization Logic (`SecureFileController`):**
    *   **Is Admin?** → **Grant Access**.
    *   **Is Student Document?** → Check if `User.id == Document.student_id` → **Grant/Deny**.
    *   **Is Donation Proof?** → Check if `User.id == Donation.donor_id` → **Grant/Deny**.
    *   **Is Completion Receipt?** → If Request is `COMPLETED`, **Grant (Public)**. Else, Owner only.
3.  **Response:** The file is streamed securely, or a `403 Forbidden` is returned.

## Configuration
The application can be configured through `src/main/resources/application.properties` and environment variables.

The application uses environment variables for sensitive information.

*   `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`: Connection details for the MySQL database.
*   `JWT_SECRET`: Secret key used for signing JSON Web Tokens.
*   `APP_BASE_URL`: The base URL of the server (e.g., `http://localhost:8080`).
*   `FILE_UPLOAD_DIR`: The local directory for storing uploaded files. Defaults to `${user.home}/trust-and-donate-uploads`.
*   `file.upload.dir`: The local directory for storing uploaded files. Defaults to `${user.home}/trust-and-donate-uploads`.
*   `cors.allowed-origins`: Comma-separated list of frontend URLs allowed to access the API (e.g., `http://localhost:5173,https://your-frontend.com`).

**Important Note:**
*   **Admin Password:** The default admin password in `DataInitializer.java` is `admin123`. This is insecure and should be changed immediately in a production environment.

## API Endpoints

#### Auth (Public)
*   `POST /auth/register`: Register new user.
*   `POST /auth/login`: Login and get JWT.
*   `POST /auth/refresh`: Refresh access token.

#### Public (Open Access)
*   `GET /public/request/{requestIdString}`: View the public details of a single request.
*   `POST /public/request/{requestIdString}/donate`: Submit proof of an offline donation for a request.
*   `GET /files/{filename}`: Access uploaded files. Access is controlled by user role and ownership (e.g., only an admin or the file's owner can view private documents).

#### Payment (Authenticated User - *Currently Not Implemented*)
*   `POST /payment/create-order`: Creates a Razorpay order for an online donation (TODO).
*   `POST /payment/verify`: Verifies the Razorpay payment signature and records the donation (TODO).

#### Student Profile (Role: `STUDENT`)
*   `POST /student/profile`: Create/Update basic identity profile.
*   `GET /student/profile/me`: Get the current student's profile.

#### Student Requests (Role: `STUDENT`)
*   `POST /student/request`: Create a new, detailed funding request.
*   `GET /student/request`: Get all requests for the logged-in student.
*   `GET /student/request/{id}`: Get a single request by ID.
*   `GET /student/request/{id}/tracking`: Get the tracking history for a request.
*   `DELETE /student/request/{requestId}`: Delete a request (only allowed if status is `CREATED`).
*   `POST /student/request/{id}/upload-receipt`: Submit completion proof (fee receipt).

#### Donor (Role: `DONOR`)
*   `GET /donor/requests`: Search for verified requests with filters.
*   `GET /donor/request/{id}`: Get a single verified request by ID.
*   `GET /donor/request/{id}/tracking`: Get the tracking history for a request.
*   `POST /donor/fund/{requestId}`: Fund a request (used for internal tracking, not direct payment).

#### Admin (Role: `ADMIN`)
*   `GET /admin/requests`: List all requests.
*   `GET /admin/request/{id}`: Get full details of a single request.
*   `GET /admin/request/{id}/tracking`: Get the tracking history for a request.
*   `POST /admin/verify/{id}`: Verify a request.
*   `POST /admin/reject/{id}`: Reject a `CREATED` request with a reason.
*   `GET /admin/donations/unverified`: Get a list of all donations awaiting verification.
*   `POST /admin/donations/{donationId}/verify`: Verify a submitted donation proof. This updates the request's funded amount.
*   `POST /admin/request/{requestId}/transfer-complete`: Mark a `FUNDED` request as `DISBURSED`.
*   `POST /admin/request/{requestId}/update`: Post a general message to a request's public timeline.
*   `GET /admin/audit-logs`: View the admin action audit log.

## Setup & Run
1.  **Prerequisites:** Java 17+, Maven.
2.  **Clone the repository.**
3.  **Configure the application:**
    *   Open `src/main/resources/application.properties`.
    *   Set your MySQL database connection details (`spring.datasource.url`, `username`, `password`).
    *   Set `cors.allowed-origins` to your frontend application's URL.
    *   (Optional) Change the `file.upload.dir` to a desired absolute path.
4.  **Build the project:** `mvn clean install`.
5.  **Run the application:** `mvn spring-boot:run`.
6.  **First Login:** The application will start on `http://localhost:8080`. It is critical to change this password in a production environment.
