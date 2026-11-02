package com.anttu.data.dict.vo;

import com.anttu.data.dict.anno.DataColumnName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：TableVo
 * @Description：数据字典表对象 vo
 * @author：Anttu
 * @Date：24/11/2022 17:16
 */
@Schema(description = "数据库表信息")
@Data
public class TableVo {
    @Schema(description = "表名称", example = "user_info")
    @DataColumnName(name = "表名称")
    private String tableName;

    @Schema(description = "表注释", example = "用户信息表")
    @DataColumnName(name = "表注释")
    private String tableComment;
}
