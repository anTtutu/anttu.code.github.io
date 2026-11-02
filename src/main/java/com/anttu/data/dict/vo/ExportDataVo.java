package com.anttu.data.dict.vo;

import com.anttu.data.dict.anno.DataColumnName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 描述
 *
 * @ClassName：ExportDataVo
 * @Description：数据字典导出 Vo
 * @author：Anttu
 * @Date：24/11/2022 17:22
 */
@Schema(description = "数据字典导出结果")
@Data
public class ExportDataVo {
    @Schema(description = "数据库名称")
    @DataColumnName(name = "数据库名称")
    private String databaseName;

    @Schema(description = "所有表的基础信息列表")
    @DataColumnName(name = "表数据字典")
    private List<TableVo> tableList;

    @Schema(description = "表名到字段列表的映射，key 为表名")
    @DataColumnName(name = "字段数据字典")
    private Map<String, List<ColumnVo>> table2ColumnMap;
}
