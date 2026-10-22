package in.brillianceschool.portal.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "student_records")
public class StudentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "^BHS-\\d{4}-\\d{3,5}$", message = "Use BHS-YYYY-NNN.")
    @Column(name = "admission_number", unique = true, length = 20)
    private String admissionNumber;

    @NotBlank
    @Size(max = 20)
    @Column(name = "roll_number", length = 20)
    private String rollNumber = "01";

    @NotBlank
    @Size(max = 120)
    @Column(name = "student_name", length = 120)
    private String studentName;

    @NotBlank
    @Size(max = 30)
    @Column(name = "grade_class", length = 30)
    private String className;

    @NotBlank
    @Size(max = 10)
    @Column(name = "section", length = 10)
    private String section = "A";

    @NotBlank
    @Size(max = 120)
    @Column(name = "father_name", length = 120)
    private String fatherName;

    @NotBlank
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number.")
    @Column(name = "contact_phone", length = 10)
    private String mobileNumber;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    @Column(name = "attendance_percentage", precision = 5, scale = 2)
    private BigDecimal attendancePercentage = BigDecimal.ZERO;

    @Column(name = "days_present")
    private int daysPresent;

    @Column(name = "days_absent")
    private int daysAbsent;

    @NotNull
    @Column(name = "total_fee", precision = 10, scale = 2)
    private BigDecimal totalFees = BigDecimal.ZERO;

    @NotNull
    @Column(name = "paid_fee", precision = 10, scale = 2)
    private BigDecimal paidFees = BigDecimal.ZERO;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @ElementCollection
    @CollectionTable(name = "student_exam_marks", joinColumns = @JoinColumn(name = "student_id"))
    @OrderBy("examDate DESC, subject ASC")
    private List<ExamMark> previousExamMarks = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    @OrderBy("paidAt DESC")
    private Set<FeePayment> feePayments = new LinkedHashSet<>();

    public StudentRecord() {
    }

    public StudentRecord(String admissionNumber, String rollNumber, String studentName, String className,
                         String section, String fatherName, String mobileNumber, BigDecimal attendancePercentage,
                         int daysPresent, int daysAbsent, BigDecimal totalFees, BigDecimal paidFees, User user) {
        this.admissionNumber = admissionNumber;
        this.rollNumber = (rollNumber != null && !rollNumber.isBlank()) ? rollNumber : deriveRollNumber(admissionNumber);
        this.studentName = studentName;
        this.className = className;
        this.section = (section != null && !section.isBlank()) ? section : "A";
        this.fatherName = fatherName;
        this.mobileNumber = mobileNumber;
        this.attendancePercentage = attendancePercentage != null ? attendancePercentage : BigDecimal.ZERO;
        this.daysPresent = daysPresent;
        this.daysAbsent = daysAbsent;
        this.totalFees = totalFees != null ? totalFees : BigDecimal.ZERO;
        this.paidFees = paidFees != null ? paidFees : BigDecimal.ZERO;
        this.user = user;
    }

    @PrePersist
    @PreUpdate
    void ensureDefaults() {
        if (rollNumber == null || rollNumber.isBlank()) {
            rollNumber = deriveRollNumber(admissionNumber);
        }
        if (section == null || section.isBlank()) {
            section = "A";
        }
        if (attendancePercentage == null) {
            attendancePercentage = BigDecimal.ZERO;
        }
        if (totalFees == null) {
            totalFees = BigDecimal.ZERO;
        }
        if (paidFees == null) {
            paidFees = BigDecimal.ZERO;
        }
    }

    private static String deriveRollNumber(String admissionNo) {
        if (admissionNo != null && admissionNo.contains("-")) {
            String suffix = admissionNo.substring(admissionNo.lastIndexOf('-') + 1).trim();
            if (!suffix.isEmpty() && suffix.length() <= 20) {
                return suffix;
            }
        }
        return "01";
    }

    public BigDecimal getPendingFees() {
        BigDecimal total = totalFees != null ? totalFees : BigDecimal.ZERO;
        BigDecimal paid = paidFees != null ? paidFees : BigDecimal.ZERO;
        return total.subtract(paid).max(BigDecimal.ZERO);
    }

    public void addExamMark(ExamMark mark) {
        previousExamMarks.add(mark);
    }

    public void addFeePayment(FeePayment payment) {
        feePayments.add(payment);
        payment.setStudent(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public void setAdmissionNumber(String value) {
        admissionNumber = value;
        if (rollNumber == null || rollNumber.isBlank() || "01".equals(rollNumber)) {
            rollNumber = deriveRollNumber(value);
        }
    }

    public String getRollNumber() {
        return (rollNumber != null && !rollNumber.isBlank()) ? rollNumber : deriveRollNumber(admissionNumber);
    }

    public void setRollNumber(String value) {
        rollNumber = (value != null && !value.isBlank()) ? value.trim() : deriveRollNumber(admissionNumber);
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String value) {
        studentName = value;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String value) {
        className = value;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String value) {
        section = value;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String value) {
        fatherName = value;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String value) {
        mobileNumber = value;
    }

    public BigDecimal getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(BigDecimal value) {
        attendancePercentage = value != null ? value : BigDecimal.ZERO;
    }

    public int getDaysPresent() {
        return daysPresent;
    }

    public void setDaysPresent(int value) {
        daysPresent = Math.max(0, value);
    }

    public int getDaysAbsent() {
        return daysAbsent;
    }

    public void setDaysAbsent(int value) {
        daysAbsent = Math.max(0, value);
    }

    public BigDecimal getTotalFees() {
        return totalFees;
    }

    public void setTotalFees(BigDecimal value) {
        totalFees = value != null ? value : BigDecimal.ZERO;
    }

    public BigDecimal getPaidFees() {
        return paidFees;
    }

    public void setPaidFees(BigDecimal value) {
        paidFees = value != null ? value : BigDecimal.ZERO;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User value) {
        user = value;
    }

    public List<ExamMark> getPreviousExamMarks() {
        return previousExamMarks;
    }

    public Set<FeePayment> getFeePayments() {
        return feePayments;
    }

    // --- Compatibility Alias Methods for DataInitializer, Templates & Services ---
    public void setGradeClass(String gradeClass) {
        this.className = gradeClass;
    }

    public String getGradeClass() {
        return this.className;
    }

    public void setGuardianName(String guardianName) {
        this.fatherName = guardianName;
    }

    public String getGuardianName() {
        return this.fatherName;
    }

    public void setContactNumber(String contactNumber) {
        this.mobileNumber = contactNumber;
    }

    public String getContactNumber() {
        return this.mobileNumber;
    }

    public void setPresentDays(int presentDays) {
        this.daysPresent = Math.max(0, presentDays);
    }

    public int getPresentDays() {
        return this.daysPresent;
    }

    public void setTotalWorkingDays(int totalWorkingDays) {
        this.daysAbsent = Math.max(0, totalWorkingDays - this.daysPresent);
    }

    public int getTotalWorkingDays() {
        return this.daysPresent + this.daysAbsent;
    }

    public List<ExamMark> getExamMarks() {
        return this.previousExamMarks;
    }

    @Embeddable
    public static class ExamMark {

        @Column(name = "exam_name", length = 100)
        private String examName;

        @Column(name = "subject", length = 80)
        private String subject;

        @Column(name = "marks", precision = 7, scale = 2)
        private BigDecimal marks = BigDecimal.ZERO;

        @Column(name = "max_marks", precision = 7, scale = 2)
        private BigDecimal maxMarks = BigDecimal.valueOf(100);

        @Column(name = "teacher_remarks", length = 500)
        private String teacherRemarks;

        @Column(name = "exam_date")
        private LocalDate examDate = LocalDate.now();

        public ExamMark() {
        }

        public ExamMark(String examName, String subject, BigDecimal marks, BigDecimal maxMarks, String teacherRemarks, LocalDate examDate) {
            this.examName = examName;
            this.subject = subject;
            this.marks = marks != null ? marks : BigDecimal.ZERO;
            this.maxMarks = maxMarks != null ? maxMarks : BigDecimal.valueOf(100);
            this.teacherRemarks = teacherRemarks;
            this.examDate = examDate != null ? examDate : LocalDate.now();
        }

        public String getExamName() {
            return examName;
        }

        public void setExamName(String examName) {
            this.examName = examName;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public BigDecimal getMarks() {
            return marks;
        }

        public void setMarks(BigDecimal marks) {
            this.marks = marks != null ? marks : BigDecimal.ZERO;
        }

        public BigDecimal getMarksObtained() {
            return marks;
        }

        public void setMarksObtained(int marksObtained) {
            this.marks = BigDecimal.valueOf(marksObtained);
        }

        public void setMarksObtained(BigDecimal marksObtained) {
            this.marks = marksObtained != null ? marksObtained : BigDecimal.ZERO;
        }

        public BigDecimal getMaxMarks() {
            return maxMarks;
        }

        public void setMaxMarks(BigDecimal maxMarks) {
            this.maxMarks = maxMarks != null ? maxMarks : BigDecimal.valueOf(100);
        }

        public void setMaxMarks(int maxMarks) {
            this.maxMarks = BigDecimal.valueOf(maxMarks);
        }

        public String getTeacherRemarks() {
            return teacherRemarks;
        }

        public void setTeacherRemarks(String teacherRemarks) {
            this.teacherRemarks = teacherRemarks;
        }

        public String getRemarks() {
            return teacherRemarks;
        }

        public void setRemarks(String remarks) {
            this.teacherRemarks = remarks;
        }

        public LocalDate getExamDate() {
            return examDate;
        }

        public void setExamDate(LocalDate examDate) {
            this.examDate = examDate != null ? examDate : LocalDate.now();
        }

        public String getGrade() {
            if (marks == null || maxMarks == null || maxMarks.signum() <= 0) {
                return "Needs support";
            }
            BigDecimal percentage = marks.multiply(BigDecimal.valueOf(100)).divide(maxMarks, 4, RoundingMode.HALF_UP);
            if (percentage.compareTo(BigDecimal.valueOf(90)) >= 0) return "A1";
            if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) return "A2";
            if (percentage.compareTo(BigDecimal.valueOf(70)) >= 0) return "B1";
            if (percentage.compareTo(BigDecimal.valueOf(60)) >= 0) return "B2";
            if (percentage.compareTo(BigDecimal.valueOf(50)) >= 0) return "C";
            return "Needs support";
        }
    }
}