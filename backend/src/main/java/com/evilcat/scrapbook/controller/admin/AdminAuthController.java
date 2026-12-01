package com.evilcat.scrapbook.controller.admin;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.config.AdminAuth;
import com.evilcat.scrapbook.config.AdminAuthInterceptor;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    public record LoginRequest(String password) {
    }

    private final AdminAuth adminAuth;

    public AdminAuthController(AdminAuth adminAuth) {
        this.adminAuth = adminAuth;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest req) {
        Map<String, Object> token = adminAuth.login(req == null ? null : req.password());
        if (token.isEmpty()) {
            throw new BusinessException("密码不对，本喵不认识你");
        }
        return Result.ok(token);
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = AdminAuthInterceptor.TOKEN_HEADER, required = false) String token) {
        adminAuth.revoke(token);
        return Result.ok();
    }

    /** 前端刷新页面时用它验证本地存的 token 还有没有效。 */
    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        return Result.ok(Map.of("role", "owner"));
    }
}
