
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
The platform is designed around three core user journeys, each optimized for speed, clarity, and trust.

#### 1. The Student Journey: Creating a Request (Goal: < 3 minutes)
The student form is designed to be simple and fast, collecting only the essential information for a campaign.

**Form Fields:**
*   **Education:** College Name, Course, Year, Register/Roll Number.
*   **Funding:** Amount Needed, Deadline.
*   **Story:** A brief reason for the request (max 200 words).
*   **Documents:** Upload Fee Structure and Student ID/Admission Proof (2 required documents, max 2MB each).
*   **Declaration:** Checkboxes confirming information is true and that funds go directly to the college.

**Process:**
1.  Student fills the single-page form.
2.  On submission, the request is saved with status `CREATED`.
3.  The student can edit or delete the request only while the status is `CREATED`.

#### 2. The Admin Journey: Verification Panel (Goal: < 1 minute decision)
The admin panel is optimized for quick and accurate decision-making.

**Review Process:**
*   Admins see a list of all requests with key details (Student Name, College, Amount, Status).
*   Clicking a request opens a detailed view showing all submitted data, document previews, and the student's contact information.

**Verification Checklist:**
*   `[ ] Identity Checked`
*   `[ ] College Verified`
*   `[ ] Fee Verified`
*   `[ ] Student Contacted`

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
*   **Proof:** Blurred previews of the Fee Receipt and Student ID to prove their existence without revealing sensitive data.
*   **Payment Info:** A clear statement: "Funds go directly to the college."
*   **Donation Box:** Simple amount entry with a breakdown of platform/gateway fees.

#### 4. System Logic & Status Flow
The core flow is simple and transparent:
1.  **Student submits** → Status becomes `CREATED`.
2.  **Admin verifies** → Status becomes `VERIFIED`.
3.  **Donor views** the `VERIFIED` request and donates.
4.  **Admin verifies donation** → The `fundedAmount` is updated.
5.  **If `fundedAmount` >= `amountNeeded`** → Status becomes `FUNDED`.
6.  The full lifecycle is detailed in the "Request Status Lifecycle" section above.

### 4. Trust Rules & MVP Principles
*   **Mandatory Trust Rules:**
    *   Never show full personal data to the public.
    *   Always show verification badges on donor-facing pages.
    *   Always show funding progress.
    *   Always message that funds go directly to the college.
*   **MVP Limitations:**
    *   No heavy KYC during initial student signup.
    *   Only 2 documents are required to create a request.
    *   Verification of students and donations is a manual admin process.

### 5. Automated Tasks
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

**`application.properties`:**
*   `spring.datasource.*`: Configure your MySQL database connection details (URL, username, password).
*   `app.base-url`: The base URL of the server, used for generating file links (e.g., `http://localhost:8080`).
*   `file.upload.dir`: The local directory for storing uploaded files. Defaults to `${user.home}/trust-and-donate-uploads`.
*   `cors.allowed-origins`: Comma-separated list of frontend URLs allowed to access the API (e.g., `http://localhost:5173,https://your-frontend.com`).

**Important Note:**
*   **Admin Password:** The default admin password in `DataInitializer.java` is `admin123`. This is insecure and should be changed immediately in a production environment.

## API Endpoints

#### Auth (Public)
*   `POST /auth/register`: Register new user.
*   `POST /auth/login`: Login and get JWT.
*   `POST /auth/refresh`: Refresh access token.

#### Public (No Auth Required)
*   `GET /public/request/{id}`: View the full public details of a single request, including its tracking timeline and completion proof.
*   `POST /public/request/{id}/donate`: Submit proof of an offline donation for a request.
*   `GET /files/{filename}`: Access uploaded files. Access is controlled by user role and ownership (e.g., only an admin or the file's owner can view private documents).

#### Payment (Authenticated User)
*   `POST /payment/create-order`: Creates a Razorpay order for an online donation.
*   `POST /payment/verify`: Verifies the Razorpay payment signature and records the donation.


#### Student (Role: `STUDENT`)
*   `POST /student/profile`: Create/Update basic identity profile.
*   `POST /student/request`: Create a new, detailed funding request.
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
4.  **Build the project:** `mvn clean install`.
5.  **Run the application:** `mvn spring-boot:run`.
6.  **First Login:** The application will start on `http://localhost:8080`. A default admin user is created with email `admin@trustanddonate.com` and password `admin123`. It is critical to change this password in a production environment.
 
 
