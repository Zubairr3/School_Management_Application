package in.brillianceschool.portal.web;

import in.brillianceschool.portal.model.StudentRecord;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class StudentForm {

    @NotBlank(message = "Admission number is required")
    @Pattern(regexp = "^BHS-\\d{4}-\\d{3,5}$", message = "Use BHS-YYYY-NNN.")
    @Size(max = 20)
    private String admissionNumber;

    @Size(max = 20)
    private String rollNumber = "01";

    @NotBlank(message = "Student name is required")
    @Size(max = 120)
    private String studentName;

    @NotBlank(message = "Class is required")
    @Size(max = 30)
    private String className;

    @NotBlank(message = "Section is required")
    @Size(max = 10)
    private String section = "A";

    @NotBlank(message = "Guardian name is required")
    @Size(max = 120)
    private String fatherName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number.")
    private String mobileNumber;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal attendancePercentage = BigDecimal.ZERO;

    @Min(0)
    private int daysPresent;

    @Min(0)
    private int daysAbsent;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal totalFees = BigDecimal.ZERO;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal paidFees = BigDecimal.ZERO;

    @Size(max = 72)
    private String initialPassword;

    public StudentForm() {
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public void setAdmissionNumber(String value) {
        admissionNumber = value;
    }

    public String getRollNumber() {
        if (rollNumber != null && !rollNumber.isBlank()) {
            return rollNumber.trim();
        }
        if (admissionNumber != null && admissionNumber.contains("-")) {
            String suffix = admissionNumber.substring(admissionNumber.lastIndexOf('-') + 1).trim();
            if (!suffix.isEmpty() && suffix.length() <= 20) {
                return suffix;
            }
        }
        return "01";
    }

    public void setRollNumber(String value) {
        rollNumber = (value != null && !value.isBlank()) ? value.trim() : "01";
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

    public String getGradeClass() {
        return className;
    }

    public void setGradeClass(String value) {
        this.className = value;
    }

    public String getSection() {
        return (section != null && !section.isBlank()) ? section : "A";
    }

    public void setSection(String value) {
        section = (value != null && !value.isBlank()) ? value : "A";
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String value) {
        fatherName = value;
    }

    public String getGuardianName() {
        return fatherName;
    }

    public void setGuardianName(String value) {
        this.fatherName = value;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String value) {
        mobileNumber = value;
    }

    public String getContactNumber() {
        return mobileNumber;
    }

    public void setContactNumber(String value) {
        this.mobileNumber = value;
    }

    public BigDecimal getAttendancePercentage() {
        return attendancePercentage != null ? attendancePercentage : BigDecimal.ZERO;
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

    public int getPresentDays() {
        return daysPresent;
    }

    public void setPresentDays(int value) {
        this.daysPresent = Math.max(0, value);
    }

    public int getDaysAbsent() {
        return daysAbsent;
    }

    public void setDaysAbsent(int value) {
        daysAbsent = Math.max(0, value);
    }

    public int getTotalWorkingDays() {
        return daysPresent + daysAbsent;
    }

    public void setTotalWorkingDays(int totalWorkingDays) {
        this.daysAbsent = Math.max(0, totalWorkingDays - this.daysPresent);
    }

    public BigDecimal getTotalFees() {
        return totalFees != null ? totalFees : BigDecimal.ZERO;
    }

    public void setTotalFees(BigDecimal value) {
        totalFees = value != null ? value : BigDecimal.ZERO;
    }

    public BigDecimal getPaidFees() {
        return paidFees != null ? paidFees : BigDecimal.ZERO;
    }

    public void setPaidFees(BigDecimal value) {
        paidFees = value != null ? value : BigDecimal.ZERO;
    }

    public String getInitialPassword() {
        return initialPassword;
    }

    public void setInitialPassword(String value) {
        initialPassword = value;
    }

    public StudentRecord toStudentRecord() {
        return new StudentRecord(
                admissionNumber,
                getRollNumber(),
                studentName,
                className,
                getSection(),
                fatherName,
                mobileNumber,
                getAttendancePercentage(),
                daysPresent,
                daysAbsent,
                getTotalFees(),
                getPaidFees(),
                null);
    }
}