package com.scms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.entity.Teacher;
import com.scms.mapper.TeacherMapper;
import com.scms.service.TeacherService;
import org.springframework.stereotype.Service;

/**
 * 教师 Service 实现
 *
 * @author SCMS
 */
@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    @Override
    public Teacher selectByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }
}
