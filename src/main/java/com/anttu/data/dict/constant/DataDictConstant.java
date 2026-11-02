package com.anttu.data.dict.constant;

/**
 * 描述
 *
 * @ClassName：DataDictConstant
 * @Description：数据字典常量类
 * @author：Anttu
 * @Date：24/11/2022 16:15
 */
public interface DataDictConstant {
    /**
     * 数据库类型
     */
    interface DataBaseType {
        String MYSQL = "mysql";
        String ORACLE = "oracle";
        String POSTGRESQL = "postgresql";
        String SQLSERVER = "sqlserver";
        String SQLITE = "sqlite";
        String CLICKHOUSE = "clickhouse";
    }

    /**
     * 数据库连接池类型
     */
    interface DataBasePoolType {
        String DRUID = "druid";
        String HIKARICP = "hikaricp";
    }

    /**
     * 导出的文件类型
     */
    interface ExportFileType {
        String WORD = "word";
        String EXCEL = "excel";
        String MARKDOWN = "markdown";
        String HTML = "html";
    }

    /**
     * 数据字典导出的字段
     */
    interface DataDictColumn {
        String[] MYSQL_COLUMN = {"", "", "", ""};
        String[] ORACLE_COLUMN = {"", "", "", ""};
        String[] POSTGRESQL_COLUMN = {"", "", "", ""};
        String[] SQLSERVER_COLUMN = {"", "", "", ""};
        String[] SQLITE_COLUMN = {"", "", "", ""};
        String[] CLICKHOUSE_COLUMN = {"", "", "", ""};
    }
}
