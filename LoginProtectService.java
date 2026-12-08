package com.shiguang.takeout.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginProtectService {

    // 记录账号的失败次数
    private final Map<String, Integer> failCountMap = new ConcurrentHashMap<>();
    // 记录账号锁定状态
    private final Map<String, Boolean> lockMap = new ConcurrentHashMap<>();

    private static final int MAX_FAIL_COUNT = 5;

    // 检查是否被锁定
    public void checkLocked(String username) {
        if (Boolean.TRUE.equals(lockMap.get(username))) {
            throw new RuntimeException("该账号因密码错误次数过多已被锁定，请稍后再试");
        }
    }

    // 记录失败
    public void recordFail(String username) {
        int count = failCountMap.getOrDefault(username, 0) + 1;
        failCountMap.put(username, count);

        if (count >= MAX_FAIL_COUNT) {
            lockMap.put(username, true); // 达到5次，锁定
            System.out.println("【安全警告】账号 " + username + " 已被锁定！");
        } else {
            System.out.println("【安全提示】账号 " + username + " 密码错误，还剩 " + (MAX_FAIL_COUNT - count) + " 次机会");
        }
    }

    // 登录成功，清除记录
    public void clearFail(String username) {
        failCountMap.remove(username);
        lockMap.remove(username);
    }
}