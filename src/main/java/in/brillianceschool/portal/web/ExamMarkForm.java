package in.brillianceschool.portal.web;

import in.brillianceschool.portal.model.StudentRecord.ExamMark;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class ExamMarkForm {

    @NotBlank
    @Size(max = 100)
    private String examName;

    @NotBlank
    @Size(max = 80)
    private String subject;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal marks = BigDecimal.ZERO;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal maxMarks = BigDecimal.valueOf(100);

    @Size(max = 500)
    private String teacherRemarks;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate examDate = LocalDate.now();

    public ExamMarkForm() {
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String value) {
        examName = value;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String value) {
        subject = value;
    }

    public BigDecimal getMarks() {
        return marks;
    }

    public void setMarks(BigDecimal value) {
        marks = value != null ? value : BigDecimal.ZERO;
    }

    public Integer getMarksObtained() {
        return marks != null ? marks.intValue() : 0;
    }

    public void setMarksObtained(Integer marksObtained) {
        this.marks = marksObtained != null ? BigDecimal.valueOf(marksObtained) : BigDecimal.ZERO;
    }

    public BigDecimal getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(BigDecimal value) {
        maxMarks = value != null ? value : BigDecimal.valueOf(100);
    }

    public String getTeacherRemarks() {
        return teacherRemarks;
    }

    public void setTeacherRemarks(String value) {
        teacherRemarks = value;
    }

    public String getRemarks() {
        return teacherRemarks;
    }

    public void setRemarks(String value) {
        this.teacherRemarks = value;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate value) {
        examDate = value != null ? value : LocalDate.now();
    }

    public ExamMark toExamMark() {
        return new ExamMark(examName, subject, marks, maxMarks, teacherRemarks, examDate);
    }
}