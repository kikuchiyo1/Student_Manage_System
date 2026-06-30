package com.scms.ai;

import com.scms.service.SelectionService;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * AI 成绩合理性校验服务（教师端）
 * <p>
 * 教师录入成绩后，AI 自动校验成绩异常（分数过高/过低、批量同分、成绩断层），
 * 提醒教师核对修正，保证成绩录入规范性。
 *
 * @author SCMS
 */
@Service
public class ScoreValidationService {

    @Autowired
    private SelectionService selectionService;

    /**
     * 校验某课程全部成绩的合理性
     *
     * @return {hasAnomaly, anomalies:[]}
     */
    public Map<String, Object> validate(Long courseId) {
        List<SelectionVO> roster = selectionService.selectByCourseId(courseId);
        List<String> anomalies = new ArrayList<>();

        // 仅分析已录入成绩的记录
        List<SelectionVO> scored = new ArrayList<>();
        for (SelectionVO s : roster) {
            if (s.getScore() != null) {
                scored.add(s);
            }
        }
        if (scored.isEmpty()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("hasAnomaly", false);
            r.put("anomalies", Collections.singletonList("当前课程暂无已录入成绩，无法校验。"));
            return r;
        }

        // 计算均值与标准差
        double avg = scored.stream().mapToDouble(s -> s.getScore().doubleValue()).average().orElse(0);
        double variance = scored.stream().mapToDouble(s -> Math.pow(s.getScore().doubleValue() - avg, 2)).average().orElse(0);
        double stdDev = Math.sqrt(variance);

        // 1. 单条成绩异常（过高>98 或 过低<40）
        for (SelectionVO s : scored) {
            double sc = s.getScore().doubleValue();
            if (sc > 98) {
                anomalies.add("【成绩偏高】" + s.getStudentName() + " 成绩 " + sc + " 分，接近满分，建议核对是否录入有误");
            } else if (sc < 40) {
                anomalies.add("【成绩偏低】" + s.getStudentName() + " 成绩 " + sc + " 分，明显偏低，建议核对");
            }
            // 成绩断层：与均值差距超 2 倍标准差
            if (stdDev > 0 && Math.abs(sc - avg) > 2 * stdDev) {
                anomalies.add("【成绩断层】" + s.getStudentName() + " 成绩 " + sc + " 分，偏离均值(" + round(avg) + ")较大，可能存在异常");
            }
        }

        // 2. 批量同分检测（同一分数出现 >=3 次）
        Map<BigDecimal, List<String>> sameScoreMap = new HashMap<>();
        for (SelectionVO s : scored) {
            sameScoreMap.computeIfAbsent(s.getScore(), k -> new ArrayList<>()).add(s.getStudentName());
        }
        for (Map.Entry<BigDecimal, List<String>> entry : sameScoreMap.entrySet()) {
            if (entry.getValue().size() >= 3) {
                anomalies.add("【批量同分】成绩 " + entry.getKey() + " 分共有 " + entry.getValue().size()
                        + " 人相同（" + String.join("、", entry.getValue()) + "），建议核对是否存在批量误录");
            }
        }

        // 3. 全部相同分（极端异常）
        if (sameScoreMap.size() == 1) {
            anomalies.add("【全员同分】全班成绩均为 " + scored.get(0).getScore() + " 分，疑似成绩未区分录入，请重点核查");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("courseId", courseId);
        result.put("totalScored", scored.size());
        result.put("avgScore", round(avg));
        result.put("stdDev", round(stdDev));
        result.put("hasAnomaly", !anomalies.isEmpty());
        result.put("anomalies", anomalies);
        result.put("summary", anomalies.isEmpty()
                ? "成绩录入规范，未发现异常。"
                : "共检测到 " + anomalies.size() + " 项异常，请教师核对修正。");
        return result;
    }

    /**
     * 录入前预检（单个成绩是否异常）
     */
    public Map<String, Object> validateBeforeInput(Long courseId, BigDecimal score) {
        List<String> warnings = new ArrayList<>();
        double sc = score.doubleValue();
        if (sc > 98) {
            warnings.add("成绩接近满分(" + sc + ")，请确认录入无误");
        }
        if (sc < 40) {
            warnings.add("成绩明显偏低(" + sc + ")，请确认录入无误");
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("score", sc);
        r.put("hasWarning", !warnings.isEmpty());
        r.put("warnings", warnings);
        return r;
    }

    private double round(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
