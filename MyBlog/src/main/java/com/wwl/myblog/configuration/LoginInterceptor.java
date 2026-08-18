package com.wwl.myblog.configuration;

import com.wwl.myblog.pojo.desensitized.DesensitizedUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录与权限拦截器
 * 前后端分离项目：未登录返回 401 JSON，写操作非管理员返回 403 JSON（不再做页面重定向）
 */
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * session 中登录用户的 key（登录写入与拦截器校验统一使用该常量）
     */
    public static final String SESSION_KEY = "login";

    /**
     * 管理员角色值（role=1 为管理员）
     */
    public static final int ROLE_ADMIN = 1;

    /**
     * 拦截器预处理方法
     * @param request 请求对象
     * @param response 响应对象
     * @param handler 处理器对象
     * @return 如果返回 true，则继续执行后续的处理逻辑（如控制器方法）；如果返回 false，则中断后续的处理逻辑
     * @throws Exception 可能抛出的异常
     * 是的，preHandle 是在请求进入 Controller 之前（即接受请求返回数据之前）执行的拦截方法。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        Object attribute = request.getSession().getAttribute(SESSION_KEY);

        // 1. 未登录：拦截
        if (attribute == null) {
            writeJson(response, 401, "请先登录");
            return false;
        }

        // 2. 写操作：仅管理员放行
        if (isWriteOperation(request)) {
            DesensitizedUser user = (DesensitizedUser) attribute;
            if (user.getRole() == null || user.getRole() != ROLE_ADMIN) {
                writeJson(response, 403, "权限不足，仅管理员可操作");
                return false;
            }
        }

        //删除评论操作
        if(isDeleteOperation(request)){
            DesensitizedUser user = (DesensitizedUser) attribute;
            if (user.getRole() == null || user.getRole() != ROLE_ADMIN) {
                writeJson(response, 403, "权限不足，仅管理员可操作");
                return false;
            }
        }

        return true;
    }

    /**
     * 判断是否写操作（增删改）
     * 例外：AI 接口（/wwl/ai/**）虽然是 POST，但本质是"读 + 生成"，
     * 登录即可使用，不做管理员校验（否则普通用户无法使用 AI 对话）
     */
    private boolean isWriteOperation(HttpServletRequest request) {
        String method = request.getMethod();
        return ("POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method))
                && !request.getRequestURI().startsWith("/wwl/ai/");
    }

    /**
     * 判断是否删除操作（）
     */
    private boolean isDeleteOperation(HttpServletRequest request){
        String qString = request.getMethod();
        return "DELETE".equalsIgnoreCase(qString);
    }


    /**
     * 输出 JSON 错误响应
     */
    private void writeJson(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
