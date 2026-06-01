package com.azazel.domain.entity;

import com.azazel.util.JsonListConverter;
import com.azazel.util.JsonMapConverter;
import jakarta.persistence.*;
import lombok.*;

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

    @Column(nullable = false)
    private String sceneId;

    @Column(nullable = false)
    private int sceneOrder;

    private String backgroundImageUrl;
    private String bgmUrl;

    /**
     * 대사 목록 JSON (H2 호환 TEXT 컬럼)
     * 예: [{"character":"A","text":"안녕?","expression":"smile"}]
     */
    @Convert(converter = JsonListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<Map<String, Object>> dialogues;

    /**
     * 스크립트/변수 JSON (H2 호환 TEXT 컬럼)
     * 예: {"set":{"hp":10},"conditions":[{"var":"hp","op":"<=","value":0,"next":"scene_dead"}]}
     */
    @Convert(converter = JsonMapConverter.class)
    @Column(columnDefinition = "TEXT")
    private Map<String, Object> scriptData;

    @OneToMany(mappedBy = "scene", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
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
