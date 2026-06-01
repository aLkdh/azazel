package com.azazel.repository;

import com.azazel.domain.entity.ProjectDocument;
import com.azazel.domain.enums.AgeRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface ProjectSearchRepository extends ElasticsearchRepository<ProjectDocument, String> {

    Page<ProjectDocument> findByPublishedTrueAndAgeRatingIn(
            List<AgeRating> ageRatings, Pageable pageable);
}
