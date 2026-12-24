package org.example.test_fin.config;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.test_fin.common.BusinessException;
import org.example.test_fin.common.UserContext;
import org.example.test_fin.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;
    public AuthInterceptor(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    private boolean isPublic(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        if (!"GET".equalsIgnoreCase(method)) {
            return "/api/auth/login".equals(uri) || "/api/auth/register".equals(uri);
        }
        return "/api/categories".equals(uri) || "/api/categories/".equals(uri)
                || "/api/goods/list".equals(uri)
                || uri.matches("/api/goods/\\d+")
                || uri.matches("/api/goods/\\d+/reviews")
                || uri.matches("/api/users/\\d+/profile")
                || uri.startsWith("/api/comments/user/")
                || uri.startsWith("/api/announcements");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublic(request)) return true;
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) throw new BusinessException(401, "请先登录");
        try {
            Claims claims = jwtUtil.parse(auth.substring(7));
            UserContext.set(Long.valueOf(claims.getSubject()), claims.get("role", String.class));
            return true;
        } catch (Exception e) {
            throw new BusinessException(401, "登录已失效，请重新登录");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}