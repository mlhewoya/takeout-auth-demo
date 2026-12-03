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
        String username = dto.getUsername();

        // 1. 检查是否已经被锁定
        loginProtectService.checkLocked(username);

        // 2. 查询用户
        User user = userMapper.getByUsername(username);
        if (user == null) {
            loginProtectService.recordFail(username);
            throw new BusinessException("账号或密码错误");
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            loginProtectService.recordFail(username);
            throw new BusinessException("账号或密码错误");
        }

        // 4. 登录成功，清除失败记录
        loginProtectService.clearFail(username);

        // 5. 签发 Token
        String token = jwtUtil.createToken(user.getId(), user.getUsername());
        return new LoginVO(token, user.getId(), user.getUsername());
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }
}