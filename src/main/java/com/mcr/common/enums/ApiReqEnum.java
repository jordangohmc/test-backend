package com.mcr.common.enums;


import lombok.Getter;
import org.springframework.http.HttpMethod;

@Getter
public enum ApiReqEnum {
    TEST_AI(HttpMethod.POST, "/ai/test"),
    REC_AI_DONE(HttpMethod.POST, "/ai/recognition/done/call-back-done"),
    REC_AI_START(HttpMethod.POST, "/ai/recognition/done/call-back-start"),
    REC_AI_ERROR(HttpMethod.POST, "/ai/recognition/done/call-back-error"),

    POST_COMPRESS_TRANSFER(HttpMethod.POST, "/upload/compress-and-shift"),
    GET_OUTLET_ADDRESS(HttpMethod.GET, "/outlet/address"),
    POST_NOTIFICATION(HttpMethod.POST, "/administrator/notification");
    //
    private final HttpMethod method;
    private final String url;

    ApiReqEnum(HttpMethod method, String url) {
        this.method = method;
        this.url = url;
    }

}
