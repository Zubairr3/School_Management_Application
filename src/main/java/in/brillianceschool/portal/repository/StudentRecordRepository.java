package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.StudentRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRecordRepository extends JpaRepository<StudentRecord, Long> {

    @EntityGraph(attributePaths = {"user", "previousExamMarks", "feePayments"})
    @Query("SELECT s FROM StudentRecord s ORDER BY s.studentName ASC, s.id ASC")
    List<StudentRecord> findAllByOrderByStudentNameAsc();

    @EntityGraph(attributePaths = {"user", "previousExamMarks", "feePayments"})
    @Query("SELECT s FROM StudentRecord s ORDER BY s.className ASC, s.studentName ASC, s.id ASC")
    List<StudentRecord> findAllByOrderByClassNameAscStudentNameAsc();

    @EntityGraph(attributePaths = {"user", "previousExamMarks", "feePayments"})
    @Query("SELECT s FROM StudentRecord s WHERE LOWER(s.admissionNumber) = LOWER(:admissionNo)")
    Optional<StudentRecord> findByAdmissionNoIgnoreCase(@Param("admissionNo") String admissionNo);

    @EntityGraph(attributePaths = {"user", "previousExamMarks", "feePayments"})
    @Query("SELECT s FROM StudentRecord s WHERE LOWER(s.admissionNumber) = LOWER(:admissionNumber)")
    Optional<StudentRecord> findByAdmissionNumberIgnoreCase(@Param("admissionNumber") String admissionNumber);

    @EntityGraph(attributePaths = {"user", "previousExamMarks", "feePayments"})
    @Query("SELECT s FROM StudentRecord s WHERE s.user IS NOT NULL AND LOWER(s.user.username) = LOWER(:username)")
    Optional<StudentRecord> findByUserUsernameIgnoreCase(@Param("username") String username);
}
