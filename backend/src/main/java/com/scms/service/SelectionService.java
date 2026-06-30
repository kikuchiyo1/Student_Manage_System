package com.scms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.Selection;
import com.scms.vo.ScoreStatVO;
import com.scms.vo.SelectionVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 选课成绩 Service（核心业务）
 *
 * @author SCMS
 */
public interface SelectionService extends IService<Selection> {

    /** 学生选课（含重复/容量/时间冲突校验） */
    Selection selectCourse(Long studentId, Long courseId);

    /** 退选 */
    boolean dropCourse(Long selectionId);

    /** 录入单个成绩 */
    boolean inputScore(Long selectionId, BigDecimal score);

    /** 批量录入成绩 */
    boolean batchInputScore(List<Long> selectionIds, List<BigDecimal> scores);

    /** 学生选课列表（含课程信息） */
    List<SelectionVO> selectByStudentId(Long studentId);

    /** 课程选课名单（含学生信息与成绩） */
    List<SelectionVO> selectByCourseId(Long courseId);

    /** 分页查询选课记录 */
    IPage<SelectionVO> selectSelectionPage(Integer current, Integer size, Long studentId, Long courseId, String status, String semester);

    /** 课程成绩统计（AI学情分析） */
    ScoreStatVO statCourseScore(Long courseId);

    /** 学生历史成绩（AI薄弱点分析） */
    List<Map<String, Object>> selectStudentScores(Long studentId);
}
