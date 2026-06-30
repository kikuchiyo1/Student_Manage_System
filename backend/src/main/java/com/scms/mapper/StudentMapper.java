package com.scms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scms.entity.Student;
import com.scms.vo.StudentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 学生 Mapper
 *
 * @author SCMS
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {

    /**
     * 分页查询学生（关联班级名）
     */
    @Select("<script>" +
            "SELECT s.*, c.class_name AS className " +
            "FROM student s LEFT JOIN class_info c ON s.class_id = c.class_id " +
            "WHERE s.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "  AND (s.student_no LIKE CONCAT('%',#{keyword},'%') OR s.name LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "<if test='classId != null'>" +
            "  AND s.class_id = #{classId} " +
            "</if>" +
            "ORDER BY s.student_id" +
            "</script>")
    IPage<StudentVO> selectStudentPage(IPage<StudentVO> page,
                                       @Param("keyword") String keyword,
                                       @Param("classId") Long classId);

    /**
     * 根据用户ID查询学生
     */
    @Select("SELECT * FROM student WHERE user_id = #{userId} AND deleted = 0")
    Student selectByUserId(@Param("userId") Long userId);
}
