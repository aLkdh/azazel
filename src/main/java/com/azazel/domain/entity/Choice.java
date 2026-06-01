package com.azazel.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "choices")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Choice extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scene_id", nullable = false)
    private Scene scene;

    @Column(nullable = false, length = 300)
    private String text;

    @Column(nullable = false)
    private String nextSceneId;

    // 조건부 선택지: 예) "hp > 5"
    private String condition;

    // 선택 시 적용할 변수 변경: 예) "hp=-1,flag_A=true"
    private String effects;

    private int displayOrder;

    public void update(String text, String nextSceneId, String condition, String effects) {
        this.text = text;
        this.nextSceneId = nextSceneId;
        this.condition = condition;
        this.effects = effects;
    }
}
