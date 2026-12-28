package org.hnit.cardemo.common;

import jakarta.servlet.http.*;
import org.hnit.cardemo.entity.User;
import org.hnit.cardemo.mapper.UserMapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class Access implements WebMvcConfigurer, HandlerInterceptor {
    private final UserMapper users;
    private final HttpServletRequest request;
    public static final BCryptPasswordEncoder PASSWORDS = new BCryptPasswordEncoder();

    public Access(UserMapper users, HttpServletRequest request) {
        this.users = users;
        this.request = request;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/**");
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                if (!user().admin) throw new ApiException(403, "需要管理员权限");
                return true;
            }
        }).addPathPatterns("/api/admin/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        res.setHeader("Cache-Control", "no-store");
        if (!"GET".equals(req.getMethod()) && !"HEAD".equals(req.getMethod()) &&
                !"Yizuche".equals(req.getHeader("X-Requested-With"))) {
            throw new ApiException(403, "请求来源无效");
        }
        return true;
    }

    public User current() {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("uid") instanceof Long id)) return null;
        User user = users.selectById(id);
        if (user == null || user.status != 1 || !Integer.valueOf(user.authVersion).equals(session.getAttribute("ver"))) {
            session.invalidate();
            return null;
        }
        return user;
    }

    public User user() {
        User user = current();
        if (user == null) throw new ApiException(401, "请先登录");
        return user;
    }

    public void owner(long userId) {
        if (user().id != userId) throw new ApiException(403, "只能操作自己的记录");
    }

    public void login(User user) {
        logout();
        HttpSession session = request.getSession();
        session.setAttribute("uid", user.id);
        session.setAttribute("ver", user.authVersion);
    }

    public void logout() {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }
}
