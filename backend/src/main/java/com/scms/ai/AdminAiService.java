package com.scms.ai;

import com.scms.entity.Course;
import com.scms.entity.Student;
import com.scms.mapper.SelectionMapper;
import com.scms.service.CourseService;
import com.scms.service.SelectionService;
import com.scms.service.StudentService;
import com.scms.vo.ScoreStatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * AI 选课数据智能统计服务（管理员端）
 * <p>
 * 自动统计全校选课热度、课程开设满意度、学分完成情况，
 * 生成选课数据分析报告，辅助学校课程调整。
 *
 * @author SCMS
 */
@Service
public class AdminAiService {

    @Autowired
    private CourseService courseService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private SelectionService selectionService;

    /**
     * 生成全校选课数据分析报告
     */
    public Map<String, Object> generateReport() {
        List<Course> courses = courseService.list();
        List<Student> students = studentService.list();

        // 1. 选课热度排行
        SelectionMapper mapper = (SelectionMapper) selectionService.getBaseMapper();
        List<Map<String, Object>> heatList = mapper.statCourseSelection();

        // 2. 课程满意度（基于历史平均分）
        List<Map<String, Object>> satisfactionList = new ArrayList<>();
        double totalAvg = 0;
        int scoredCourseCount = 0;
        for (Course course : courses) {
            ScoreStatVO stat = selectionService.statCourseScore(course.getCourseId());
            long total = stat.getTotal() == null ? 0 : stat.getTotal();
            if (total > 0) {
                double avg = stat.getAvgScore().doubleValue();
                totalAvg += avg;
                scoredCourseCount++;
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("courseName", course.getCourseName());
                item.put("avgScore", round(avg));
                item.put("passRate", round(stat.getPassRate()));
                item.put("satisfaction", round(avg / 100 * 5));
                satisfactionList.add(item);
            }
        }
        satisfactionList.sort((a, b) -> Double.compare((Double) b.get("avgScore"), (Double) a.get("avgScore")));

        // 3. 学分完成情况统计
        int completedStudents = 0;
        double totalCredits = 0;
        int statCount = 0;
        for (Student student : students) {
            List<Map<String, Object>> scores = selectionService.selectStudentScores(student.getStudentId());
            if (scores != null && !scores.isEmpty()) {
                statCount++;
                double credits = scores.stream()
                        .filter(s -> ((Number) s.get("score")).doubleValue() >= 60 && s.get("credit") != null)
                        .mapToDouble(s -> ((Number) s.get("credit")).doubleValue())
                        .sum();
                totalCredits += credits;
                if (credits >= 12) {
                    completedStudents++;
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCourses", courses.size());
        result.put("totalStudents", students.size());
        result.put("heatRanking", heatList);
        result.put("satisfactionRanking", satisfactionList);
        result.put("overallAvgScore", scoredCourseCount == 0 ? 0 : round(totalAvg / scoredCourseCount));
        result.put("avgCredits", statCount == 0 ? 0 : round(totalCredits / statCount));
        result.put("completedStudents", completedStudents);
        result.put("report", buildReport(courses.size(), students.size(), heatList, satisfactionList,
                scoredCourseCount == 0 ? 0 : totalAvg / scoredCourseCount,
                statCount == 0 ? 0 : totalCredits / statCount, completedStudents));
        return result;
    }

    private String buildReport(int courseCount, int studentCount, List<Map<String, Object>> heat,
                               List<Map<String, Object>> sat, double overallAvg, double avgCredits, int completed) {
        StringBuilder sb = new StringBuilder();
        sb.append("【AI选课数据分析报告】\n\n");
        sb.append("一、总体概况\n");
        sb.append("  全校共开设课程").append(courseCount).append("门，在校学生").append(studentCount).append("人。\n");
        sb.append("  已结课课程平均分").append(round(overallAvg)).append("，学生人均已修学分").append(round(avgCredits)).append("。\n\n");
        sb.append("二、选课热度分析\n");
        if (!heat.isEmpty()) {
            Map<String, Object> top = heat.get(0);
            sb.append("  最热门课程：").append(top.get("courseName")).append("（已选").append(top.get("selectedcount")).append("人）。\n");
            Map<String, Object> bottom = heat.get(heat.size() - 1);
            sb.append("  最冷门课程：").append(bottom.get("courseName")).append("（仅选").append(bottom.get("selectedcount")).append("人）。\n");
        }
        sb.append("\n三、课程满意度\n");
        if (!sat.isEmpty()) {
            sb.append("  满意度最高：").append(sat.get(0).get("courseName")).append("（平均分").append(sat.get(0).get("avgScore")).append("）。\n");
        }
        sb.append("\n四、学分完成情况\n");
        sb.append("  达到12学分以上的学生").append(completed).append("人，占比").append(
                studentCount == 0 ? 0 : round(completed * 100.0 / studentCount)).append("%。\n\n");
        sb.append("五、管理建议\n");
        if (!heat.isEmpty()) {
            Map<String, Object> bottom = heat.get(heat.size() - 1);
            int sel = bottom.get("selectedcount") == null ? 0 : ((Number) bottom.get("selectedcount")).intValue();
            if (sel < 10) {
                sb.append("  建议评估冷门课程【").append(bottom.get("courseName")).append("】是否继续开设。\n");
            }
        }
        sb.append("  建议持续跟踪选课热度与满意度，优化课程资源配置。\n");
        return sb.toString();
    }

    private double round(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
