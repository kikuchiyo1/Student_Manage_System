package com.scms.ai;

import com.scms.entity.Course;
import com.scms.service.CourseService;
import com.scms.service.SelectionService;
import com.scms.vo.ScoreStatVO;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * AI 班级学情统计服务（教师端）
 * <p>
 * 针对教师授课课程，智能分析班级整体成绩分布（优秀率、及格率、低分率），
 * 自动生成可视化学情报表与教学建议。
 *
 * @author SCMS
 */
@Service
public class ClassAnalysisService {

    @Autowired
    private CourseService courseService;
    @Autowired
    private SelectionService selectionService;

    /**
     * 班级学情分析
     */
    public Map<String, Object> analyze(Long courseId) {
        ScoreStatVO stat = selectionService.statCourseScore(courseId);
        List<SelectionVO> roster = selectionService.selectByCourseId(courseId);

        long total = stat.getTotal() == null ? 0 : stat.getTotal();
        long excellent = stat.getExcellent() == null ? 0 : stat.getExcellent();
        long good = stat.getGood() == null ? 0 : stat.getGood();
        long medium = stat.getMedium() == null ? 0 : stat.getMedium();
        long pass = stat.getPass() == null ? 0 : stat.getPass();
        long fail = stat.getFail() == null ? 0 : stat.getFail();
        double avg = stat.getAvgScore() == null ? 0 : stat.getAvgScore().doubleValue();

        // 计算标准差（衡量成绩离散程度）
        double stdDev = 0;
        List<Double> scores = new ArrayList<>();
        for (SelectionVO s : roster) {
            if (s.getScore() != null) {
                scores.add(s.getScore().doubleValue());
            }
        }
        if (!scores.isEmpty()) {
            double mean = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double variance = scores.stream().mapToDouble(d -> Math.pow(d - mean, 2)).average().orElse(0);
            stdDev = Math.sqrt(variance);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("courseId", courseId);
        Course course = courseService.getById(courseId);
        result.put("courseName", course == null ? "" : course.getCourseName());

        // 成绩分布
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("优秀(90-100)", excellent);
        distribution.put("良好(80-89)", good);
        distribution.put("中等(70-79)", medium);
        distribution.put("及格(60-69)", pass);
        distribution.put("不及格(<60)", fail);
        result.put("distribution", distribution);

        // 关键指标
        result.put("totalStudents", total);
        result.put("avgScore", round(avg));
        result.put("maxScore", stat.getMaxScore());
        result.put("minScore", stat.getMinScore());
        result.put("stdDev", round(stdDev));
        result.put("excellentRate", round(stat.getExcellentRate()));
        result.put("passRate", round(stat.getPassRate()));
        result.put("failRate", round(stat.getFailRate()));

        // 分数段人数（用于前端柱状图）
        Map<String, Long> segments = new LinkedHashMap<>();
        segments.put("0-59", fail);
        segments.put("60-69", pass);
        segments.put("70-79", medium);
        segments.put("80-89", good);
        segments.put("90-100", excellent);
        result.put("segments", segments);

        // AI 教学建议
        result.put("suggestion", buildSuggestion(total, avg, stat.getExcellentRate(), stat.getPassRate(), stat.getFailRate(), stdDev));
        return result;
    }

    private String buildSuggestion(long total, double avg, double excellentRate, double passRate, double failRate, double stdDev) {
        if (total == 0) {
            return "【AI学情建议】当前课程暂无已结课成绩数据，建议录入成绩后再次分析。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("【AI学情分析报告】\n");
        sb.append("本课程共").append(total).append("人结课，平均分").append(round(avg)).append("，");
        sb.append("优秀率").append(round(excellentRate)).append("%，及格率").append(round(passRate)).append("%，");
        sb.append("挂科率").append(round(failRate)).append("%，成绩标准差").append(round(stdDev)).append("。\n\n");
        sb.append("教学建议：\n");
        if (failRate > 30) {
            sb.append("1. 挂科率偏高（").append(round(failRate)).append("%），建议加强基础知识点讲解与课后辅导。\n");
        } else if (failRate < 5 && excellentRate > 30) {
            sb.append("1. 整体成绩优秀，可适当提升课程挑战度，增加拓展内容。\n");
        } else {
            sb.append("1. 成绩分布较为合理，继续保持当前教学节奏。\n");
        }
        if (stdDev > 15) {
            sb.append("2. 成绩两极分化明显（标准差").append(round(stdDev)).append("），建议分层教学，关注后进学生。\n");
        } else if (stdDev < 8) {
            sb.append("2. 成绩集中度高，学生水平较为均衡。\n");
        } else {
            sb.append("2. 成绩离散度适中，符合正常教学规律。\n");
        }
        if (excellentRate < 15) {
            sb.append("3. 优秀率偏低，可增设拔高训练激发学生潜力。\n");
        }
        return sb.toString();
    }

    private double round(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
