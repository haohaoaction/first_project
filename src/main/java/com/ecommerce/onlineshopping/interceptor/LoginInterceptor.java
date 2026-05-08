package com.ecommerce.onlineshopping.interceptor;

import com.ecommerce.onlineshopping.model.User;
import com.ecommerce.onlineshopping.repository.UserRepository;
import com.ecommerce.onlineshopping.util.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        // Handle OPTIONS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        String token = request.getHeader("Authorization");
        
        if (StringUtils.isNotBlank(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtils.validateToken(token)) {
                // Store user info in request attribute for Controller to use
                Long userId = jwtUtils.getUserId(token);
                String role = jwtUtils.getRole(token);

                // Real-time account status check
                Optional<User> userOpt = userRepository.findById(userId);
                if (!userOpt.isPresent() || userOpt.get().getStatus() == null || userOpt.get().getStatus() != 1) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    Map<String, Object> result = new HashMap<>();
                    result.put("code", 401);
                    
                    String msg = "账号状态异常，请重新登录";
                    if (userOpt.isPresent()) {
                        Integer status = userOpt.get().getStatus();
                        if (status != null) {
                            if (status == 0) {
                                msg = "账号待审核或已禁用";
                            } else if (status == 2) {
                                msg = "账号已被封禁";
                            }
                        }
                    } else {
                        msg = "账号不存在";
                    }
                    
                    result.put("msg", msg);
                    response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                    return false;
                }

                request.setAttribute("userId", userId);
                request.setAttribute("role", role);

                // Check admin API access
                if (uri.startsWith("/api/admin")) {
                    if (!"ADMIN".equals(role)) {
                         response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                         response.setContentType("application/json;charset=UTF-8");
                         Map<String, Object> result = new HashMap<>();
                         result.put("code", 403);
                         result.put("msg", "无权限访问后台接口");
                         response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                         return false;
                    }
                }

                // Check merchant API access
                if (uri.startsWith("/api/merchant")) {
                    if (!"MERCHANT".equals(role) && !"ADMIN".equals(role)) {
                         response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                         response.setContentType("application/json;charset=UTF-8");
                         Map<String, Object> result = new HashMap<>();
                         result.put("code", 403);
                         result.put("msg", "无权限访问商家接口");
                         response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                         return false;
                    }
                }

                return true;
            }
        }

        // If no token or invalid token, check if it's a public path
        if (isPublicPath(uri)) {
            return true;
        }

        // Return 401 Unauthorized for private paths
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("msg", "未登录或登录已过期");
        response.getWriter().write(new ObjectMapper().writeValueAsString(result));
        return false;
    }

    private boolean isPublicPath(String uri) {
        return uri.startsWith("/api/products") ||
               uri.startsWith("/api/categories") ||
               uri.startsWith("/api/goods") ||
               uri.startsWith("/api/shops") ||
               uri.startsWith("/api/comments") ||
               uri.startsWith("/api/recommend") ||
               uri.startsWith("/api/currency") ||
               uri.startsWith("/api/auth/login") ||
               uri.startsWith("/api/auth/register") ||
               uri.startsWith("/api/sms") ||
               uri.startsWith("/static") ||
               uri.equals("/error");
    }
}
