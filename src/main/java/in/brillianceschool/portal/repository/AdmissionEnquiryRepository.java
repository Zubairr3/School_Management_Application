package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.AdmissionEnquiry;
import in.brillianceschool.portal.model.EnquiryStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdmissionEnquiryRepository extends JpaRepository<AdmissionEnquiry, Long> {

    @Query("SELECT e FROM AdmissionEnquiry e ORDER BY e.submittedAt DESC, e.id DESC")
    List<AdmissionEnquiry> findAllByOrderBySubmittedAtDesc();

    @Query("SELECT e FROM AdmissionEnquiry e ORDER BY e.submittedAt DESC, e.id DESC")
    List<AdmissionEnquiry> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(e) FROM AdmissionEnquiry e WHERE e.read = false AND e.archived = false")
    long countByReadFalse();

    @Query("SELECT COUNT(e) FROM AdmissionEnquiry e WHERE e.status = :status")
    long countByStatus(@Param("status") EnquiryStatus status);
}