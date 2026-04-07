package com.mcr.common.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CommonException extends BaseException {
    public CommonException(String module, String code, Object[] args, String defaultMessage) {
        super(module, code, args, defaultMessage);
    }

    public CommonException(String code) {
        super(getCallingMethodName(), code);
//        super("", code);
    }

    public CommonException(String code, Object[] args) {
        super(getCallingMethodName(), code, args, "User not found");
    }

    private static String getCallingMethodName() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (!element.getClassName().equals(CommonException.class.getName())
                    && !element.getClassName().startsWith("java.lang")) {
                return element.getClassName() + "#" + element.getMethodName();
            }
        }
        return "UnknownModule";
    }

}
