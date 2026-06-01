package com.azazel.service;

import com.azazel.domain.entity.Project;
import com.azazel.domain.entity.User;
import com.azazel.domain.enums.AgeRating;
import com.azazel.domain.enums.ProjectType;
import com.azazel.dto.request.ProjectRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.ProjectRepository;
import com.azazel.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock ProjectRepository projectRepository;
    @Mock UserRepository userRepository;

    @InjectMocks ProjectService projectService;

    User dummyUser() {
        return User.builder().id(1L).username("alice")
                .email("alice@test.com").password("pw").build();
    }

    Project dummyProject(User owner) {
        return Project.builder().id(10L).title("테스트 작품")
                .type(ProjectType.SHORT).ageRating(AgeRating.ALL)
                .owner(owner).build();
    }

    @Test
    @DisplayName("프로젝트 생성 성공")
    void createProject_success() {
        User user = dummyUser();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        Project saved = dummyProject(user);
        given(projectRepository.save(any())).willReturn(saved);

        ProjectRequest.Create req = new ProjectRequest.Create();
        setField(req, "title", "테스트 작품");
        setField(req, "type", ProjectType.SHORT);
        setField(req, "ageRating", AgeRating.ALL);

        ProjectResponse.Summary result = projectService.createProject(1L, req);

        assertThat(result.getTitle()).isEqualTo("테스트 작품");
        assertThat(result.getOwnerUsername()).isEqualTo("alice");
    }

    @Test
    @DisplayName("성인 인증 없이 성인 작품 생성 불가")
    void createProject_adultWithoutVerify() {
        User user = dummyUser(); // adultVerified = false
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        ProjectRequest.Create req = new ProjectRequest.Create();
        setField(req, "title", "성인 작품");
        setField(req, "type", ProjectType.SHORT);
        setField(req, "ageRating", AgeRating.ADULT);

        assertThatThrownBy(() -> projectService.createProject(1L, req))
                .isInstanceOf(AzazelException.class)
                .hasMessageContaining("성인 인증");
    }

    @Test
    @DisplayName("에피소드 없이 작품 공개 불가")
    void publishProject_noEpisode() {
        User user = dummyUser();
        Project project = dummyProject(user);
        given(projectRepository.findById(10L)).willReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.publishProject(10L, 1L))
                .isInstanceOf(AzazelException.class)
                .hasMessageContaining("에피소드");
    }

    @Test
    @DisplayName("소유자가 아닌 사용자는 작품 삭제 불가")
    void deleteProject_notOwner() {
        User owner = dummyUser();
        Project project = dummyProject(owner);
        given(projectRepository.findById(10L)).willReturn(Optional.of(project));

        Long otherUserId = 999L;

        assertThatThrownBy(() -> projectService.deleteProject(10L, otherUserId))
                .isInstanceOf(AzazelException.class)
                .hasMessageContaining("소유자");
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
