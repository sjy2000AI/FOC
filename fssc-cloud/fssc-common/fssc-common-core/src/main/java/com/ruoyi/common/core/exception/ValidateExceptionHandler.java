package com.ruoyi.common.core.exception;

import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 捕获@Validated校验的全局异常处理类
 * @date 2024/1/2 9:40
 */
@Slf4j
@RestControllerAdvice
public class ValidateExceptionHandler {

    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<String> exceptionHandler(MethodArgumentNotValidException exception){
        BindingResult result = exception.getBindingResult();
        StringBuilder builder = new StringBuilder();
        if(result.hasErrors()){
            List<ObjectError> errors = result.getAllErrors();
            errors.forEach(error -> {
                FieldError fieldError = (FieldError) error;
                log.warn("Bad Request Parameters: dto entity [{}],field [{}],message [{}]",fieldError.getObjectName(), fieldError.getField(), fieldError.getDefaultMessage());
                builder.append(fieldError.getDefaultMessage());
            });
        }
        return R.fail(builder.toString());
    }
}
