package com.anttu.dynamic.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * RSA输出参数
 *
 * @ClassName：RSAResponse
 * @Description：
 * @author：Anttu
 * @Date：27/10/2021 21:13
 */
@Schema(description = "服务端 RSA 密钥响应")
public class RSAResponse extends BaseResponse {
    @Schema(description = "服务端 RSA 公钥（Base64 编码），客户端用此加密自身公钥后上传")
    private String serverPublicKey;

    @Schema(description = "服务端 RSA 私钥（仅内部使用，接口不应返回此字段）", hidden = true)
    private String serverPrivateKey;

    public static class Builder{
        private String serverPublicKey;

        private String serverPrivateKey;

        public Builder setServerPublicKey(String serverPublicKey){
            this.serverPublicKey = serverPublicKey;
            return this;
        }

        public Builder setServerPrivateKey(String serverPrivateKey){
            this.serverPrivateKey = serverPrivateKey;
            return this;
        }

        public RSAResponse build(){
            return new RSAResponse(this);
        }

    }

    public static Builder options(){
        return new Builder();
    }

    public RSAResponse(Builder builder){
        this.serverPrivateKey = builder.serverPrivateKey;
        this.serverPublicKey = builder.serverPublicKey;
    }

    public String getServerPrivateKey() {
        return serverPrivateKey;
    }

    public String getServerPublicKey() {
        return serverPublicKey;
    }
}
