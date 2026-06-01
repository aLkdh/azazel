package com.azazel.service;

import com.azazel.domain.entity.Comment;
import com.azazel.domain.entity.Project;
import com.azazel.domain.entity.User;
import com.azazel.dto.response.CommentResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.CommentRepository;
import com.azazel.repository.ProjectRepository;
import com.azazel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public Page<CommentResponse.Info> getComments(Long projectId, Pageable pageable) {
        return commentRepository
                .findByProjectIdAndDeletedFalseOrderByCreatedAtDesc(projectId, pageable)
                .map(CommentResponse.Info::from);
    }

    @Transactional
    public CommentResponse.Info addComment(Long projectId, Long userId, String content) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> AzazelException.notFound("작품을 찾을 수 없습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));

        Comment comment = Comment.builder()
                .project(project)
                .user(user)
                .content(content)
                .build();

        return CommentResponse.Info.from(commentRepository.save(comment));
    }

    @Transactional
    public CommentResponse.Info updateComment(Long commentId, Long userId, String content) {
        Comment comment = findComment(commentId);
        verifyAuthor(comment, userId);
        comment.update(content);
        return CommentResponse.Info.from(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = findComment(commentId);
        verifyAuthor(comment, userId);
        comment.delete();
    }

    private Comment findComment(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("댓글을 찾을 수 없습니다."));
    }

    private void verifyAuthor(Comment comment, Long userId) {
        if (!comment.getUser().getId().equals(userId)) {
            throw AzazelException.forbidden("댓글 작성자만 수정/삭제할 수 있습니다.");
        }
    }
}
