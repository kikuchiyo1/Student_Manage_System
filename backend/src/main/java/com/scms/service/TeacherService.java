package com.scms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.Teacher;

/**
 * 教师 Service
 *
 * @author SCMS
 */
public interface TeacherService extends IService<Teacher> {

    /** 根据用户ID查询教师 */
    Teacher selectByUserId(Long userId);
}
