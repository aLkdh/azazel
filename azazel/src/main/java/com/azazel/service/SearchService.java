package com.azazel.service;

import com.azazel.domain.entity.ProjectDocument;
import com.azazel.domain.enums.AgeRating;
import com.azazel.dto.response.SearchResponse;
import com.azazel.repository.ProjectSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ProjectSearchRepository searchRepository;
    private final ElasticsearchOperations esOperations;

    /**
     * 키워드로 작품 통합 검색 (제목, 설명, 태그, 작가명, 캐릭터명)
     */
    public List<SearchResponse.ProjectResult> search(String keyword, boolean includeAdult, Pageable pageable) {
        List<AgeRating> ratings = includeAdult
                ? List.of(AgeRating.ALL, AgeRating.TEEN, AgeRating.ADULT)
                : List.of(AgeRating.ALL, AgeRating.TEEN);

        Criteria criteria = new Criteria("published").is(true)
                .and(new Criteria("ageRating").in(ratings.stream().map(Enum::name).toList()))
                .and(new Criteria()
                        .or(new Criteria("title").matches(keyword))
                        .or(new Criteria("description").matches(keyword))
                        .or(new Criteria("tags").matches(keyword))
                        .or(new Criteria("ownerUsername").matches(keyword))
                        .or(new Criteria("characterNames").matches(keyword))
                );

        CriteriaQuery query = new CriteriaQuery(criteria, pageable);
        SearchHits<ProjectDocument> hits = esOperations.search(query, ProjectDocument.class);

        return hits.stream()
                .map(SearchHit::getContent)
                .map(SearchResponse.ProjectResult::from)
                .toList();
    }

    /**
     * 태그로 검색
     */
    public List<SearchResponse.ProjectResult> searchByTag(String tag, boolean includeAdult, Pageable pageable) {
        List<AgeRating> ratings = includeAdult
                ? List.of(AgeRating.ALL, AgeRating.TEEN, AgeRating.ADULT)
                : List.of(AgeRating.ALL, AgeRating.TEEN);

        return searchRepository
                .findByPublishedTrueAndAgeRatingIn(ratings, pageable)
                .stream()
                .filter(doc -> doc.getTags() != null && doc.getTags().contains(tag))
                .map(SearchResponse.ProjectResult::from)
                .toList();
    }

    /**
     * Elasticsearch 인덱스에 작품 등록/갱신
     */
    public void indexProject(ProjectDocument document) {
        searchRepository.save(document);
    }

    /**
     * Elasticsearch 인덱스에서 작품 제거
     */
    public void deleteFromIndex(Long projectId) {
        searchRepository.deleteById(String.valueOf(projectId));
    }
}
