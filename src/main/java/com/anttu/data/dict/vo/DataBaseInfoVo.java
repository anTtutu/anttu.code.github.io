package com.anttu.data.dict.vo;

import com.anttu.data.dict.anno.DataColumnName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 描述
 *
 * @ClassName：DataBaseInfoVo
 * @Description：数据库字典基础对象 vo
 * @author：Anttu
 * @Date：24/11/2022 17:26
 */
@Schema(description = "数据库连接信息")
@Data
public class DataBaseInfoVo {
    @Schema(description = "数据库类型", example = "mysql", allowableValues = {"mysql", "oracle", "postgresql", "sqlserver", "clickhouse", "sqlite"})
    @DataColumnName(name = "数据库类型")
    @NotBlank(message = "dbType 不能为空")
    @Pattern(regexp = "(?i)mysql|oracle|postgresql|sqlserver|clickhouse|sqlite", message = "dbType 非法")
    private String dbType;

    @Schema(description = "连接地址（IP/域名，sqlite 时填数据库文件路径）", example = "127.0.0.1")
    @DataColumnName(name = "连接地址")
    @NotBlank(message = "url 不能为空")
    @Size(max = 512, message = "url 长度不能超过 512")
    private String url;

    @Schema(description = "端口（sqlite 可留空）", example = "3306")
    @DataColumnName(name = "端口")
    @Pattern(regexp = "^$|\\d{1,5}$", message = "port 必须为空或 1-5 位数字")
    private String port;

    @Schema(description = "数据库名称 / 实例名 / Schema 名（sqlite 可留空）", example = "my_database")
    @DataColumnName(name = "数据库名称")
    @Size(max = 128, message = "databaseName 长度不能超过 128")
    private String databaseName;

    @Schema(description = "登录账号（sqlite 可留空）", example = "root")
    @DataColumnName(name = "账号")
    @Size(max = 128, message = "userName 长度不能超过 128")
    private String userName;

    @Schema(description = "登录密码（sqlite 可留空）", example = "123456")
    @DataColumnName(name = "密码")
    @Size(max = 256, message = "password 长度不能超过 256")
    private String password;

    @Schema(description = "导出格式", example = "excel", allowableValues = {"excel", "word", "markdown", "html"})
    @DataColumnName(name = "导出格式")
    @Pattern(regexp = "^$|(?i)(excel|word|markdown|html)$", message = "exportFormatType 非法")
    private String exportFormatType;

    @Schema(description = "指定导出的表名列表（为空则导出全部）", example = "[\"user\", \"order\"]")
    @DataColumnName(name = "指定表名列表")
    private List<String> includeTables;
}
