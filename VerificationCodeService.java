package com.shiguang.takeout.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VerificationCodeService {
    // 模拟缓存，存放手机号和对应的验证码
    private final Map<String, String> codeCache = new ConcurrentHashMap<>();

    public void sendCode(String phone) {
        // 1. 生成 6 位随机验证码（000000 - 999999）
        String code = String.format("%06d", new Random().nextInt(1000000));

        // 2. 存入缓存
        codeCache.put(phone, code);

        // 3. 控制台模拟发送短信
        System.out.println("==================================================");
        System.out.println("【短信模拟】手机号：" + phone + "，验证码：" + code);
        System.out.println("==================================================");
    }

    public boolean verifyCode(String phone, String code) {
        String cacheCode = codeCache.get(phone);
        if (cacheCode != null && cacheCode.equals(code)) {
            codeCache.remove(phone); // 验证成功后销毁验证码
            return true;
        }
        return false;
    }
}