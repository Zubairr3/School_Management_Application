package in.brillianceschool.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_payments")
public class FeePayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "receipt_number", unique = true, length = 40)
    private String receiptNumber;

    @NotNull
    @DecimalMin("0.01")
    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date")
    private LocalDate paymentDate = LocalDate.now();

    @Column(name = "payment_mode", length = 32)
    private String paymentMode = "CASH";

    @Column(name = "remarks", length = 255)
    private String remarks;

    @Column(name = "paid_at", updatable = false)
    private LocalDateTime paidAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentRecord student;

    public FeePayment() {
    }

    public FeePayment(String receiptNumber, BigDecimal amount) {
        this.receiptNumber = receiptNumber;
        this.amount = amount;
        this.paidAt = LocalDateTime.now();
        this.paymentDate = this.paidAt.toLocalDate();
    }

    @PrePersist
    void onPersist() {
        if (paidAt == null) {
            paidAt = LocalDateTime.now();
        }
        if (paymentDate == null) {
            paymentDate = paidAt.toLocalDate();
        }
        if (paymentMode == null || paymentMode.isBlank()) {
            paymentMode = "CASH";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getPaymentDate() {
        if (paymentDate != null) {
            return paymentDate;
        }
        return paidAt != null ? paidAt.toLocalDate() : LocalDate.now();
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMode() {
        return paymentMode != null ? paymentMode : "CASH";
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = (paymentMode != null && !paymentMode.isBlank()) ? paymentMode : "CASH";
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getPaidAt() {
        if (paidAt != null) {
            return paidAt;
        }
        return paymentDate != null ? paymentDate.atStartOfDay() : LocalDateTime.now();
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public StudentRecord getStudent() {
        return student;
    }

    public void setStudent(StudentRecord value) {
        student = value;
    }
}