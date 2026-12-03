package com.shiguang.takeout.common;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TokenParser {

    private final JwtUtil jwtUtil;

    public void parseAndSetContext(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String realToken = token.substring(7);
            try {
                Claims claims = jwtUtil.parseToken(realToken);
                Long id = ((Number) claims.get("id")).longValue();
                BaseContext.setCurrentId(id);
            } catch (Exception e) {
                throw new BusinessException("登录状态已失效，请重新登录");
            }
        } else {
            throw new BusinessException("未登录");
        }
    }
}