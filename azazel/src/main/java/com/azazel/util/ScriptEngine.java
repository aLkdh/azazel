package com.azazel.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 비주얼노벨 간단 스크립트 엔진
 *
 * 지원 문법:
 *   set hp = 10           → 변수 선언/대입
 *   hp = hp - 1           → 사칙연산
 *   if hp <= 0 → scene_X  → 조건부 씬 분기
 *   flag_A = true         → 불리언 플래그
 */
@Slf4j
@Component
public class ScriptEngine {

    private static final Pattern SET_PATTERN   = Pattern.compile("set\\s+(\\w+)\\s*=\\s*(.+)");
    private static final Pattern ASSIGN_PATTERN = Pattern.compile("(\\w+)\\s*=\\s*(.+)");
    private static final Pattern IF_PATTERN    = Pattern.compile("if\\s+(\\w+)\\s*([<>=!]+)\\s*([\\w.]+)\\s*(?:→|->)\\s*(\\w+)");

    /**
     * scriptData의 "set" 블록을 초기 게임 상태에 반영
     * scriptData 예시: {"set": {"hp": 10, "flag_met": false}}
     */
    public Map<String, Object> applySetBlock(Map<String, Object> scriptData,
                                              Map<String, Object> gameState) {
        Map<String, Object> state = new HashMap<>(gameState);
        if (scriptData == null) return state;

        Object setBlock = scriptData.get("set");
        if (setBlock instanceof Map<?, ?> sets) {
            sets.forEach((k, v) -> state.put(String.valueOf(k), v));
        }
        return state;
    }

    /**
     * 조건 목록을 평가하여 분기할 씬 ID를 반환
     * conditions 예시:
     * [{"var":"hp","op":"<=","value":0,"next":"scene_dead"},
     *  {"var":"flag_A","op":"==","value":true,"next":"scene_good"}]
     */
    public String evaluateConditions(Map<String, Object> scriptData,
                                      Map<String, Object> gameState) {
        if (scriptData == null) return null;

        Object condBlock = scriptData.get("conditions");
        if (!(condBlock instanceof java.util.List<?> conditions)) return null;

        for (Object condObj : conditions) {
            if (!(condObj instanceof Map<?, ?> cond)) continue;
            String var   = String.valueOf(cond.get("var"));
            String op    = String.valueOf(cond.get("op"));
            Object value = cond.get("value");
            String next  = String.valueOf(cond.get("next"));

            Object current = gameState.get(var);
            if (current == null) continue;

            if (evaluate(current, op, value)) {
                return next;
            }
        }
        return null;
    }

    /**
     * "effects" 문자열을 파싱하여 게임 상태에 적용
     * effects 예시: "hp=-1,flag_met=true"
     */
    public Map<String, Object> applyEffects(String effects, Map<String, Object> gameState) {
        Map<String, Object> state = new HashMap<>(gameState);
        if (effects == null || effects.isBlank()) return state;

        for (String part : effects.split(",")) {
            part = part.trim();
            Matcher assign = ASSIGN_PATTERN.matcher(part);
            if (!assign.matches()) continue;

            String varName = assign.group(1).trim();
            String expr    = assign.group(2).trim();

            state.put(varName, resolveExpression(expr, state));
        }
        return state;
    }

    // ── 내부 평가 로직 ──────────────────────────────────────

    private boolean evaluate(Object current, String op, Object target) {
        try {
            double cur = toDouble(current);
            double tgt = toDouble(target);
            return switch (op) {
                case "<"  -> cur < tgt;
                case "<=" -> cur <= tgt;
                case ">"  -> cur > tgt;
                case ">=" -> cur >= tgt;
                case "==" -> cur == tgt;
                case "!=" -> cur != tgt;
                default   -> false;
            };
        } catch (NumberFormatException e) {
            // 문자열 비교
            if ("==".equals(op)) return String.valueOf(current).equals(String.valueOf(target));
            if ("!=".equals(op)) return !String.valueOf(current).equals(String.valueOf(target));
            return false;
        }
    }

    private Object resolveExpression(String expr, Map<String, Object> state) {
        // boolean
        if ("true".equalsIgnoreCase(expr))  return true;
        if ("false".equalsIgnoreCase(expr)) return false;

        // 숫자 리터럴
        try { return Integer.parseInt(expr); } catch (NumberFormatException ignored) {}
        try { return Double.parseDouble(expr); } catch (NumberFormatException ignored) {}

        // 사칙연산: "hp - 1" / "hp + 3"
        Pattern arith = Pattern.compile("(\\w+)\\s*([+\\-*/])\\s*([\\d.]+)");
        Matcher m = arith.matcher(expr);
        if (m.matches()) {
            String varName = m.group(1);
            String opStr   = m.group(2);
            double right   = Double.parseDouble(m.group(3));
            Object current = state.get(varName);
            if (current != null) {
                double left = toDouble(current);
                double result = switch (opStr) {
                    case "+" -> left + right;
                    case "-" -> left - right;
                    case "*" -> left * right;
                    case "/" -> right != 0 ? left / right : left;
                    default  -> left;
                };
                // 정수로 표현 가능하면 int 반환
                return (result == Math.floor(result)) ? (int) result : result;
            }
        }

        // 변수 참조
        if (state.containsKey(expr)) return state.get(expr);

        return expr; // 문자열 그대로
    }

    private double toDouble(Object val) {
        if (val instanceof Number n) return n.doubleValue();
        return Double.parseDouble(String.valueOf(val));
    }
}
