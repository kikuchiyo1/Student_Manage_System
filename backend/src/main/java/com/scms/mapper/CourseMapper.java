package com.scms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scms.entity.Course;
import com.scms.vo.CourseVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 课程 Mapper
 *
 * @author SCMS
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 分页查询课程（关联教师名）
     */
    @Select("<script>" +
            "SELECT co.*, t.name AS teacherName " +
            "FROM course co LEFT JOIN teacher t ON co.teacher_id = t.teacher_id " +
            "WHERE co.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "  AND (co.course_no LIKE CONCAT('%',#{keyword},'%') OR co.course_name LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "<if test='teacherId != null'>" +
            "  AND co.teacher_id = #{teacherId} " +
            "</if>" +
            "<if test='status != null and status != \"\"'>" +
            "  AND co.status = #{status} " +
            "</if>" +
            "ORDER BY co.course_id" +
            "</script>")
    IPage<CourseVO> selectCoursePage(IPage<CourseVO> page,
                                     @Param("keyword") String keyword,
                                     @Param("teacherId") Long teacherId,
                                     @Param("status") String status);

    /**
     * 查询课程详情（带教师名）
     */
    @Select("SELECT co.*, t.name AS teacherName " +
            "FROM course co LEFT JOIN teacher t ON co.teacher_id = t.teacher_id " +
            "WHERE co.course_id = #{courseId} AND co.deleted = 0")
    CourseVO selectCourseDetail(@Param("courseId") Long courseId);

    /**
     * 查询某教师的所有课程
     */
    @Select("SELECT * FROM course WHERE teacher_id = #{teacherId} AND deleted = 0 ORDER BY course_id")
    List<Course> selectByTeacherId(@Param("teacherId") Long teacherId);
}
