package com.shiguang.takeout.mapper;

import com.shiguang.takeout.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper {
    // 根据用户名查询员工（用于登录）
    Employee getByUsername(String username);

    // 根据 ID 查询员工（用于查当前信息）
    Employee getById(Long id);
}