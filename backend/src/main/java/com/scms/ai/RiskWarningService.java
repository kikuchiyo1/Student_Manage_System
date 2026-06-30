package com.scms.ai;

import com.scms.entity.Course;
import com.scms.service.CourseService;
import com.scms.service.SelectionService;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI 选课风险预警服务（轻量化算法）
 * <p>
 * 智能检测：时间冲突、学分超标、挂科重修限制、冷门课程不足、热门课程爆满，
 * 实时预警并阻止违规选课操作。
 *
 * @author SCMS
 */
@Service
public class RiskWarningService {

    @Autowired
    private CourseService courseService;
    @Autowired
    private SelectionService selectionService;

    private static final double MAX_CREDIT_PER_TERM = 25.0;
    private static final Pattern TIME_PATTERN = Pattern.compile("周([一二三四五六日])(\\d+)-(\\d+)节");

    /**
     * 选课风险检测（学生选某门前预检）
     *
     * @param studentId 学生ID
     * @param courseId  待选课程ID
     * @return 预警结果 {hasRisk, riskLevel, warnings:[]}
     */
    public Map<String, Object> check(Long studentId, Long courseId) {
        List<String> warnings = new ArrayList<>();
        String maxLevel = "NONE";

        Course target = courseService.getById(courseId);
        if (target == null) {
            warnings.add("课程不存在");
            return buildResult(true, "HIGH", warnings);
        }

        List<SelectionVO> mySelections = selectionService.selectByStudentId(studentId);

        // 1. 时间冲突检测
        for (SelectionVO sv : mySelections) {
            if ("SELECTED".equals(sv.getStatus()) && timeConflict(target.getCourseTime(), sv.getCourseTime())) {
                warnings.add("时间冲突：与已选课程【" + sv.getCourseName() + "】（" + sv.getCourseTime() + "）上课时间重叠");
                maxLevel = higher(maxLevel, "HIGH");
            }
        }

        // 2. 学分超标检测（本学期已选学分 + 新课学分）
        double currentCredit = mySelections.stream()
                .filter(s -> "SELECTED".equals(s.getStatus()) && s.getCredit() != null)
                .mapToDouble(s -> s.getCredit().doubleValue())
                .sum();
        double newCredit = target.getCredit() == null ? 0 : target.getCredit().doubleValue();
        if (currentCredit + newCredit > MAX_CREDIT_PER_TERM) {
            warnings.add("学分超标：本学期已选" + currentCredit + "学分，加选后将达" + (currentCredit + newCredit)
                    + "学分，超过上限" + MAX_CREDIT_PER_TERM + "学分");
            maxLevel = higher(maxLevel, "MEDIUM");
        }

        // 3. 挂科重修检测（曾选该课且挂科）
        for (SelectionVO sv : mySelections) {
            if (sv.getCourseId() != null && sv.getCourseId().equals(courseId)
                    && sv.getScore() != null && sv.getScore().doubleValue() < 60) {
                warnings.add("重修提醒：您曾选修该课程成绩为" + sv.getScore() + "分（挂科），本次为重修选课");
                maxLevel = higher(maxLevel, "LOW");
            }
        }

        // 4. 冷门课程预警（选课人数不足容量20%）
        int capacity = target.getCapacity() == null ? 100 : target.getCapacity();
        int selected = target.getSelectedCount() == null ? 0 : target.getSelectedCount();
        if (capacity > 0 && (double) selected / capacity < 0.2) {
            warnings.add("冷门预警：该课程当前仅" + selected + "人选课，可能因人数不足停开");
            maxLevel = higher(maxLevel, "LOW");
        }

        // 5. 热门爆满预警（选课人数达容量90%）
        if (capacity > 0 && (double) selected / capacity >= 0.9) {
            warnings.add("爆满预警：该课程选课人数已达容量" + Math.round((double) selected / capacity * 100) + "%，选课成功率低");
            maxLevel = higher(maxLevel, "MEDIUM");
        }

        return buildResult(!warnings.isEmpty(), maxLevel, warnings);
    }

    private Map<String, Object> buildResult(boolean hasRisk, String level, List<String> warnings) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("hasRisk", hasRisk);
        r.put("riskLevel", level);
        r.put("warnings", warnings);
        return r;
    }

    private String higher(String a, String b) {
        int ra = rank(a), rb = rank(b);
        return ra >= rb ? a : b;
    }

    private int rank(String level) {
        switch (level) {
            case "HIGH": return 4;
            case "MEDIUM": return 3;
            case "LOW": return 2;
            case "NONE": return 1;
            default: return 0;
        }
    }

    private int[] parseTime(String t) {
        if (t == null || t.isEmpty()) return null;
        Matcher m = TIME_PATTERN.matcher(t);
        if (!m.find()) return null;
        int weekday = "一二三四五六日".indexOf(m.group(1)) + 1;
        return new int[]{weekday, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
    }

    private boolean timeConflict(String t1, String t2) {
        int[] a = parseTime(t1), b = parseTime(t2);
        if (a == null || b == null || a[0] != b[0]) return false;
        return a[1] <= b[2] && b[1] <= a[2];
    }
}
