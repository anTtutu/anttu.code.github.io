package com.anttu.dynamic.controller;

import javax.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.anttu.dynamic.request.KeyRequest;
import com.anttu.dynamic.response.KeyResponse;
import com.anttu.dynamic.response.RSAResponse;
import com.anttu.dynamic.service.EncryptOpenService;
import com.anttu.dynamic.util.SingleResult;

/**
 * 描述
 *
 * @ClassName：EncryptController
 * @Description：
 * @author：Anttu
 * @Date：27/10/2021 21:09
 */
@Tag(name = "加密服务", description = "提供 RSA 公钥获取与密钥交换服务，用于客户端与服务端之间的混合加密通信")
@RestController
@RequestMapping("open/encrypt")
public class EncryptController {
    @Autowired
    private EncryptOpenService encryptOpenService;

    @Operation(summary = "获取服务端 RSA 公钥", description = "返回服务端 RSA 公钥，客户端使用该公钥加密自己生成的 AES 密钥后上传")
    @RequestMapping(value = "getRSA",method = RequestMethod.POST)
    public SingleResult<RSAResponse> getRSA(){
        return encryptOpenService.getRSA();
    }

    @Operation(summary = "获取加解密密钥", description = "客户端上传用服务端公钥加密过的自身公钥，服务端返回用客户端公钥加密的对称密钥")
    @RequestMapping(value = "getKey",method = RequestMethod.POST)
    public SingleResult<KeyResponse> getKey(@Valid @RequestBody KeyRequest request)throws Exception{
        return encryptOpenService.getKey(request);
    }
}
