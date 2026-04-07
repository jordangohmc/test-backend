package com.mcr.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用返回结果，服务端响应的数据最终都会封装成此对象
 *
 * @param <T>
 */
@Data
public class R<T> implements Serializable {
    private Integer code;
    private String message;
    private T data;
    private Object exception; // 新增字段
    private String version;
    private String mobileVersion;
    // 0    临时使用 Error
    // 200	Success	请求成功，返回结果。
    // 400	Bad Request	请求参数错误，比如缺少必要参数或参数格式不正确。
    // 401	Unauthorized	未授权，用户未登录或令牌失效。
    // 403	Forbidden	权限不足，用户已登录但无操作权限。
    // 404	Not Found	请求的资源不存在。
    // 500	Internal Server Error	服务器内部错误。
    // 502	Bad Gateway	网关错误，通常是服务间通信问题导致的失败。

    public static <T> R<T> success(T object) {
        R<T> r = new R<>();
        r.message = "OK";
        r.data = object;
        r.code = 200;
        r.version = BaseContext.getVersion();
        r.mobileVersion = BaseContext.getMobileVersion();
        return r;
    }

    public static <T> R<T> error(String message, Integer code) {
        R<T> r = new R<>();
        r.message = message;
        r.code = code;
        return r;
    }

    public static <T> R<T> error(String message) {
        R<T> r = new R<>();
        r.message = message;
        r.code = 0;
        return r;
    }

    public static <T, U> R<T> error(String message, U ex) {
        R<T> r = new R<>();
        r.message = message;
        r.code = 0;
        r.exception = ex;
        return r;
    }
}
