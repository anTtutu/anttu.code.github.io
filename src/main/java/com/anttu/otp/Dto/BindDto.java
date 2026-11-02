package com.anttu.otp.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：BindDto
 * @Description：绑定 Dto
 * @author：Anttu
 * @Date：21/1/2022 14:39
 */
@Schema(description = "OTP 绑定请求参数")
@Data
public class BindDto {
    @Schema(description = "账号", example = "admin")
    private String account;

    @Schema(description = "客户端密钥（可选，留空由服务端自动生成）")
    private String secretKey;
}
