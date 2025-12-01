package com.storyplatform.vo;

import lombok.Data;

/**
 * 注册请求VO
 */
@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String email;
}
