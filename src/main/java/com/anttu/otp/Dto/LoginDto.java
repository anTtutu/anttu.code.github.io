package com.anttu.otp.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：LoginDto
 * @Description：登录 Dto
 * @author：Anttu
 * @Date：21/1/2022 11:12
 */
@Schema(description = "OTP 登录请求参数")
@Data
public class LoginDto {
    @Schema(description = "账号", example = "admin")
    private String account;

    @Schema(description = "密码", example = "123456")
    private String password;

    @Schema(description = "OTP 动态口令（6位数字，有效期30秒）", example = "123456")
    private String otpPassword;

    @Schema(description = "OTP 密钥（可选，通常由服务端绑定时生成）")
    private String otpSecKey;
}
