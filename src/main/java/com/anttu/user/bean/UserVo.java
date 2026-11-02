package com.anttu.user.bean;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：UserVo
 * @Description：用户Vo
 * @author：Anttu
 * @Date：20/8/2021 10:07
 */
@Schema(description = "用户信息")
@Data
public class UserVo {
    @Schema(description = "用户 ID", example = "1")
    private int id;

    @Schema(description = "账号", example = "admin")
    private String account;

    @Schema(description = "密码", example = "123456")
    private String password;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "性别，0=女，1=男", example = "1", allowableValues = {"0", "1"})
    private int sex;

    @Schema(description = "公司", example = "Anttu Inc.")
    private String company;
}
