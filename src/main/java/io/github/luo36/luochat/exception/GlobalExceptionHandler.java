// 全局异常处理器
package io.github.luo36.luochat.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;


// @RestControllerAdvice 本质上是 @ControllerAdvice + @ResponseBody 的组合
// @ControllerAdvice负责增强范围： 它的核心作用是让原本只属于单个 Controller 的 @ExceptionHandler、@ModelAttribute 等方法，升级为对所有 Controller 生效的全局配置。
// @ResponseBody负责定义输出格式：它的作用是告诉 Spring：跳过视图解析器，把方法的返回值直接写入 HTTP 响应体。

// 加上 @RestControllerAdvice 的核心功能，是让一个类成为全局的 Controller 增强器。
// 它能将原本只属于单个 Controller 的异常处理、数据绑定等逻辑，提升为对所有（或指定范围）Controller 生效的全局规则。

@RestControllerAdvice   // 全局统一处理 Controller 层异常和响应的注解
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)  // 只接管BusinessException
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException e) {    // 出现异常时返回400状态码
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)    // http 400
                .body(Map.of("code",400,"message",e.getMessage())); // 响应体{"code":400, "message","...message..."}
    }

    // 如果不是业务异常，则内部处理
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR) // http 500
                .body(Map.of("code", 500, "message", "服务器内部错误"));
    }
}
