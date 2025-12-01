package com.storyplatform.exception;

import com.storyplatform.common.ResponseResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理运行时异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseResult<?> handleRuntimeException(RuntimeException e) {
        return ResponseResult.error(500, e.getMessage());
    }
    
    /**
     * 处理所有异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(Exception.class)
    public ResponseResult<?> handleException(Exception e) {
        return ResponseResult.error(500, "服务器内部错误：" + e.getMessage());
    }
}