package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // 员工端登录业务
    public String login(String username, String password) {
        Employee employee = employeeMapper.getByUsername(username);
        if (employee == null) {
            throw new BusinessException("账号或密码错误");
        }
        if (!passwordEncoder.matches(password, employee.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        // 签发 Token 给员工
        return jwtUtil.createToken(employee.getId(), employee.getUsername());
    }

    // 根据 ID 查员工信息
    public Employee getById(Long id) {
        return employeeMapper.getById(id);
    }
}