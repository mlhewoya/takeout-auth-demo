package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.BaseContext;
import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.common.TokenParser;
import com.shiguang.takeout.dto.LoginDTO;
import com.shiguang.takeout.dto.RegisterDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.service.UserService;
import com.shiguang.takeout.service.VerificationCodeService;
import com.shiguang.takeout.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserService userService;
    private final TokenParser tokenParser;
    private final VerificationCodeService codeService; // 注入发码服务

    // 练习一：发送验证码接口
    @PostMapping("/sendCode")
    public Result<Void> sendCode(@RequestParam String phone) {
        codeService.sendCode(phone);
        return Result.success("验证码已发送，请查看控制台", null);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", null);
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO dto) {
        return Result.success("登录成功", userService.login(dto));
    }

    @GetMapping("/user/info")
    public Result<User> info(@RequestHeader(value = "Authorization", required = false) String token) {
        tokenParser.parseAndSetContext(token);
        try {
            Long id = BaseContext.getCurrentId();
            User u = userService.getById(id);
            if (u != null) u.setPassword(null);
            return Result.success(u);
        } finally {
            BaseContext.clear();
        }
    }
}