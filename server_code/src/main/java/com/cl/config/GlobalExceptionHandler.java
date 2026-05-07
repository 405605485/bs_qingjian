package com.cl.config;

import com.cl.entity.EIException;
import com.cl.utils.R;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EIException.class)
    public R handleEIException(EIException ex) {
        return R.error(ex.getCode(), ex.getMsg());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public R handleDuplicateKey(DuplicateKeyException ex) {
        return R.error(400, "数据重复，请检查后重试");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public R handleBadRequest(Exception ex) {
        return R.error(400, "请求参数错误");
    }

    @ExceptionHandler(Exception.class)
    public R handleException(Exception ex) {
        return R.error(500, "系统异常，请稍后重试");
    }
}

