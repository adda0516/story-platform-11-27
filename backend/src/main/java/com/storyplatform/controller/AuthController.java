package com.storyplatform.controller;

import com.storyplatform.common.ResponseResult;
import com.storyplatform.service.UserService;
import com.storyplatform.vo.LoginRequest;
import com.storyplatform.vo.RegisterRequest;
import com.storyplatform.vo.TokenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器，处理用户注册和登录请求
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * @param request 注册请求
     * @return 响应结果
     */
    @PostMapping("/register")
    public ResponseResult<?> register(@RequestBody RegisterRequest request) {
        try {
            // 参数验证
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseResult.error(400, "用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseResult.error(400, "密码不能为空");
            }
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseResult.error(400, "邮箱不能为空");
            }

            // 调用服务层注册用户
            userService.register(request);

            return ResponseResult.success("注册成功");
        } catch (RuntimeException e) {
            return ResponseResult.error(400, e.getMessage());
        } catch (Exception e) {
            return ResponseResult.error(500, "注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     * @param request 登录请求
     * @return 响应结果，包含token
     */
    @PostMapping("/login")
    public ResponseResult<TokenResponse> login(@RequestBody LoginRequest request) {
        try {
            // 参数验证
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseResult.error(400, "用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseResult.error(400, "密码不能为空");
            }

            // 调用服务层登录用户
            TokenResponse tokenResponse = userService.login(request);

            return ResponseResult.success(tokenResponse);
        } catch (RuntimeException e) {
            return ResponseResult.error(400, e.getMessage());
        } catch (Exception e) {
            return ResponseResult.error(500, "登录失败：" + e.getMessage());
        }
    }
}