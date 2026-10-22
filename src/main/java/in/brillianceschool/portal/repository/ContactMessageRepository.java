package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.ContactMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    @Query("SELECT c FROM ContactMessage c ORDER BY c.createdAt DESC, c.id DESC")
    List<ContactMessage> findAllByOrderByCreatedAtDesc();

    @Query("SELECT c FROM ContactMessage c ORDER BY c.createdAt DESC, c.id DESC")
    List<ContactMessage> findAllByOrderBySubmittedAtDesc();

    @Query("SELECT COUNT(c) FROM ContactMessage c WHERE c.read = false AND c.archived = false")
    long countByReadFalse();
}