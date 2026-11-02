package com.anttu.data.dict.service;

import com.anttu.data.dict.vo.DataBaseInfoVo;
import com.anttu.data.dict.vo.DataDictExportFileVo;
import com.anttu.data.dict.vo.ExportDataVo;

/**
 * 描述
 *
 * @ClassName：DataDictService
 * @Description：数据字典 mvc service
 * @author：Anttu
 * @Date：25/11/2022 17:21
 */
public interface DataDictService {
    /**
     * 查询数据字典（预览）
     */
    ExportDataVo query(DataBaseInfoVo dataBaseInfoVo);

    /**
     * 导出数据字典文件
     */
    DataDictExportFileVo export(DataBaseInfoVo dataBaseInfoVo);

    /**
     * 测试数据库连接
     */
    boolean testConnection(DataBaseInfoVo dataBaseInfoVo);

    /**
     * 获取数据字典前端页面 HTML
     */
    String getHtmlPage();
}
