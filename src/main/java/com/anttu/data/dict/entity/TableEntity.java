package com.anttu.data.dict.entity;

import lombok.Data;

/**
 * 描述
 *
 * @ClassName：TableEntity
 * @Description：表字典实体
 * @author：Anttu
 * @Date：24/11/2022 15:41
 */
@Data
public class TableEntity {
    /**表名 **/
    private String tableName;
    /** 表名注释 **/
    private String tableComment;
}
