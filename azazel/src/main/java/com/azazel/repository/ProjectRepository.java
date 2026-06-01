package com.azazel.repository;

import com.azazel.domain.entity.Project;
import com.azazel.domain.enums.AgeRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Page<Project> findByPublishedTrueAndAgeRatingIn(List<AgeRating> ageRatings, Pageable pageable);

    Page<Project> findByOwnerIdAndPublishedTrue(Long ownerId, Pageable pageable);

    List<Project> findByOwnerId(Long ownerId);

    @Query("SELECT p FROM Project p WHERE p.published = true AND :tag MEMBER OF p.tags AND p.ageRating IN :ageRatings")
    Page<Project> findByTagAndAgeRatings(@Param("tag") String tag,
                                          @Param("ageRatings") List<AgeRating> ageRatings,
                                          Pageable pageable);

    @Query("SELECT p FROM Project p JOIN p.collaborators c WHERE c.user.id = :userId")
    List<Project> findCollaboratingProjects(@Param("userId") Long userId);
}
