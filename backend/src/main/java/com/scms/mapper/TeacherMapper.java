package com.scms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scms.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 教师 Mapper
 *
 * @author SCMS
 */
@Mapper
public interface TeacherMapper extends BaseMapper<Teacher> {

    /**
     * 根据用户ID查询教师
     */
    @Select("SELECT * FROM teacher WHERE user_id = #{userId} AND deleted = 0")
    Teacher selectByUserId(@Param("userId") Long userId);
}
