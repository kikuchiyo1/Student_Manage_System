package com.scms.ai;

import com.scms.entity.Student;
import com.scms.service.SelectionService;
import com.scms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 学生薄弱点识别服务（教师端）
 * <p>
 * 基于学生历次成绩数据，智能筛查成绩波动大、挂科风险高、学业薄弱的学生，
 * 生成重点关注学生名单，辅助教师针对性教学。
 *
 * @author SCMS
 */
@Service
public class WeaknessService {

    @Autowired
    private SelectionService selectionService;
    @Autowired
    private StudentService studentService;

    /**
     * 筛查重点关注学生（学业薄弱名单）
     *
     * @return 薄弱学生列表，按风险分降序
     */
    public List<Map<String, Object>> identifyWeakStudents() {
        List<Student> allStudents = studentService.list();
        List<Map<String, Object>> weakList = new ArrayList<>();

        for (Student student : allStudents) {
            List<Map<String, Object>> scores = selectionService.selectStudentScores(student.getStudentId());
            if (scores == null || scores.isEmpty()) {
                continue;
            }
            Map<String, Object> analysis = analyzeScores(scores);
            double riskScore = (double) analysis.get("riskScore");
            // 仅返回中等风险及以上
            if (riskScore >= 40) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("studentId", student.getStudentId());
                item.put("studentNo", student.getStudentNo());
                item.put("studentName", student.getName());
                item.put("className", student.getMajor());
                item.putAll(analysis);
                weakList.add(item);
            }
        }
        weakList.sort((a, b) -> Double.compare((Double) b.get("riskScore"), (Double) a.get("riskScore")));
        return weakList;
    }

    /**
     * 单个学生详细薄弱点分析
     */
    public Map<String, Object> analyzeStudent(Long studentId) {
        Student student = studentService.getById(studentId);
        List<Map<String, Object>> scores = selectionService.selectStudentScores(studentId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", studentId);
        result.put("studentName", student == null ? "" : student.getName());
        result.put("scores", scores);
        if (scores == null || scores.isEmpty()) {
            result.put("riskScore", 0);
            result.put("level", "暂无数据");
            result.put("report", "该学生暂无已结课成绩数据。");
            return result;
        }
        Map<String, Object> analysis = analyzeScores(scores);
        result.putAll(analysis);
        result.put("report", buildReport(student == null ? "" : student.getName(), scores, analysis));
        return result;
    }

    /**
     * 分析成绩数据，计算风险分
     */
    private Map<String, Object> analyzeScores(List<Map<String, Object>> scores) {
        List<Double> scoreList = scores.stream()
                .filter(s -> s.get("score") != null)
                .map(s -> ((Number) s.get("score")).doubleValue())
                .collect(Collectors.toList());

        double avg = scoreList.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        long failCount = scoreList.stream().filter(s -> s < 60).count();
        double minScore = scoreList.stream().mapToDouble(Double::doubleValue).min().orElse(0);

        // 标准差（成绩波动）
        double stdDev = 0;
        if (scoreList.size() > 1) {
            double mean = avg;
            double variance = scoreList.stream().mapToDouble(d -> Math.pow(d - mean, 2)).average().orElse(0);
            stdDev = Math.sqrt(variance);
        }

        // 风险分计算（0-100，越高越需关注）
        double riskScore = 0;
        // 因素1：平均分低
        if (avg < 60) riskScore += 40;
        else if (avg < 70) riskScore += 25;
        else if (avg < 75) riskScore += 10;
        // 因素2：挂科数
        riskScore += failCount * 15;
        // 因素3：成绩波动大
        if (stdDev > 15) riskScore += 20;
        else if (stdDev > 10) riskScore += 10;
        riskScore = Math.min(100, riskScore);

        // 薄弱学科（最低分）
        String weakestCourse = "";
        double weakestScore = 100;
        for (Map<String, Object> s : scores) {
            if (s.get("score") != null) {
                double sc = ((Number) s.get("score")).doubleValue();
                if (sc < weakestScore) {
                    weakestScore = sc;
                    weakestCourse = (String) s.get("courseName");
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("avgScore", round(avg));
        result.put("failCount", failCount);
        result.put("totalCourses", scoreList.size());
        result.put("stdDev", round(stdDev));
        result.put("weakestCourse", weakestCourse);
        result.put("weakestScore", round(weakestScore));
        result.put("riskScore", round(riskScore));
        result.put("level", riskToLevel(riskScore));
        return result;
    }

    private String riskToLevel(double risk) {
        if (risk >= 70) return "高风险";
        if (risk >= 40) return "中风险";
        if (risk >= 20) return "低风险";
        return "正常";
    }

    private String buildReport(String name, List<Map<String, Object>> scores, Map<String, Object> analysis) {
        StringBuilder sb = new StringBuilder();
        sb.append("【AI学生薄弱点分析报告】\n");
        sb.append("学生：").append(name).append("\n\n");
        sb.append("一、学业概况\n");
        sb.append("  已修").append(analysis.get("totalCourses")).append("门，平均分").append(analysis.get("avgScore"));
        sb.append("，挂科").append(analysis.get("failCount")).append("门，成绩波动(标准差)").append(analysis.get("stdDev")).append("。\n\n");
        sb.append("二、薄弱学科\n");
        sb.append("  最薄弱科目：").append(analysis.get("weakestCourse")).append("（").append(analysis.get("weakestScore")).append("分）。\n\n");
        sb.append("三、风险评估\n");
        sb.append("  综合风险分").append(analysis.get("riskScore")).append("/100，等级：").append(analysis.get("level")).append("。\n");
        double risk = (double) analysis.get("riskScore");
        if (risk >= 70) {
            sb.append("  建议立即开展一对一学业辅导，重点关注基础学科。\n");
        } else if (risk >= 40) {
            sb.append("  建议加强日常学习监督，预防挂科风险扩大。\n");
        } else {
            sb.append("  学业状况基本正常，保持良好学习习惯。\n");
        }
        return sb.toString();
    }

    private double round(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
