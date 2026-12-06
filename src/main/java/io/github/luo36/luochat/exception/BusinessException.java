// 自定义业务异常类
package io.github.luo36.luochat.exception;

//相当于给父类套了壳，方便区分异常的来源
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message); // 把异常消息给父类处理
    }
}
