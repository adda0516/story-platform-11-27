package com.storyplatform.vo;

import lombok.Data;

/**
 * Token响应VO
 */
@Data
public class TokenResponse {
    private String token;
    private Long userId;
    private String username;
    private String email;
}
