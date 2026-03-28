package com.contractrisk.agent.common.exception;

import lombok.Getter;

/**
 * 业务异常，用于主动抛出可预期的错误
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
