package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.SchoolEvent;
import in.brillianceschool.portal.model.SchoolEventType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolEventRepository extends JpaRepository<SchoolEvent, Long> {

    @Query("SELECT e FROM SchoolEvent e ORDER BY e.eventDate ASC, e.id ASC")
    List<SchoolEvent> findAllByOrderByEventDateAsc();

    @Query("SELECT e FROM SchoolEvent e ORDER BY e.createdAt DESC, e.id DESC")
    List<SchoolEvent> findAllByOrderByCreatedAtDesc();

    @Query("SELECT e FROM SchoolEvent e WHERE e.eventType = :eventType ORDER BY e.eventDate ASC, e.id ASC")
    List<SchoolEvent> findAllByEventTypeOrderByEventDateAsc(@Param("eventType") SchoolEventType eventType);

    @Query("SELECT e FROM SchoolEvent e WHERE e.eventDate >= :fromDate ORDER BY e.eventDate ASC, e.id ASC")
    List<SchoolEvent> findUpcomingEvents(@Param("fromDate") LocalDate fromDate);
}