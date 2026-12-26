package com.example.expense.common;

import lombok.Getter;

/** Expected, user-facing error (bad input, missing row, ...). */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
