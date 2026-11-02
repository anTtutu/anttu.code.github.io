package com.anttu.dynamic.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：AppRequest
 * @Description：App 的请求参数
 * @author：Anttu
 * @Date：1/11/2021 20:21
 */
@Schema(description = "应用请求参数")
@Data
public class AppRequest {
    @Schema(description = "应用 ID", example = "APP_20211101_XXXXXX")
    private String appId;

    @Schema(description = "应用密钥", example = "xxxxxxxxxxxxxxxx")
    private String appSecret;

    @Schema(description = "应用名称", example = "my-service")
    private String appName;
}
