package com.anttu.dynamic.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：AppResponse
 * @Description：App 应用返回值
 * @author：Anttu
 * @Date：2/11/2021 10:23
 */
@Schema(description = "通用响应结果")
@Data
public class AppResponse extends BaseResponse {
    @Schema(description = "响应码，200=成功", example = "200")
    private int Code;

    @Schema(description = "响应信息", example = "Success")
    private String msg;

    @Schema(description = "响应数据，具体类型取决于接口")
    private Object data;

    /**
     * 返回成功
     * @param object
     * @return
     */
    public static AppResponse success (Object object) {
        AppResponse appResponse = new AppResponse();
        appResponse.setCode(200);
        appResponse.setMsg("Success");
        appResponse.setData(object);
        return appResponse;
    }

    /**
     * 返回失败
     * @param code
     * @param msg
     * @param object
     * @return
     */
    public static AppResponse failed (int code, String msg, Object object) {
        AppResponse appResponse = new AppResponse();
        appResponse.setCode(code);
        appResponse.setMsg(msg);
        appResponse.setData(object);
        return appResponse;
    }
}
