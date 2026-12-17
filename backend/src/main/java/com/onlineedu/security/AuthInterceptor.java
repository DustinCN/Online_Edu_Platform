package com.onlineedu.security;

import com.onlineedu.common.BusinessException;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final TokenStore tokenStore;

    public AuthInterceptor(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        String token = this.resolveToken(request);
        Optional<LoginUser> userOptional = this.tokenStore.resolve(token);
        // 课程目录公开，详情仍需要区分游客、任课教师与已选课学生。
        if (this.isPublicGet(request)) {
            userOptional.ifPresent(user -> request.setAttribute("loginUser", user));
            return true;
        }
        if (!userOptional.isPresent()) {
            throw BusinessException.unauthorized("登录已失效，请重新登录");
        }
        LoginUser user = userOptional.get();
        request.setAttribute("loginUser", user);
        HandlerMethod handlerMethod = (HandlerMethod)handler;
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null && user.getRole() != requireRole.value()) {
            throw BusinessException.forbidden("当前账号无权执行该操作");
        }
        return true;
    }

    private boolean isPublicGet(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI();
        return "/api/courses".equals(path) || path.matches("^/api/courses/[^/]+$");
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }
        return request.getHeader("X-Token");
    }
}
