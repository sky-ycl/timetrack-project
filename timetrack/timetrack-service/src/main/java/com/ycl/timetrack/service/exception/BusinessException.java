package com.ycl.timetrack.service.exception;

import com.ycl.timetrack.service.common.ErrorCode;
import lombok.Getter;

/**
 * Description: 业务异常，用于可预期的业务错误
 * Author: ycl
 * Date: 2026-06-25
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 错误码 */
    private final Integer code;

    /**
     * 使用错误码枚举构造
     *
     * @param errorCode 错误码枚举
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /**
     * 使用自定义错误码和消息构造
     *
     * @param code    错误码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
