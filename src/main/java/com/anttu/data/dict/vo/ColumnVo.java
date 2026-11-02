package com.anttu.data.dict.vo;

import com.anttu.data.dict.anno.DataColumnName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：ColumnVo
 * @Description：数据字典字段对象 vo
 * @author：Anttu
 * @Date：24/11/2022 17:16
 */
@Schema(description = "数据库字段信息")
@Data
public class ColumnVo {
    @Schema(description = "所属表名", example = "user_info")
    @DataColumnName(name = "表名称")
    private String tableName;

    @Schema(description = "字段名", example = "user_id")
    @DataColumnName(name = "字段名称")
    private String columnName;

    @Schema(description = "字段注释", example = "用户ID")
    @DataColumnName(name = "字段注释")
    private String columnComment;

    @Schema(description = "字段完整类型（含长度精度）", example = "varchar(255)")
    @DataColumnName(name = "字段类型")
    private String columnType;

    @Schema(description = "字段数据类型", example = "varchar")
    @DataColumnName(name = "数据类型")
    private String dataType;

    @Schema(description = "字段最大长度", example = "255")
    @DataColumnName(name = "字段数据长度")
    private String dataLength;

    @Schema(description = "数字精度", example = "10")
    @DataColumnName(name = "字段精度")
    private String numericPrecision;

    @Schema(description = "数字刻度（小数位数）", example = "2")
    @DataColumnName(name = "字段刻度")
    private String numericScale;

    @Schema(description = "是否允许为空")
    @DataColumnName(name = "是否为空")
    private Boolean nullable;

    @Schema(description = "字段默认值", example = "0")
    @DataColumnName(name = "默认值")
    private String columnDefault;

    /**
     * 关于指定列的任何其他可用信息
     *
     * 在这些情况下，该值是非空的：
     * 1、auto_increment用于具有AUTO_INCREMENT属性的列。
     * 2、更新CURRENT_TIMESTAMP用于具有ON UPDATE CURRENT_TIMESTAMP属性的TIMESTAMP或DATETIME列。
     * 3、生成的列的VIRTUAL GENERATED或VIRTUAL STORED
     */
    @Schema(description = "额外信息，如 auto_increment、on update CURRENT_TIMESTAMP 等", example = "auto_increment")
    @DataColumnName(name = "其他可用信息")
    private String extraInfo;

    /**
     * 列是否已编入索引
     *
     * 1、如果COLUMN_KEY为空，则列不会被索引，也不会仅作为多列非唯一索引中的辅助列索引。
     * 2、如果COLUMN_KEY是PRI，则该列是PRIMARY KEY或者是多列PRIMARY KEY中的列之一。
     * 3、如果COLUMN_KEY是UNI，则该列是UNIQUE索引的第一列。 （UNIQUE索引允许多个NULL值，但您可以通过检查Null列来判断该列是否允许NULL。）
     * 4、如果COLUMN_KEY是MUL，则该列是非唯一索引的第一列，其中在列中允许多次出现给定值。
     *
     * 5、如果多个COLUMN_KEY值应用于表的给定列，则COLUMN_KEY按PRI，UNI，MUL的顺序显示具有最高优先级的值。
     * 6、如果UNIQUE索引不包含NULL值并且表中没有PRIMARY KEY，则它可以显示为PRI。 如果多个列形成复合UNIQUE索引，则UNIQUE索引可以显示为MUL; 虽然列的组合是唯一的，但每列还是会有重复值出现。
     */
    @Schema(description = "索引类型：空=无索引，PRI=主键，UNI=唯一索引，MUL=普通索引", allowableValues = {"", "PRI", "UNI", "MUL"})
    @DataColumnName(name = "是否索引(索引类型)")
    private String columnKey;

    @Schema(description = "是否自增")
    @DataColumnName(name = "是否自增")
    public Boolean autoIncrement;

    @Schema(description = "是否主键")
    @DataColumnName(name = "是否主键")
    public Boolean primaryKey;
}
