package com.anttu.data.dict.constant;

/**
 * 描述
 *
 * @ClassName：DataColumnNameConstant
 * @Description：数据字典字段名称，区分中英文
 * @author：Anttu
 * @Date：24/11/2022 19:54
 */
public interface DataColumnNameConstant {
    /**
     * 中文表头名称
     */
    interface ZH_CN {

    }

    /**
     * 英文表头名称
     */
    interface EN {
        String TABLE_NAME = "TABLE_NAME";
        String COLUMN_NAME = "COLUMN_NAME";
        String COLUMN_COMMENT = "COLUMN_COMMENT";
        String COLUMN_TYPE = "COLUMN_TYPE";
        String DATA_TYPE = "DATA_TYPE";
        String DATA_LENGTH = "DATA_LENGTH";
        String NUMERIC_PRECISION = "NUMERIC_PRECISION";
        String NUMERIC_SCALE = "NUMERIC_SCALE";
        String NULLABLE = "NULLABLE";
        String COLUMN_DEFAULT = "COLUMN_DEFAULT";
        String EXTRA_INFO = "EXTRA_INFO";
        String COLUMN_KEY = "COLUMN_KEY";
        String AUTO_INCREMENT = "AUTO_INCREMENT";
        String PRIMARY_KEY = "PRIMARY_KEY";
    }
}
