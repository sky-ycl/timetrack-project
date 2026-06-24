package com.ycl.timetrack.service.exception;

import com.ycl.timetrack.service.common.ErrorCode;
import lombok.Getter;

/**
 * Description: 业务异常
 * Date: 2026-06-24
 */
@Getter
public class BusinessException extends RuntimeException {
    private final Integer code;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
