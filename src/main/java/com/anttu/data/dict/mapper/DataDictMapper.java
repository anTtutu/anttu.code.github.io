package com.anttu.data.dict.mapper;

import com.anttu.data.dict.vo.ColumnVo;
import com.anttu.data.dict.vo.TableVo;

import java.util.List;

/**
 * 描述
 *
 * @ClassName：MysqlMapper
 * @Description：mysql数据字典查询
 * @author：Anttu
 * @Date：24/11/2022 15:27
 */
public interface DataDictMapper {
    /**
     * 查询 mysql 表字典
     */
    List<TableVo> mysqlTableQuery();

    /**
     * 查询 mysql 字段字典
     */
    List<ColumnVo> mysqlColumnQuery();
}
