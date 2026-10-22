# Brilliance School Portal: Project Manifest & Handover (v2.2)

## 1. Executive Overview & Specifications

**Institution:** BRILLIANCE ENGLISH MEDIUM HIGH SCHOOL  
**Address:** Degree College Road, Penukonda, Sri Sathya Sai District, Andhra Pradesh 515110  
**Coordinates:** `14.0818° N, 77.5936° E`  
**Contact Placeholders:** `+91 98765 43210`, `+91 91234 56789`, `info@brillianceschool.in`, `admissions@brillianceschool.in`  
**Motto:** LIGHTED TO ENLIGHTEN  
**Official Socials:** Instagram: [`@brilliancehighschool`](https://www.instagram.com/brilliancehighschool/)

## 2. Complete File Tree

```text
School Project/
├── .env.example
├── .gitignore
├── PROJECT_MANIFEST.md
├── README.md
├── database/
│   ├── schema.sql
│   └── migration/
│       ├── V2__upgrade_legacy_portal.sql
│       └── V3__uploads_and_attachments.sql
├── pom.xml
├── setup-local.ps1
├── uploads/
│   ├── gallery/
│   └── notices/
└── src/
    ├── main/
    │   ├── java/in/brillianceschool/portal/
    │   │   ├── BrillianceSchoolApplication.java
    │   │   ├── config/
    │   │   │   ├── CsrfViewAdvice.java
    │   │   │   ├── DataInitializer.java
    │   │   │   ├── SecurityConfig.java
    │   │   │   └── WebMvcConfig.java
    │   │   ├── controller/
    │   │   │   ├── CalendarController.java
    │   │   │   ├── PrincipalController.java
    │   │   │   ├── PublicFormController.java
    │   │   │   ├── PublicSiteController.java
    │   │   │   └── StudentPortalController.java
    │   │   ├── model/
    │   │   │   ├── AdmissionEnquiry.java
    │   │   │   ├── Announcement.java
    │   │   │   ├── AnnouncementCategory.java
    │   │   │   ├── ContactMessage.java
    │   │   │   ├── EnquiryStatus.java
    │   │   │   ├── FeePayment.java
    │   │   │   ├── GalleryCategory.java
    │   │   │   ├── GalleryImage.java
    │   │   │   ├── SchoolEvent.java
    │   │   │   ├── SchoolEventType.java
    │   │   │   ├── StudentRecord.java
    │   │   │   ├── TargetAudience.java
    │   │   │   ├── User.java
    │   │   │   ├── UserRole.java
    │   │   │   └── UserRoleConverter.java
    │   │   ├── repository/
    │   │   │   ├── AdmissionEnquiryRepository.java
    │   │   │   ├── AnnouncementRepository.java
    │   │   │   ├── ContactMessageRepository.java
    │   │   │   ├── FeePaymentRepository.java
    │   │   │   ├── GalleryImageRepository.java
    │   │   │   ├── SchoolEventRepository.java
    │   │   │   ├── StudentRecordRepository.java
    │   │   │   └── UserRepository.java
    │   │   ├── service/
    │   │   │   ├── FileStorageService.java
    │   │   │   └── SchoolManagementService.java
    │   │   └── web/
    │   │       ├── AccountForm.java
    │   │       ├── ExamMarkForm.java
    │   │       └── StudentForm.java
    │   └── resources/
    │       ├── application.yml
    │       ├── static/
    │       │   ├── css/style.css
    │       │   ├── images/logo.jpeg
    │       │   └── js/main.js
    │       └── templates/
    │           ├── about.html
    │           ├── academics.html
    │           ├── admissions.html
    │           ├── admin-dashboard.html
    │           ├── admin/dashboard.html
    │           ├── calendar.html
    │           ├── contact.html
    │           ├── gallery.html
    │           ├── index.html
    │           ├── layout.html
    │           ├── login.html
    │           ├── notices.html
    │           ├── student-portal.html
    │           └── student/dashboard.html
    └── test/java/in/brillianceschool/portal/
        ├── SchoolPortalIntegrationTest.java
        └── model/AdmissionEnquiryValidationTest.java
```