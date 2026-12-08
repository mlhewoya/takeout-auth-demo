package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.dto.LoginDTO;
import com.shiguang.takeout.dto.RegisterDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.mapper.UserMapper;
import com.shiguang.takeout.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginProtectService loginProtectService; // 注入防刷服务

    public void register(RegisterDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new BusinessException("用户名不能为空");
        }

        // --- 新增的密码强度校验开始 ---
        String password = dto.getPassword();
        if (password == null || password.length() < 8) {
            throw new BusinessException("密码不能少于8位");
        }
        // 正则表达式：必须包含大写字母、小写字母和特殊字符
        // ^(?=.*[a-z])(?=.*[A-Z])(?=.*\W).{8,}$
        if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\W).{8,}$")) {
            throw new BusinessException("密码不少于8位，且必须包含大写字母、小写字母和特殊符号");
        }
        // --- 新增的密码强度校验结束 ---

        if (userMapper.getByUsername(dto.getUsername()) != null) {
            throw new BusinessException("账号已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // BCrypt 加密
        user.setPhone(dto.getPhone());
        userMapper.insert(user);
    }

    public LoginVO login(LoginDTO dto) {
        // 【新增】校验空用户名，抛 400 参数错误
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空"); // 这个在 Handler 里默认会变成 4001，你可以专门在 Handler 里加个判断，或者直接在这里抛自定义异常
        }

        String username = dto.getUsername();
        loginProtectService.checkLocked(username);

        User user = userMapper.getByUsername(username);
        if (user == null) {
            loginProtectService.recordFail(username);
            throw new BusinessException("账号或密码错误"); // 返回 4001
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            loginProtectService.recordFail(username);
            throw new BusinessException("账号或密码错误"); // 返回 4001
        }

        loginProtectService.clearFail(username);
        String token = jwtUtil.createToken(user.getId(), user.getUsername());
        return new LoginVO(token, user.getId(), user.getUsername());
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }
}