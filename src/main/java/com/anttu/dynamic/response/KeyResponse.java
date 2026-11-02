package com.anttu.dynamic.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 私钥输出参数
 *
 * @ClassName：KeyResponse
 * @Description：
 * @author：Anttu
 * @Date：27/10/2021 21:11
 */
@Schema(description = "密钥交换响应结果")
public class KeyResponse extends BaseResponse {
    @Schema(description = "系统对称加密密钥，已用客户端公钥加密，客户端用自身私钥解密后使用")
    private String key;

    public static class Builder{
        private String key;

        public Builder setKey(String key){
            this.key = key;
            return this;
        }

        public KeyResponse build(){
            return new KeyResponse(this);
        }
    }

    public static Builder options(){
        return new Builder();
    }

    private KeyResponse(Builder builder){
        this.key = builder.key;
    }

    public String getKey() {
        return key;
    }
}
