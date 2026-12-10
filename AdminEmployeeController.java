package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.BaseContext;
import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.common.TokenParser;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminEmployeeController {

    private final EmployeeService employeeService;
    private final TokenParser tokenParser;

    // 1. 员工端登录接口
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginMap) {
        // 调用 Service 获取 Token
        String token = employeeService.login(loginMap.get("username"), loginMap.get("password"));

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        return Result.success("登录成功", data);
    }

    // 2. 核心目标：根据 ID 查询当前员工信息
    @GetMapping("/info")
    public Result<Employee> getCurrentEmployeeInfo(
            @RequestHeader(value = "Authorization", required = false) String token) {

        // 复用你已经写好的 TokenParser 解析出当前员工 ID
        tokenParser.parseAndSetContext(token);

        try {
            // 从 ThreadLocal 中拿到 ID
            Long currentId = BaseContext.getCurrentId();

            // 去数据库查
            Employee employee = employeeService.getById(currentId);

            if (employee == null) {
                return Result.error(4001, "员工不存在");
            }

            // 【非常重要】把密码置空，绝对不能返回给前端
            employee.setPassword(null);

            return Result.success(employee);

        } finally {
            // 用完必须清理，防止线程污染
            BaseContext.clear();
        }
    }
}