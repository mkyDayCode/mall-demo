package com.mky.scsx.config;

import com.mky.scsx.pojo.User;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * 登录 + 角色拦截器：
 * 1. 校验请求头中的 token 是否对应 Redis 中的有效会话；
 * 2. 校验当前用户是否有权访问该接口（后台管理只允许管理员）。
 */
public class LoginInterceptor implements HandlerInterceptor {

    private static final String TOKEN_PREFIX = "login:token:";
    private static final String USER_INFO_PREFIX = "/user/userInfo/";
    private static final int ADMIN_ROLE_ID = 1;
    // 会话有效期（分钟），每次请求会自动续期
    private static final long TIMEOUT_MINUTES = 30;

    // 只有管理员可以访问的后台管理模块
    private static final String[] ADMIN_PREFIXES = {
            "/user/", "/product/", "/order/", "/pay/", "/comment/", "/hot/", "/itemType/"
    };

    private final RedisTemplate<String, Object> redisTemplate;

    public LoginInterceptor(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 只拦截 Controller 方法，静态资源等直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = request.getHeader("authorization");
        if (token == null || token.isEmpty()) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
            return false;
        }

        String key = TOKEN_PREFIX + token;
        Object cached = redisTemplate.opsForValue().get(key);
        if (!(cached instanceof User)) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
            return false;
        }
        User user = (User) cached;

        // 滑动续期：有访问就延长会话
        redisTemplate.expire(key, TIMEOUT_MINUTES, TimeUnit.MINUTES);

        Integer roleId = user.getRole() == null ? null : user.getRole().getRoleId();
        boolean isAdmin = roleId != null && roleId == ADMIN_ROLE_ID;
        String uri = request.getRequestURI();

        // 个人资料：管理员可看任何人，普通用户只能看自己
        if (uri.startsWith(USER_INFO_PREFIX)) {
            String targetUsername = uri.substring(USER_INFO_PREFIX.length());
            if (isAdmin || targetUsername.equals(user.getUsername())) {
                return true;
            }
            writeError(response, HttpServletResponse.SC_FORBIDDEN, "没有权限");
            return false;
        }

        // 后台管理接口：只允许管理员
        if (isAdminOnly(uri) && !isAdmin) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN, "没有权限");
            return false;
        }
        return true;
    }

    private boolean isAdminOnly(String uri) {
        for (String prefix : ADMIN_PREFIXES) {
            if (uri.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private void writeError(HttpServletResponse response, int status, String msg) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"msg\":\"" + msg + "\"}");
    }
}
