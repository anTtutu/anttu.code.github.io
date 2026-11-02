package com.anttu.data.dict.database.dbpool.handler;

import com.anttu.data.dict.database.connect.domain.ConnectInfo;

import javax.sql.DataSource;

/**
 * 描述
 *
 * @ClassName：DBPoolHandler
 * @Description：dbpool 连接池 handler
 * @author：Anttu
 * @Date：24/11/2022 17:57
 */
public interface DBPoolHandler {
    /**
     * 创建连接池
     */
    DataSource createDataBasePool(ConnectInfo connectInfo) throws Exception;

    /**
     * 关闭连接池
     */
    void closeDataBasePool(DataSource dataSource);
}
