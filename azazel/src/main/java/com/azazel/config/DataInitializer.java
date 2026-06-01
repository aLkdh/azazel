package com.azazel.config;

import com.azazel.domain.entity.*;
import com.azazel.domain.enums.AgeRating;
import com.azazel.domain.enums.ProjectType;
import com.azazel.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Profile("!test")          // 테스트 프로파일에서는 실행 안 함
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final EpisodeRepository episodeRepository;
    private final SceneRepository sceneRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) return; // 이미 데이터 있으면 스킵

        log.info(">>> 샘플 데이터 초기화 시작");

        // ── 사용자 ──────────────────────────────────────
        User admin = userRepository.save(User.builder()
                .username("admin")
                .email("admin@azazel.com")
                .password(passwordEncoder.encode("admin1234!"))
                .bio("Azazel 관리자")
                .build());

        User alice = userRepository.save(User.builder()
                .username("alice")
                .email("alice@example.com")
                .password(passwordEncoder.encode("alice1234!"))
                .bio("판타지 소설가")
                .build());

        // ── 프로젝트 ──────────────────────────────────────
        Project project = projectRepository.save(Project.builder()
                .title("별이 지는 밤")
                .description("두 남녀가 폐허가 된 도시에서 만나는 로맨스 비주얼노벨")
                .type(ProjectType.EPISODE)
                .ageRating(AgeRating.ALL)
                .tags(List.of("로맨스", "판타지", "포스트아포칼립스"))
                .owner(alice)
                .build());

        // ── 에피소드 ──────────────────────────────────────
        Episode ep1 = episodeRepository.save(Episode.builder()
                .project(project)
                .title("1화 - 만남")
                .description("두 주인공의 첫 만남")
                .episodeNumber(1)
                .build());

        // ── 씬 1 ──────────────────────────────────────
        Scene scene1 = sceneRepository.save(Scene.builder()
                .episode(ep1)
                .sceneId("scene_1")
                .sceneOrder(1)
                .backgroundImageUrl(null)
                .bgmUrl(null)
                .dialogues(List.of(
                        Map.of("character", "나레이션", "text", "모든 것이 끝난 세상. 하지만 아직 살아있는 사람들이 있다."),
                        Map.of("character", "아리아", "text", "거기 누구야?", "expression", "surprised")
                ))
                .scriptData(Map.of("set", Map.of("met_aria", true, "trust_aria", 0)))
                .build());

        // ── 씬 2 ──────────────────────────────────────
        Scene scene2 = sceneRepository.save(Scene.builder()
                .episode(ep1)
                .sceneId("scene_2_friendly")
                .sceneOrder(2)
                .dialogues(List.of(
                        Map.of("character", "주인공", "text", "안녕. 해치지 않아.", "expression", "smile"),
                        Map.of("character", "아리아", "text", "...그래. 나도 그래.", "expression", "relieved")
                ))
                .scriptData(Map.of("set", Map.of("trust_aria", 10)))
                .build());

        Scene scene3 = sceneRepository.save(Scene.builder()
                .episode(ep1)
                .sceneId("scene_2_cautious")
                .sceneOrder(3)
                .dialogues(List.of(
                        Map.of("character", "주인공", "text", "..."),
                        Map.of("character", "아리아", "text", "말이 없는 사람이네.", "expression", "nervous")
                ))
                .scriptData(Map.of("set", Map.of("trust_aria", -5)))
                .build());

        // ── 선택지 ──────────────────────────────────────
        scene1.getChoices().add(Choice.builder()
                .scene(scene1)
                .text("친근하게 인사한다")
                .nextSceneId("scene_2_friendly")
                .displayOrder(1)
                .effects("trust_aria=+10")
                .build());

        scene1.getChoices().add(Choice.builder()
                .scene(scene1)
                .text("침묵을 지킨다")
                .nextSceneId("scene_2_cautious")
                .displayOrder(2)
                .effects("trust_aria=-5")
                .build());

        sceneRepository.save(scene1);

        // 프로젝트 공개
        ep1.publish();
        project.publish();
        episodeRepository.save(ep1);
        projectRepository.save(project);

        log.info(">>> 샘플 데이터 초기화 완료");
        log.info("    계정: admin@azazel.com / admin1234!");
        log.info("    계정: alice@example.com / alice1234!");
        log.info("    H2 콘솔: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:azazel)");
    }
}
