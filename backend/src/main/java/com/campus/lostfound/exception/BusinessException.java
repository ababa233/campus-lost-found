package com.campus.lostfound.exception;

/**
 * 业务规则异常，由控制器转换为页面友好提示。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
