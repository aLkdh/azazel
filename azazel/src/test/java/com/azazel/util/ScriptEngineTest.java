package com.azazel.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class ScriptEngineTest {

    ScriptEngine engine;

    @BeforeEach
    void setUp() {
        engine = new ScriptEngine();
    }

    @Test
    @DisplayName("set 블록으로 초기 변수 설정")
    void applySetBlock() {
        Map<String, Object> script = Map.of("set", Map.of("hp", 10, "gold", 50));
        Map<String, Object> state = engine.applySetBlock(script, new HashMap<>());

        assertThat(state.get("hp")).isEqualTo(10);
        assertThat(state.get("gold")).isEqualTo(50);
    }

    @Test
    @DisplayName("조건 평가 - hp <= 0 이면 분기")
    void evaluateConditions_dead() {
        Map<String, Object> script = Map.of(
                "conditions", List.of(
                        Map.of("var", "hp", "op", "<=", "value", 0, "next", "scene_dead")
                )
        );
        Map<String, Object> state = Map.of("hp", 0);

        String next = engine.evaluateConditions(script, state);
        assertThat(next).isEqualTo("scene_dead");
    }

    @Test
    @DisplayName("조건 불충족 시 null 반환")
    void evaluateConditions_noMatch() {
        Map<String, Object> script = Map.of(
                "conditions", List.of(
                        Map.of("var", "hp", "op", "<=", "value", 0, "next", "scene_dead")
                )
        );
        Map<String, Object> state = Map.of("hp", 10);

        String next = engine.evaluateConditions(script, state);
        assertThat(next).isNull();
    }

    @Test
    @DisplayName("effects 적용 - hp 감소")
    void applyEffects_subtract() {
        Map<String, Object> state = new HashMap<>(Map.of("hp", 10));
        Map<String, Object> result = engine.applyEffects("hp=hp-3", state);

        assertThat(result.get("hp")).isEqualTo(7);
    }

    @Test
    @DisplayName("effects 적용 - 플래그 설정")
    void applyEffects_flag() {
        Map<String, Object> state = new HashMap<>();
        Map<String, Object> result = engine.applyEffects("flag_met=true", state);

        assertThat(result.get("flag_met")).isEqualTo(true);
    }

    @Test
    @DisplayName("effects 복합 적용 - 여러 변수 동시 변경")
    void applyEffects_multiple() {
        Map<String, Object> state = new HashMap<>(Map.of("hp", 10, "gold", 100));
        Map<String, Object> result = engine.applyEffects("hp=hp-2,gold=gold+50", state);

        assertThat(result.get("hp")).isEqualTo(8);
        assertThat(result.get("gold")).isEqualTo(150);
    }

    @Test
    @DisplayName("scriptData가 null이어도 안전하게 처리")
    void nullScript_safe() {
        Map<String, Object> state = engine.applySetBlock(null, new HashMap<>());
        assertThat(state).isEmpty();

        String next = engine.evaluateConditions(null, new HashMap<>());
        assertThat(next).isNull();
    }
}
