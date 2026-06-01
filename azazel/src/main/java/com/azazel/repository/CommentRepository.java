package com.azazel.repository;

import com.azazel.domain.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByProjectIdAndDeletedFalseOrderByCreatedAtDesc(Long projectId, Pageable pageable);
}
