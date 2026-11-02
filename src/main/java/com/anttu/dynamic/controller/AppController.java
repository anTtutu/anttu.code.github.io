package com.anttu.dynamic.controller;

import java.util.List;

import javax.annotation.Resource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.github.pagehelper.PageInfo;
import com.anttu.dynamic.dto.QueryPageBean;
import com.anttu.dynamic.entity.AppEntity;
import com.anttu.dynamic.request.AppRequest;
import com.anttu.dynamic.response.AppResponse;
import com.anttu.dynamic.service.AppService;
import com.anttu.dynamic.util.AppIDUtils;
import com.anttu.dynamic.util.AppSecretUtils;
import com.anttu.dynamic.util.TokenUtils;

/**
 * 描述
 *
 * @ClassName：AppController
 * @Description：App 应用
 * @author：Anttu
 * @Date：1/11/2021 20:15
 */
@Tag(name = "应用认证", description = "管理应用的 AppId、AppSecret、AccessToken，提供应用注册、鉴权及生命周期管理")
@RestController
@RequestMapping("app/auth")
public class AppController {

    @Resource
    private AppService appService;

    /**
     * 输入appName创建app应用，返回appId，appSecret，accessToken
     * @param appRequest
     * @return
     */
    @Operation(summary = "创建应用（测试）", description = "根据应用名称创建一个新应用，自动生成 appId、appSecret 和初始 accessToken")
    @RequestMapping(value = "test/createApp", method = RequestMethod.POST)
    public AppResponse createApp (@RequestBody AppRequest appRequest) {
        AppEntity appResult = appService.findAppName(appRequest.getAppName());
        if (!ObjectUtils.isEmpty(appResult)) {
            return AppResponse.failed(403, "appName is exists", appResult);
        }
        String appId = AppIDUtils.generateAppId();
        String appSecret = AppSecretUtils.generateAppSecret(appId);
        AppEntity appEntity = new AppEntity();
        appEntity.setAppId(appId);
        appEntity.setAppSecret(appSecret);
        appEntity.setAppName(appRequest.getAppName());
        appEntity.setAccessToken(TokenUtils.createToken());
        appService.insertApp(appEntity);
        return AppResponse.success(appEntity);
    }

    /**
     * 查询单个 app 应用
     * @param appRequest
     * @return
     */
    @Operation(summary = "获取 AccessToken", description = "通过 appId + appSecret 验证应用身份，返回当前有效的 accessToken")
    @RequestMapping(value = "getAccessToken", method = RequestMethod.POST)
    public AppResponse getAccessToken(@RequestBody AppRequest appRequest) {
        AppEntity appEntity = new AppEntity();
        appEntity.setAppId(appRequest.getAppId());
        appEntity.setAppSecret(appRequest.getAppSecret());
        AppEntity appResult = appService.findApp(appEntity);
        if (ObjectUtils.isEmpty(appResult)) {
            return AppResponse.failed(404, "appId not found", appEntity);
        }

        return AppResponse.success(appResult);
    }

    /**
     * 刷新 accessToken
     * @param appRequest
     * @return
     */
    @Operation(summary = "刷新 AccessToken", description = "为指定应用重新生成 accessToken，旧 token 立即失效")
    @RequestMapping(value = "refreshAccessToken", method = RequestMethod.POST)
    public AppResponse refreshAccessToken(@RequestBody AppRequest appRequest) {
        AppEntity appEntity = new AppEntity();
        appEntity.setAppId(appRequest.getAppId());
        appEntity.setAppSecret(appRequest.getAppSecret());

        String accessToken = TokenUtils.createToken();
        int result = appService.updateAccessToken(accessToken, appRequest.getAppId());
        if (result >= 1) {
            AppEntity newAppEntity = appService.findAppId(appEntity.getAppId());
            return AppResponse.success(newAppEntity);
        } else {
            return AppResponse.failed(404, "appId not found", appEntity);
        }
    }

    /**
     * 分页查询 app 应用列表
     * @param queryPageBean
     * @return
     */
    @Operation(summary = "分页查询应用列表", description = "分页返回所有应用信息，包含 appId、appSecret、accessToken 及状态标记")
    @RequestMapping(value = "queryAllAccessToken", method = RequestMethod.POST)
    public AppResponse queryAllAccessToken(@RequestBody QueryPageBean queryPageBean) {
        List<AppEntity> appEntityList = appService.findAll(queryPageBean);
        PageInfo pageInfo = new PageInfo(appEntityList);
        return AppResponse.success(pageInfo);
    }

    /**
     * 刷新app应用密钥
     * @param appRequest
     * @return
     */
    @Operation(summary = "刷新 AppSecret", description = "为指定应用重新生成 appSecret，旧密钥立即失效")
    @RequestMapping(value = "refreshAppSecret", method = RequestMethod.POST)
    public AppResponse refreshAppSecret(@RequestBody AppRequest appRequest){
        AppEntity appResult = appService.findAppId(appRequest.getAppId());
        if (ObjectUtils.isEmpty(appResult)) {
            return AppResponse.failed(404, "appId not found", appRequest);
        }
        int result = appService.refreshAppSecret(AppSecretUtils.generateAppSecret(appRequest.getAppId()), appResult);
        if (result >= 1) {
            AppEntity appEntity = appService.findAppId(appResult.getAppId());
            return AppResponse.success(appEntity);
        } else {
            return AppResponse.failed(404, "appId not found", appRequest);
        }
    }

    /**
     * 修改 app 应用是否可用标记
     * @param appRequest
     * @return
     */
    @Operation(summary = "修改应用可用状态", description = "将指定应用的 isFlag 标记为不可用（1），可用时为 0")
    @RequestMapping(value = "updateIsFlag", method = RequestMethod.POST)
    public AppResponse updateIsFlag(@RequestBody AppRequest appRequest) {
        AppEntity appResult = appService.findAppId(appRequest.getAppId());
        if (ObjectUtils.isEmpty(appResult)) {
            return AppResponse.failed(404, "appId not found", appRequest);
        }
        int result = appService.updateIsFlag(1, appResult.getAppId());
        if (result >= 1) {
            AppEntity appEntity = appService.findAppId(appResult.getAppId());
            return AppResponse.success(appEntity);
        } else {
            return AppResponse.failed(404, "appId not found", appRequest);
        }
    }

    /**
     * 修改 app 应用是否删除标记
     * @param appRequest
     * @return
     */
    @Operation(summary = "修改应用删除状态", description = "将指定应用的 delFlag 标记为已删除（1），未删除时为 0")
    @RequestMapping(value = "updateDelFlag", method = RequestMethod.POST)
    public AppResponse updateDelFlag(@RequestBody AppRequest appRequest) {
        AppEntity appResult = appService.findAppId(appRequest.getAppId());
        if (ObjectUtils.isEmpty(appResult)) {
            return AppResponse.failed(404, "appId not found", appRequest);
        }
        int result = appService.updateDelFlag(1, appResult.getAppId());
        if (result >= 1) {
            AppEntity appEntity = appService.findAppId(appResult.getAppId());
            return AppResponse.success(appEntity);
        } else {
            return AppResponse.failed(404, "appId not found", appRequest);
        }
    }
}
