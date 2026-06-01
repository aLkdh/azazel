package com.azazel.controller;

import com.azazel.dto.response.SearchResponse;
import com.azazel.security.CustomUserDetails;
import com.azazel.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    /**
     * 통합 검색: 제목, 설명, 태그, 작가명, 캐릭터명
     * GET /api/search?keyword=판타지
     */
    @GetMapping
    public ResponseEntity<List<SearchResponse.ProjectResult>> search(
            @RequestParam String keyword,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        boolean adult = userDetails != null && isAdult(userDetails);
        return ResponseEntity.ok(searchService.search(keyword, adult, pageable));
    }

    /**
     * 태그 검색
     * GET /api/search/tag?tag=로맨스
     */
    @GetMapping("/tag")
    public ResponseEntity<List<SearchResponse.ProjectResult>> searchByTag(
            @RequestParam String tag,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        boolean adult = userDetails != null && isAdult(userDetails);
        return ResponseEntity.ok(searchService.searchByTag(tag, adult, pageable));
    }

    private boolean isAdult(CustomUserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADULT_USER")
                        || a.getAuthority().equals("ROLE_ADMIN"));
    }
}
