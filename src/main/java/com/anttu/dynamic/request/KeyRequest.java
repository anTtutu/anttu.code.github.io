package com.anttu.dynamic.request;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotNull;

/**
 * 私钥输入参数（其实就是客户端通过服务端返回的公钥加密后的客户端自己生成的公钥）
 *
 * @ClassName：KeyRequest
 * @Description：
 * @author：Anttu
 * @Date：27/10/2021 21:14
 */
@Schema(description = "密钥交换请求参数")
public class KeyRequest {
    @Schema(description = "客户端自己生成的公钥，已用服务端 RSA 公钥加密后的 Base64 字符串", required = true)
    @NotNull
    private String clientEncryptPublicKey;

    public String getClientEncryptPublicKey() {
        return clientEncryptPublicKey;
    }

    public void setClientEncryptPublicKey(String clientEncryptPublicKey) {
        this.clientEncryptPublicKey = clientEncryptPublicKey;
    }
}
