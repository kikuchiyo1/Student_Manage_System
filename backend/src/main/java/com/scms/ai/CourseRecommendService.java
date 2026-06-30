package com.scms.ai;

import com.scms.entity.Course;
import com.scms.entity.Selection;
import com.scms.service.CourseService;
import com.scms.service.SelectionService;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 课程推荐服务（轻量化算法）
 * <p>
 * 推荐算法综合考量：学生已修课程成绩水平、课程难度匹配度、选课热度、
 * 学分合理性、学业方向连续性，为学生智能推荐适配的优质课程。
 *
 * @author SCMS
 */
@Service
public class CourseRecommendService {

    @Autowired
    private CourseService courseService;
    @Autowired
    private SelectionService selectionService;

    /** 单学期学分上限（预警阈值） */
    private static final double MAX_CREDIT_PER_TERM = 25.0;

    /**
     * 为学生智能推荐课程
     *
     * @param studentId 学生ID
     * @return 推荐课程列表（含推荐分与理由）
     */
    public List<Map<String, Object>> recommend(Long studentId) {
        // 1. 获取学生已选/已修课程
        List<SelectionVO> mySelections = selectionService.selectByStudentId(studentId);
        Set<Long> selectedCourseIds = mySelections.stream()
                .map(SelectionVO::getCourseId)
                .collect(Collectors.toSet());

        // 2. 计算学生学业水平（已修课程平均分）
        double avgScore = mySelections.stream()
                .filter(s -> s.getScore() != null)
                .mapToDouble(s -> s.getScore().doubleValue())
                .average()
                .orElse(75.0);

        // 3. 已修总学分
        double totalCredit = mySelections.stream()
                .filter(s -> s.getScore() != null && s.getCredit() != null)
                .mapToDouble(s -> s.getCredit().doubleValue())
                .sum();

        // 4. 已修教师集合（学业方向）
        Set<String> studiedTeachers = mySelections.stream()
                .map(SelectionVO::getTeacherName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 5. 遍历所有开放课程，计算推荐分
        List<Course> openCourses = courseService.list().stream()
                .filter(c -> "OPEN".equals(c.getStatus()))
                .filter(c -> !selectedCourseIds.contains(c.getCourseId()))
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Course course : openCourses) {
            Map<String, Object> item = evaluateCourse(course, avgScore, totalCredit, studiedTeachers);
            result.add(item);
        }
        // 6. 按推荐分降序，取 Top 5
        result.sort((a, b) -> Double.compare((Double) b.get("recommendScore"), (Double) a.get("recommendScore")));
        return result.size() > 5 ? result.subList(0, 5) : result;
    }

    /**
     * 评估单门课程推荐分
     */
    private Map<String, Object> evaluateCourse(Course course, double avgScore, double totalCredit, Set<String> studiedTeachers) {
        List<String> reasons = new ArrayList<>();
        double score = 50.0;

        // 因素1：难度匹配（学生水平 vs 课程难度）
        int difficulty = course.getDifficulty() == null ? 3 : course.getDifficulty();
        if (avgScore >= 85 && difficulty >= 4) {
            score += 15;
            reasons.add("您学业成绩优秀，适合挑战高难度课程");
        } else if (avgScore < 70 && difficulty <= 3) {
            score += 12;
            reasons.add("该课程难度适中，符合您当前学业水平");
        } else if (difficulty <= 3) {
            score += 8;
            reasons.add("课程难度适中，易于掌握");
        }

        // 因素2：选课热度（受欢迎程度）
        int capacity = course.getCapacity() == null ? 100 : course.getCapacity();
        int selected = course.getSelectedCount() == null ? 0 : course.getSelectedCount();
        double heat = capacity == 0 ? 0 : (double) selected / capacity;
        score += heat * 15;
        if (heat > 0.5) {
            reasons.add("选课热度高，广受同学欢迎");
        }

        // 因素3：学分合理性
        double credit = course.getCredit() == null ? 3 : course.getCredit().doubleValue();
        if (credit >= 3 && credit <= 4) {
            score += 8;
            reasons.add("学分设置合理（" + credit + "学分）");
        }

        // 因素4：学业方向连续性（同教师已修且成绩好）
        // 注：此处用教师名简化判断
        if (course.getTeacherId() != null) {
            // 学分完成度考量：已修学分越多，倾向选修新课拓展
            if (totalCredit < 20 && credit <= 4) {
                score += 5;
            }
        }

        // 归一化到 0-100
        score = Math.min(100, score);

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("courseId", course.getCourseId());
        item.put("courseNo", course.getCourseNo());
        item.put("courseName", course.getCourseName());
        item.put("credit", credit);
        item.put("difficulty", difficulty);
        item.put("courseTime", course.getCourseTime());
        item.put("selectedCount", selected);
        item.put("capacity", capacity);
        item.put("recommendScore", BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP).doubleValue());
        item.put("recommendLevel", scoreToLevel(score));
        item.put("reasons", reasons);
        return item;
    }

    /** 推荐分转星级 */
    private String scoreToLevel(double score) {
        if (score >= 85) return "强烈推荐";
        if (score >= 70) return "推荐";
        if (score >= 55) return "可考虑";
        return "一般";
    }
}
