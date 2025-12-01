package com.storyplatform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.storyplatform.entity.User;
import com.storyplatform.mapper.UserMapper;
import com.storyplatform.service.UserService;
import com.storyplatform.utils.JwtUtils;
import com.storyplatform.vo.LoginRequest;
import com.storyplatform.vo.RegisterRequest;
import com.storyplatform.vo.TokenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    // 密码加密器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     * @param request 注册请求
     * @return 用户对象
     */
    @Override
    public User register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userMapper.selectByUsername(request.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (userMapper.selectByEmail(request.getEmail()) != null) {
            throw new RuntimeException("邮箱已被注册");
        }

        // 创建用户对象
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encodePassword(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setCreatedTime(new Date());

        // 保存用户到数据库
        userMapper.insert(user);

        return user;
    }

    /**
     * 用户登录
     * @param request 登录请求
     * @return 包含token的响应
     */
    @Override
    public TokenResponse login(LoginRequest request) {
        // 根据用户名查询用户
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码
        boolean passwordValid = false;
        
        // 检查密码是否为BCrypt格式
        if (user.getPassword().startsWith("$2a$") || user.getPassword().startsWith("$2b$") || user.getPassword().startsWith("$2y$")) {
            // 使用BCrypt验证
            passwordValid = validatePassword(request.getPassword(), user.getPassword());
        } else {
            // 直接比较明文密码（兼容旧数据）
            passwordValid = request.getPassword().equals(user.getPassword());
            
            // 如果验证成功，更新密码为BCrypt格式
            if (passwordValid) {
                user.setPassword(encodePassword(request.getPassword()));
                userMapper.updateById(user);
            }
        }

        if (!passwordValid) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 生成JWT token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 构建响应对象
        TokenResponse response = new TokenResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());

        return response;
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户对象
     */
    @Override
    public User getByEmail(String email) {
        return userMapper.selectByEmail(email);
    }

    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密密码
     * @return 是否匹配
     */
    @Override
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 加密密码
     * @param password 原始密码
     * @return 加密后的密码
     */
    @Override
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
}