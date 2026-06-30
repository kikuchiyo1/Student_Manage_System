package com.scms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.entity.Student;
import com.scms.mapper.StudentMapper;
import com.scms.service.StudentService;
import com.scms.vo.StudentVO;
import org.springframework.stereotype.Service;

/**
 * 学生 Service 实现
 *
 * @author SCMS
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Override
    public IPage<StudentVO> selectStudentPage(Integer current, Integer size, String keyword, Long classId) {
        Page<StudentVO> page = new Page<>(current == null ? 1 : current, size == null ? 10 : size);
        return baseMapper.selectStudentPage(page, keyword, classId);
    }

    @Override
    public Student selectByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }
}
