package com.scms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scms.entity.Selection;
import com.scms.vo.SelectionVO;
import com.scms.vo.ScoreStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 选课成绩 Mapper（核心多表关联查询）
 *
 * @author SCMS
 */
@Mapper
public interface SelectionMapper extends BaseMapper<Selection> {

    /**
     * 查询某学生的选课列表（含课程信息）
     */
    @Select("SELECT se.*, co.course_no AS courseNo, co.course_name AS courseName, " +
            "co.credit, co.course_time AS courseTime, co.location, co.difficulty, " +
            "t.name AS teacherName " +
            "FROM selection se " +
            "LEFT JOIN course co ON se.course_id = co.course_id " +
            "LEFT JOIN teacher t ON co.teacher_id = t.teacher_id " +
            "WHERE se.student_id = #{studentId} AND se.deleted = 0 " +
            "ORDER BY se.select_time DESC")
    List<SelectionVO> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询某课程的选课名单（含学生信息与成绩）
     */
    @Select("SELECT se.*, s.student_no AS studentNo, s.name AS studentName, s.gender, " +
            "c.class_name AS className " +
            "FROM selection se " +
            "LEFT JOIN student s ON se.student_id = s.student_id " +
            "LEFT JOIN class_info c ON s.class_id = c.class_id " +
            "WHERE se.course_id = #{courseId} AND se.deleted = 0 " +
            "ORDER BY s.student_no")
    List<SelectionVO> selectByCourseId(@Param("courseId") Long courseId);

    /**
     * 分页查询选课记录
     */
    @Select("<script>" +
            "SELECT se.*, s.student_no AS studentNo, s.name AS studentName, " +
            "co.course_no AS courseNo, co.course_name AS courseName, co.credit, " +
            "t.name AS teacherName " +
            "FROM selection se " +
            "LEFT JOIN student s ON se.student_id = s.student_id " +
            "LEFT JOIN course co ON se.course_id = co.course_id " +
            "LEFT JOIN teacher t ON co.teacher_id = t.teacher_id " +
            "WHERE se.deleted = 0 " +
            "<if test='studentId != null'> AND se.student_id = #{studentId} </if>" +
            "<if test='courseId != null'> AND se.course_id = #{courseId} </if>" +
            "<if test='status != null and status != \"\"'> AND se.status = #{status} </if>" +
            "<if test='semester != null and semester != \"\"'> AND se.semester = #{semester} </if>" +
            "ORDER BY se.select_time DESC" +
            "</script>")
    IPage<SelectionVO> selectSelectionPage(IPage<SelectionVO> page,
                                           @Param("studentId") Long studentId,
                                           @Param("courseId") Long courseId,
                                           @Param("status") String status,
                                           @Param("semester") String semester);

    /**
     * 统计某课程成绩分布（用于AI学情分析）
     */
    @Select("SELECT " +
            "COUNT(*) AS total, " +
            "COUNT(CASE WHEN score >= 90 THEN 1 END) AS excellent, " +
            "COUNT(CASE WHEN score >= 80 AND score < 90 THEN 1 END) AS good, " +
            "COUNT(CASE WHEN score >= 70 AND score < 80 THEN 1 END) AS medium, " +
            "COUNT(CASE WHEN score >= 60 AND score < 70 THEN 1 END) AS pass, " +
            "COUNT(CASE WHEN score < 60 THEN 1 END) AS fail, " +
            "COALESCE(AVG(score),0) AS avgScore, " +
            "COALESCE(MAX(score),0) AS maxScore, " +
            "COALESCE(MIN(score),0) AS minScore " +
            "FROM selection " +
            "WHERE course_id = #{courseId} AND score IS NOT NULL AND status = 'FINISHED' AND deleted = 0")
    ScoreStatVO statCourseScore(@Param("courseId") Long courseId);

    /**
     * 查询某学生所有已结课成绩（用于AI薄弱点分析）
     */
    @Select("SELECT se.score, co.course_name AS courseName, co.credit, co.difficulty, se.semester " +
            "FROM selection se " +
            "LEFT JOIN course co ON se.course_id = co.course_id " +
            "WHERE se.student_id = #{studentId} AND se.score IS NOT NULL " +
            "AND se.status = 'FINISHED' AND se.deleted = 0 " +
            "ORDER BY se.semester")
    List<Map<String, Object>> selectStudentScores(@Param("studentId") Long studentId);

    /**
     * 统计全校各课程选课人数
     */
    @Select("SELECT co.course_name AS courseName, co.capacity, co.selected_count AS selectedCount, " +
            "co.credit, co.difficulty, t.name AS teacherName " +
            "FROM course co LEFT JOIN teacher t ON co.teacher_id = t.teacher_id " +
            "WHERE co.deleted = 0 ORDER BY co.selected_count DESC")
    List<Map<String, Object>> statCourseSelection();

    /**
     * 查询是否存在重复选课
     */
    @Select("SELECT COUNT(*) FROM selection " +
            "WHERE student_id = #{studentId} AND course_id = #{courseId} " +
            "AND status IN ('SELECTED','FINISHED') AND deleted = 0")
    int countDuplicate(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
}
