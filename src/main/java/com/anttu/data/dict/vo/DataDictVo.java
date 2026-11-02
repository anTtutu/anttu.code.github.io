package com.anttu.data.dict.vo;

import com.anttu.data.dict.anno.DataColumnName;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 描述
 *
 * @ClassName：DataDictVo
 * @Description：数据字典对象 vo
 * @author：Anttu
 * @Date：24/11/2022 17:17
 */
@Data
public class DataDictVo {
    /** 数据库名称 **/
    @DataColumnName(name = "数据库名称")
    private String databaseName;

    /** 表名称 **/
    @DataColumnName(name = "表名称")
    private String tableName;

    /** 表注释 **/
    @DataColumnName(name = "表注释")
    private String tableComment;

    /** 表字段信息 **/
    @DataColumnName(name = "字段数据字典")
    private List<ColumnVo> columnVoList;
}
