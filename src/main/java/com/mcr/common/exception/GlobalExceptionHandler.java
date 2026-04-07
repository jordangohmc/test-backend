package com.mcr.common.exception;


import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.mcr.common.R;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.ReflectionException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLSyntaxErrorException;


@Slf4j
@ResponseBody
@ControllerAdvice(annotations = {RestController.class, Controller.class})
public class GlobalExceptionHandler {

    /**
     * database 的报错
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public R<String> handleSqlExceptionHandler(SQLIntegrityConstraintViolationException ex) {
        if (ex.getMessage().contains("Duplicate entry")) {
            String[] split = ex.getMessage().split(" ");
            if (split.length >= 3 && "tb_tree_identity.plot_uid".equals(split[3])) {
                String msg = "Tree ID, already in use";
                return R.error(msg);
            }
            String msg = "Input data: [" + split[2] + "]Sql duplicate entry, already use ";
            return R.error(msg);
        }
        if (ex.getMessage().contains("cannot be null")) {
            String[] split = ex.getMessage().split(" ");
            String columnName = split[1];
            String msg = columnName + " cannot be null";
            return R.error(msg);
        }
        return R.error("err");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public R<String> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        if (ex.getCause() instanceof SQLException sqlException) {
            if (sqlException.getMessage().contains("Duplicate entry")) {
                String sqlMessage = sqlException.getMessage();
                String[] split = sqlMessage.replace("'", "").split(" ");
                if (split.length >= 3) {
                    String inputData = split[2];
                    String fieldName = split[5];
                    // 提取字段名中的最后一部分
                    String[] fieldNameSplit = fieldName.split("\\.");
                    String actualFieldName = fieldNameSplit[fieldNameSplit.length - 1];
                    String msg = "[ Input Data: " + inputData + " & Field: " + actualFieldName +
                            " ], SQL duplicate entry.";
                    return R.error(msg);
                }
            } else if (sqlException.getMessage().contains("doesn't have a default value")) {
                String[] split = sqlException.getMessage().split(" ");
                String columnName = split[1];
                String msg = columnName + " cannot be null";
                return R.error(msg);
            } else if (sqlException.getMessage().contains("a foreign key constraint fails")) {
                String[] parts = sqlException.getMessage().split("FOREIGN KEY \\(");
                if (parts.length > 1) {
                    String columnInfo = parts[1].split("\\) REFERENCES")[0]; // 提取外键列
                    String referencedTable = parts[1].split("REFERENCES ")[1].split("`")[1]; // 提取引用表
                    String msg = String.format(
                            "Operation failed due to invalid or missing reference in column '%s'. Please check if the related data exists in table '%s'.",
                            columnInfo, referencedTable
                    );
                    return R.error(msg);
                } else {
                    return R.error("Operation failed due to a foreign key constraint violation.");
                }
            }
        }
        log.error(ex.getMessage());
        return R.error("SQL Error Updating Database." + ex.getMessage());
    }


    @ExceptionHandler(SQLSyntaxErrorException.class)
    public R<String> handleSQLSyntaxErrorException(SQLSyntaxErrorException ex) {
        String msg = "SQL Syntax Error: " + ex.getMessage();
        return R.error(msg);
    }

    @ExceptionHandler(NullPointerException.class)
    public R<String> handleNullPointerException(NullPointerException ex) {
        return R.error("NullPointerException occurred: " + ex.getMessage());
    }

    @ExceptionHandler(ReflectionException.class)
    public R<String> ReflectionException(ReflectionException ex) {
        String msg = "System Error : " + ex.getMessage();
        return R.error(msg);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public R<String> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof InvalidFormatException invalidFormatException) {
            String fieldName = invalidFormatException.getPath().get(0).getFieldName();
            String invalidValue = invalidFormatException.getValue().toString();
//            String expectedValues = Arrays.stream(AttendanceStatus.values())
//                    .map(Enum::name)
//                    .collect(Collectors.joining(", "));
//            String msg = "Invalid value '" + invalidValue + "' for field '" + fieldName +
//                    "'. Expected values: " + expectedValues;
            String msg = "Invalid value '" + invalidValue + "' for field '" + fieldName;
            return R.error(msg);
        }
        return R.error("Request body is not readable");
    }

    @ExceptionHandler(BindException.class)
    public R<String> handleValidationException(BindException ex) {
        StringBuilder errorMessage = new StringBuilder();
        BindingResult bindingResult = ex.getBindingResult();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errorMessage.append(error.getDefaultMessage()).append(". ");
        }
        return R.error(errorMessage.toString());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public R<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return R.error("IllegalArgumentException: " + ex.getMessage());
    }

    @ExceptionHandler(CommonException.class)
    public R<String> handleCommonException(CommonException ex) {
        return R.error(ex.getMessage(), ex);
    }
//    @ExceptionHandler(RedisConnectionFailureException.class)
//    @ResponseBody
//    public R<String> handleRedisConnectionFailureException(RedisConnectionFailureException ex) {
//        String errorMsg = "Unable to connect to Redis: " + ex.getMessage();
//        return R.error(errorMsg);
//    }
}
