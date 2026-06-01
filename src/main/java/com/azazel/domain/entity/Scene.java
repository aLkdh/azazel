package com.azazel.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "scenes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Scene extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "episode_id", nullable = false)
    private Episode episode;

    @Column(nullable = false, unique = true)
    private String sceneId; // 예: "scene_1"

    @Column(nullable = false)
    private int sceneOrder;

    private String backgroundImageUrl;
    private String bgmUrl;

    // JSON 컬럼: 대사 목록
    // [{"character": "A", "text": "안녕?", "spriteUrl": "...", "expression": "happy"}]
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<Map<String, Object>> dialogues;

    // JSON 컬럼: 스크립트 변수/조건 처리
    // {"set": {"hp": 10}, "conditions": [{"var": "hp", "op": "<=", "value": 0, "next": "scene_dead"}]}
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Object> scriptData;

    @OneToMany(mappedBy = "scene", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Choice> choices = new ArrayList<>();

    public void update(String backgroundImageUrl, String bgmUrl,
                       List<Map<String, Object>> dialogues, Map<String, Object> scriptData) {
        this.backgroundImageUrl = backgroundImageUrl;
        this.bgmUrl = bgmUrl;
        this.dialogues = dialogues;
        this.scriptData = scriptData;
    }

    public void reorder(int newOrder) {
        this.sceneOrder = newOrder;
    }
}
