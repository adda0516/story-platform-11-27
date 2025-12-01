package com.storyplatform.vo;

import lombok.Data;

/**
 * 登录请求VO
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
