package com.volunteer.volunteersystem.common;

import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * 全局异常处理器
 * 用于统一拦截并处理系统中的各类异常，确保返回给前端的数据格式一致
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理 @Valid 参数校验失败异常
     * 当 Controller 层使用 @Valid 注解且参数不符合 DTO 中的约束时触发
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidationExceptions(MethodArgumentNotValidException ex) {
        // 获取所有校验错误的字段列表
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String message = "参数校验失败";
        
        if (!fieldErrors.isEmpty()) {
            // 提取第一个错误字段的提示信息
            message = fieldErrors.get(0).getDefaultMessage();
        }
        
        return Result.error(message);
    }

    /**
     * 处理绑定异常（通常用于表单提交等非 JSON 格式的校验）
     */
    @ExceptionHandler(BindException.class)
    public Result handleBindException(BindException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String message = fieldErrors.isEmpty() ? "参数绑定失败" : fieldErrors.get(0).getDefaultMessage();
        return Result.error(message);
    }

    /**
     * 处理业务逻辑中抛出的运行时异常
     * 捕获 Service 层手动抛出的 RuntimeException，将其转化为友好的错误提示
     */
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException ex) {
        return Result.error(ex.getMessage());
    }
}
