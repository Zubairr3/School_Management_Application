package in.brillianceschool.portal.repository;

import in.brillianceschool.portal.model.GalleryCategory;
import in.brillianceschool.portal.model.GalleryImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GalleryImageRepository extends JpaRepository<GalleryImage, Long> {

    @Query("SELECT g FROM GalleryImage g ORDER BY g.id DESC")
    List<GalleryImage> findAllByOrderByIdDesc();

    @Query("SELECT g FROM GalleryImage g ORDER BY g.createdAt DESC, g.id DESC")
    List<GalleryImage> findAllByOrderByCreatedAtDesc();

    @Query("SELECT g FROM GalleryImage g WHERE g.published = true ORDER BY g.id DESC")
    List<GalleryImage> findAllByPublishedTrueOrderByIdDesc();

    @Query("SELECT g FROM GalleryImage g WHERE g.category = :category ORDER BY g.id DESC")
    List<GalleryImage> findAllByCategoryOrderByIdDesc(@Param("category") GalleryCategory category);

    @Query("SELECT g FROM GalleryImage g WHERE g.published = true AND g.category = :category ORDER BY g.id DESC")
    List<GalleryImage> findAllByPublishedTrueAndCategoryOrderByIdDesc(@Param("category") GalleryCategory category);
}