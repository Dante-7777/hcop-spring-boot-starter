package com.hirisun.hcop.starter.common.exception;

import com.hirisun.hcop.api.exception.ApmException;
import com.hirisun.hcop.api.exception.CommonErrorEnum;
import com.hirisun.hcop.api.result.ApiResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author: baiMl
 * @title: ApiExceptionHandler
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 16:00
 */
@RestControllerAdvice
@ResponseBody
public class ApiExceptionHandler {


    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ApiResult exceptionHandler(Exception e, HandlerMethod hm) {
        ApiException ce = hm.getMethodAnnotation(ApiException.class);
        if (ce == null) {
            logger.error(e.getMessage(), e);
            return ApiResult.errorWithArgs(CommonErrorEnum.INTERNAL_SERVER_ERROR_ARGS, e.getMessage());
        }
        CommonErrorEnum st = ce.value();
        logger.error(st.getMessage(), e);
        return ApiResult.ofFail(st);
    }

    @ExceptionHandler(ApmException.class)
    public ApiResult serviceExceptionHandler(ApmException e) {
        logger.error(e.getMessage(), e);
        return ApiResult.ofFail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ApiResult handleMethodArgumentNotValidExceptionHandler(MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();
        if (bindingResult == null) {
            return ApiResult.ofFail(CommonErrorEnum.INTERNAL_SERVER_ERROR_ARGS.getCode(), ex.getBindingResult().getGlobalError().getDefaultMessage());
        }
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return ApiResult.ofFail(CommonErrorEnum.INTERNAL_SERVER_ERROR_ARGS.getCode(), ex.getBindingResult().getGlobalError().getDefaultMessage());
        }
        List<String> list = new ArrayList<>();
        for (FieldError fieldError : fieldErrors) {
            list.add(fieldError.getDefaultMessage());
        }
        Collections.sort(list);
        return ApiResult.ofFail(CommonErrorEnum.INTERNAL_SERVER_ERROR_ARGS.getCode(), list.toString());
    }
}
