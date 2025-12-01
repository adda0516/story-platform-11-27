package com.storyplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.storyplatform.entity.User;
import com.storyplatform.vo.LoginRequest;
import com.storyplatform.vo.RegisterRequest;
import com.storyplatform.vo.TokenResponse;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户注册
     * @param request 注册请求
     * @return 用户对象
     */
    User register(RegisterRequest request);
    
    /**
     * 用户登录
     * @param request 登录请求
     * @return 包含token的响应
     */
    TokenResponse login(LoginRequest request);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    User getByUsername(String username);
    
    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户对象
     */
    User getByEmail(String email);
    
    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密密码
     * @return 是否匹配
     */
    boolean validatePassword(String rawPassword, String encodedPassword);
    
    /**
     * 加密密码
     * @param password 原始密码
     * @return 加密后的密码
     */
    String encodePassword(String password);
}