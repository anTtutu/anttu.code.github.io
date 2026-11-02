package com.anttu.data.dict.entity;

import lombok.Data;

/**
 * 描述
 *
 * @ClassName：ColumnEntity
 * @Description：字段字典实体
 * @author：Anttu
 * @Date：24/11/2022 15:44
 */
@Data
public class ColumnEntity {
    /** 表名 **/
    private String tableName;
    /** 字段名 **/
    private String columnName;
    /** 字段注释 **/
    private String columnComment;
    /** 字段类型 **/
    private String columnType;
    /** 字段数据类型 **/
    private String dataType;
    /** 字段数据长度 **/
    private String dataLength;
    /** 数字精度 **/
    private String numericPrecision;
    /** 数字刻度 **/
    private String numericScale;
    /** 字段是否默认为空 **/
    private String nullable;
    /** 字段默认值 **/
    private String columnDefault;
    /**
     * 关于指定列的任何其他可用信息
     *
     * 在这些情况下，该值是非空的：
     * 1、auto_increment用于具有AUTO_INCREMENT属性的列。
     * 2、更新CURRENT_TIMESTAMP用于具有ON UPDATE CURRENT_TIMESTAMP属性的TIMESTAMP或DATETIME列。
     * 3、生成的列的VIRTUAL GENERATED或VIRTUAL STORED
     */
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
    private String columnKey;
}
