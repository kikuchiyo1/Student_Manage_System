package com.scms.ai;

import com.scms.entity.Course;
import com.scms.service.CourseService;
import com.scms.service.SelectionService;
import com.scms.vo.CourseVO;
import com.scms.vo.ScoreStatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AI 课程测评分析服务（轻量化算法）
 * <p>
 * 整合课程历年评分、挂科率、选课热度、难度系数，生成难度指数、性价比、
 * 推荐指数 AI 测评报告，供学生选课参考。
 *
 * @author SCMS
 */
@Service
public class CourseEvaluationService {

    @Autowired
    private CourseService courseService;
    @Autowired
    private SelectionService selectionService;

    /**
     * 生成课程 AI 测评报告
     */
    public Map<String, Object> evaluate(Long courseId) {
        CourseVO course = courseService.selectCourseDetail(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        ScoreStatVO stat = selectionService.statCourseScore(courseId);

        // 历史成绩数据
        long total = stat.getTotal() == null ? 0 : stat.getTotal();
        long fail = stat.getFail() == null ? 0 : stat.getFail();
        double failRate = total == 0 ? 0 : fail * 100.0 / total;
        double avgScore = stat.getAvgScore() == null ? 0 : stat.getAvgScore().doubleValue();

        // 课程基本信息
        int difficulty = course.getDifficulty() == null ? 3 : course.getDifficulty();
        double credit = course.getCredit() == null ? 3 : course.getCredit().doubleValue();
        int capacity = course.getCapacity() == null ? 100 : course.getCapacity();
        int selected = course.getSelectedCount() == null ? 0 : course.getSelectedCount();
        double heat = capacity == 0 ? 0 : (double) selected / capacity;

        // ===== 测评指标计算 =====
        // 1. 难度指数（1-5）：课程设定难度 + 挂科率加权
        double difficultyIndex = difficulty * 0.6 + (failRate / 100) * 5 * 0.4;
        difficultyIndex = Math.min(5, Math.max(1, difficultyIndex));

        // 2. 性价比（1-5）：学分越高、难度越低、挂科率越低，性价比越高
        double costPerformance = (credit / 5) * 2.5 + (1 - difficultyIndex / 5) * 1.5 + (1 - failRate / 100) * 1.0;
        costPerformance = Math.min(5, Math.max(1, costPerformance));

        // 3. 推荐指数（1-5星）：平均分 + 热度 + 性价比综合
        double recommendIndex = (avgScore / 100) * 2.0 + heat * 1.0 + (costPerformance / 5) * 2.0;
        recommendIndex = Math.min(5, Math.max(1, recommendIndex));

        // 4. 及格率
        double passRate = stat.getPassRate();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("courseId", course.getCourseId());
        result.put("courseName", course.getCourseName());
        result.put("teacherName", course.getTeacherName());
        result.put("credit", credit);
        result.put("difficulty", difficulty);

        // 历史数据
        result.put("totalStudents", total);
        result.put("avgScore", round(avgScore));
        result.put("maxScore", stat.getMaxScore());
        result.put("minScore", stat.getMinScore());
        result.put("failRate", round(failRate));
        result.put("passRate", round(passRate));

        // AI 测评指标
        result.put("difficultyIndex", round(difficultyIndex));
        result.put("costPerformance", round(costPerformance));
        result.put("recommendIndex", round(recommendIndex));
        result.put("recommendStars", stars(recommendIndex));

        // AI 测评报告
        result.put("report", buildReport(course, avgScore, failRate, passRate, difficultyIndex, costPerformance, recommendIndex, heat, total));

        return result;
    }

    /** 生成星级字符串 */
    private String stars(double index) {
        int full = (int) Math.round(index);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < full ? "★" : "☆");
        }
        return sb.toString();
    }

    /** 生成测评报告文本 */
    private String buildReport(Course course, double avg, double failRate, double passRate,
                               double diffIdx, double cp, double recIdx, double heat, long total) {
        StringBuilder sb = new StringBuilder();
        sb.append("【AI课程测评报告】\n");
        sb.append("课程：").append(course.getCourseName()).append("（").append(course.getCourseName()).append("）\n\n");
        sb.append("一、历史数据\n");
        if (total == 0) {
            sb.append("  暂无历史成绩数据，测评基于课程属性推算。\n");
        } else {
            sb.append("  历史选课").append(total).append("人，平均分").append(round(avg)).append("，");
            sb.append("及格率").append(round(passRate)).append("%，挂科率").append(round(failRate)).append("%。\n");
        }
        sb.append("\n二、难度分析\n");
        sb.append("  难度指数").append(round(diffIdx)).append("/5。");
        if (diffIdx >= 4) {
            sb.append("该课程难度较高，需投入较多精力，建议基础扎实者选修。\n");
        } else if (diffIdx >= 3) {
            sb.append("课程难度中等，正常学习可顺利通过。\n");
        } else {
            sb.append("课程难度较低，适合通识拓展或学分补充。\n");
        }
        sb.append("\n三、性价比分析\n");
        sb.append("  性价比指数").append(round(cp)).append("/5。");
        if (cp >= 4) {
            sb.append("学分收益高、通过率高，是优质选修课。\n");
        } else if (cp >= 3) {
            sb.append("性价比适中，可作为备选。\n");
        } else {
            sb.append("性价比偏低，需权衡精力投入。\n");
        }
        sb.append("\n四、综合推荐\n");
        sb.append("  推荐指数").append(round(recIdx)).append("/5（").append(stars(recIdx)).append("）。");
        if (recIdx >= 4) {
            sb.append("综合推荐选修，值得优先考虑。\n");
        } else if (recIdx >= 3) {
            sb.append("可结合个人情况考虑选修。\n");
        } else {
            sb.append("建议谨慎选课或优先选择其他课程。\n");
        }
        return sb.toString();
    }

    private double round(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
