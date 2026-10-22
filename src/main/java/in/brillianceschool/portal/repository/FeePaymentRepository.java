package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.FeePayment;
import in.brillianceschool.portal.model.StudentRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {

    @Query("SELECT f FROM FeePayment f WHERE f.student = :student ORDER BY f.paidAt DESC, f.id DESC")
    List<FeePayment> findByStudentOrderByPaymentDateDesc(@Param("student") StudentRecord student);

    @Query("SELECT f FROM FeePayment f WHERE f.student = :student ORDER BY f.paidAt DESC, f.id DESC")
    List<FeePayment> findByStudentOrderByPaidAtDesc(@Param("student") StudentRecord student);

    boolean existsByReceiptNumber(String receiptNumber);
}