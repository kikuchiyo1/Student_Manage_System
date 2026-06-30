package com.scms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.common.Constants;
import com.scms.entity.Course;
import com.scms.entity.Selection;
import com.scms.mapper.SelectionMapper;
import com.scms.service.CourseService;
import com.scms.service.OperationLogService;
import com.scms.service.SelectionService;
import com.scms.vo.ScoreStatVO;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 选课成绩 Service 实现：选课、退选、成绩录入核心业务
 *
 * @author SCMS
 */
@Service
public class SelectionServiceImpl extends ServiceImpl<SelectionMapper, Selection> implements SelectionService {

    @Autowired
    private CourseService courseService;
    @Autowired
    private OperationLogService operationLogService;

    private static final Pattern TIME_PATTERN = Pattern.compile("周([一二三四五六日])(\\d+)-(\\d+)节");

    /**
     * 学生选课：重复校验 + 容量校验 + 时间冲突校验
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Selection selectCourse(Long studentId, Long courseId) {
        // 1. 查询课程
        Course course = courseService.getById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if (!Constants.COURSE_STATUS_OPEN.equals(course.getStatus())) {
            throw new RuntimeException("该课程当前未开放选课");
        }
        // 2. 容量校验
        if (course.getSelectedCount() >= course.getCapacity()) {
            throw new RuntimeException("该课程选课人数已满（容量" + course.getCapacity() + "）");
        }
        // 3. 重复选课校验
        if (baseMapper.countDuplicate(studentId, courseId) > 0) {
            throw new RuntimeException("您已选过该课程，请勿重复选课");
        }
        // 4. 时间冲突校验（与已选课程比对）
        List<SelectionVO> selected = selectByStudentId(studentId);
        for (SelectionVO sv : selected) {
            if (Constants.SELECT_STATUS_SELECTED.equals(sv.getStatus()) && timeConflict(course.getCourseTime(), sv.getCourseTime())) {
                throw new RuntimeException("时间冲突：与已选课程【" + sv.getCourseName() + "】（" + sv.getCourseTime() + "）上课时间重叠");
            }
        }
        // 5. 创建选课记录
        Selection selection = new Selection();
        selection.setStudentId(studentId);
        selection.setCourseId(courseId);
        selection.setSelectTime(LocalDateTime.now());
        selection.setStatus(Constants.SELECT_STATUS_SELECTED);
        selection.setSemester(course.getSemester());
        this.save(selection);
        // 6. 更新课程已选人数 +1
        course.setSelectedCount(course.getSelectedCount() + 1);
        courseService.updateById(course);
        // 7. 记录日志
        operationLogService.log(studentId, null, Constants.ROLE_STUDENT,
                "选课：" + course.getCourseName(), null, "NORMAL");
        return selection;
    }

    /**
     * 退选：仅未结课课程可退
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean dropCourse(Long selectionId) {
        Selection selection = this.getById(selectionId);
        if (selection == null) {
            throw new RuntimeException("选课记录不存在");
        }
        if (!Constants.SELECT_STATUS_SELECTED.equals(selection.getStatus())) {
            throw new RuntimeException("已结课或已退选的课程不可退选");
        }
        selection.setStatus(Constants.SELECT_STATUS_DROPPED);
        this.updateById(selection);
        // 课程已选人数 -1
        Course course = courseService.getById(selection.getCourseId());
        if (course != null && course.getSelectedCount() > 0) {
            course.setSelectedCount(course.getSelectedCount() - 1);
            courseService.updateById(course);
        }
        operationLogService.log(selection.getStudentId(), null, Constants.ROLE_STUDENT,
                "退选课程", null, "LOW");
        return true;
    }

    /**
     * 录入单个成绩
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean inputScore(Long selectionId, BigDecimal score) {
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("成绩必须在 0-100 之间");
        }
        Selection selection = this.getById(selectionId);
        if (selection == null) {
            throw new RuntimeException("选课记录不存在");
        }
        selection.setScore(score);
        selection.setScoreTime(LocalDateTime.now());
        selection.setStatus(Constants.SELECT_STATUS_FINISHED);
        this.updateById(selection);
        return true;
    }

    /**
     * 批量录入成绩
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchInputScore(List<Long> selectionIds, List<BigDecimal> scores) {
        if (selectionIds == null || scores == null || selectionIds.size() != scores.size()) {
            throw new RuntimeException("参数不匹配");
        }
        for (int i = 0; i < selectionIds.size(); i++) {
            inputScore(selectionIds.get(i), scores.get(i));
        }
        return true;
    }

    @Override
    public List<SelectionVO> selectByStudentId(Long studentId) {
        return baseMapper.selectByStudentId(studentId);
    }

    @Override
    public List<SelectionVO> selectByCourseId(Long courseId) {
        return baseMapper.selectByCourseId(courseId);
    }

    @Override
    public IPage<SelectionVO> selectSelectionPage(Integer current, Integer size, Long studentId, Long courseId, String status, String semester) {
        Page<SelectionVO> page = new Page<>(current == null ? 1 : current, size == null ? 10 : size);
        return baseMapper.selectSelectionPage(page, studentId, courseId, status, semester);
    }

    @Override
    public ScoreStatVO statCourseScore(Long courseId) {
        return baseMapper.statCourseScore(courseId);
    }

    @Override
    public List<Map<String, Object>> selectStudentScores(Long studentId) {
        return baseMapper.selectStudentScores(studentId);
    }

    // ==================== 时间冲突检测工具方法 ====================

    /**
     * 解析上课时间字符串，返回 [星期几(1-7), 起始节次, 结束节次]
     * 示例："周一3-4节" -> [1, 3, 4]
     */
    private int[] parseCourseTime(String courseTime) {
        if (courseTime == null || courseTime.isEmpty()) {
            return null;
        }
        Matcher m = TIME_PATTERN.matcher(courseTime);
        if (!m.find()) {
            return null;
        }
        int weekday = "一二三四五六日".indexOf(m.group(1)) + 1;
        int start = Integer.parseInt(m.group(2));
        int end = Integer.parseInt(m.group(3));
        return new int[]{weekday, start, end};
    }

    /**
     * 判断两个上课时间是否冲突（同一天且节次区间相交）
     */
    private boolean timeConflict(String t1, String t2) {
        int[] a = parseCourseTime(t1);
        int[] b = parseCourseTime(t2);
        if (a == null || b == null) {
            return false;
        }
        if (a[0] != b[0]) {
            return false;
        }
        // 区间相交判断
        return a[1] <= b[2] && b[1] <= a[2];
    }
}
