package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.Announcement;
import in.brillianceschool.portal.model.AnnouncementCategory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT a FROM Announcement a ORDER BY a.publishedDate DESC, a.id DESC")
    List<Announcement> findAllByOrderByPublishedDateDesc();

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT a FROM Announcement a ORDER BY a.publishedDate DESC, a.id DESC")
    List<Announcement> findAllByOrderByPublishDateDesc();

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT a FROM Announcement a ORDER BY a.createdAt DESC, a.id DESC")
    List<Announcement> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT a FROM Announcement a WHERE a.category = :category ORDER BY a.publishedDate DESC, a.id DESC")
    List<Announcement> findAllByCategoryOrderByPublishedDateDesc(@Param("category") AnnouncementCategory category);
}