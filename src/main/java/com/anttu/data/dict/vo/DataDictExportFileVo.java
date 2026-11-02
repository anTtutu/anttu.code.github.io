package com.anttu.data.dict.vo;

import lombok.Data;

/**
 * 数据字典导出文件对象
 */
@Data
public class DataDictExportFileVo {
    /**
     * 文件名
     */
    private String fileName;

    /**
     * Content-Type
     */
    private String contentType;

    /**
     * 文件内容
     */
    private byte[] content;
}
