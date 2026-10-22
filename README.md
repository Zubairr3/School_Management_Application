# Brilliance School Portal (v2.2)

A Thymeleaf multi-page school website and management portal for **BRILLIANCE ENGLISH MEDIUM HIGH SCHOOL**, Degree College Road, Penukonda. Built with Java 21, Spring Boot 3.3.13, Spring Security 6, Spring Data JPA / Hibernate 6, Jakarta Bean Validation, and PostgreSQL 16.

## Architectural Audit & Features Delivered (v2.2 Changelog)

### 1. Build, Startup, JPA Repositories & PostgreSQL Schema Migrations
- **Zero `PartTree` / `SemanticQueryBuilder` Crashes**: All Spring Data JPA repositories (`StudentRecordRepository`, `AdmissionEnquiryRepository`, `ContactMessageRepository`, `AnnouncementRepository`, `FeePaymentRepository`, `GalleryImageRepository`, `UserRepository`, and `SchoolEventRepository`) use explicit `@Query` JPQL definitions and `@EntityGraph` annotations (`open-in-view: false` safe).
- **PostgreSQL 16 DDL & Migration Safety (`schema.sql`, `V2__upgrade_legacy_portal.sql`, `V3__uploads_and_attachments.sql`)**: Safe `DO $$ ... EXCEPTION WHEN others THEN ... END $$` numeric casting (`USING ROUND(...)`), idempotent foreign key creation (`fk_student_user`), and schema alignment across all 9 tables (`users`, `student_records`, `student_exam_marks`, `fee_payments`, `announcements`, `school_events`, `admission_enquiries`, `contact_messages`, `gallery_items`).
- **Unified Thymeleaf Layout**: All 14 templates use `th:replace="~{layout :: layout(~{::title}, ~{::main})}"` with safe fragment parameter precedence in `layout.html`.

### 2. Essential School Portal Features
- **Interactive Event Calendar (`SchoolEvent`, `SchoolEventType`, `SchoolEventRepository`, `CalendarController`, `calendar.html`)**:
  - Public and student-accessible interactive calendar at `/calendar` (and `/portal/student/calendar`) with category filters (`EXAM`, `HOLIDAY`, `EVENT`, `CULTURAL`, `SPORTS`, `MEETING`) and real-time search.
  - Integrated into the Student Portal (`/portal/student`) and managed by Admins/Principals via `POST /admin/events` and `POST /admin/events/{id}/delete` in `/admin/dashboard`.
- **Student Attendance & Fee Summary (`StudentPortalController`, `student-portal.html`, `DataInitializer`)**:
  - Displays student attendance percentage (`94.5%`), days present/absent (`189P / 11A` out of `200` working days), fee summary (`Total ₹35,000.00`, `Paid ₹20,000.00`, `Pending ₹15,000.00`), and itemized fee payment receipt history (`RCPT-2026-101A`).
- **Notice Board & Circular Downloads (`FileStorageService`, `SchoolManagementService`, `notices.html`)**:
  - Supports collision-free UUID uploads of `.pdf`, `.jpg`, `.jpeg`, `.png`, and `.webp` files into `uploads/notices/` and `uploads/gallery/`, with inline image previews, one-click PDF/image downloads, and automatic disk deletion when removed or replaced.

### 3. Configurable Mock Data & Placeholders (`application.yml` & `contact.html`)
- **Phones & WhatsApp**: `+91 98765 43210` (Primary Office), `+91 91234 56789` (Admissions Helpline), WhatsApp `919876543210`.
- **Emails**: `info@brillianceschool.in` and `admissions@brillianceschool.in`.
- **Campus Address & Google Maps Coordinates**: Degree College Road, Penukonda, Sri Sathya Sai District, AP 515110 (`14.0818° N, 77.5936° E` embedded Google Map on `/contact`).

## Run Locally on Port 8081

```powershell
mvn clean verify
mvn clean spring-boot:run
```

Open `http://localhost:8081`. Default seed accounts:
- **Principal (Admin):** `principal` / `Brilliance@2026` (`ROLE_ADMIN` -> `/admin/dashboard`)
- **Office Admin (Admin):** `admin_office` / `Office@2026` (`ROLE_ADMIN` -> `/admin/dashboard`)
- **Demo Student:** `BHS-2026-101` / `Student@101` (`ROLE_STUDENT` -> `/portal/student`)
