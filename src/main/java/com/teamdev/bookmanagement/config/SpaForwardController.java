package com.teamdev.bookmanagement.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * SPA 回退控制器。
 * 前端 Vue Router 用的是 history 模式，浏览器直接访问 /home、/login 等"页面路径"时，
 * 后端 static 目录里并没有对应的文件，会返回 404，导致刷新页面白屏。
 * 这里把所有前端页面路由统一转发到 index.html，交给 Vue Router 渲染。
 * 注意：Spring Boot 3 的 PathPatternParser 不支持正则，所以不能用
 * {@code @GetMapping("/{path:[^\\.]*}")} 这种老写法，必须显式列出所有路由。
 */
@Controller
public class SpaForwardController {

    @GetMapping({
            "/",
            "/login",
            "/forgot-password",
            "/home",
            "/categories",
            "/stats",
            "/books",
            "/book/{id}",
            "/borrow",
            "/profile",
            "/profile/name",
            "/profile/password",
            "/profile/email",
            "/profile/avatar",
            "/users",
            "/book-manage",
            "/book-copy",
            "/book-type-manage",
            "/borrow-manage",
            "/announcement"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
