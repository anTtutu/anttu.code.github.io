package com.anttu.data.dict.database.dbpool.handler.impl;

import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.database.dbpool.handler.DBPoolHandler;
import com.anttu.data.dict.anno.DBPoolType;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Optional;

/**
 * 描述
 *
 * @ClassName：HikariCPHandlerImpl
 * @Description：hikaricp 连接池服务处理 handler 实现类
 * @author：Anttu
 * @Date：24/11/2022 18:01
 */
@Component
@DBPoolType(DBPoolType = DataDictConstant.DataBasePoolType.HIKARICP)
public class HikariCPHandlerImpl implements DBPoolHandler {

    @Override
    public DataSource createDataBasePool(ConnectInfo connectInfo) throws Exception {
        if (!Optional.ofNullable(connectInfo).isPresent()) {
            throw new Exception("connect info is null.");
        }

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setDriverClassName(connectInfo.getDriver());
        hikariConfig.setJdbcUrl(connectInfo.getUrl());
        hikariConfig.setUsername(connectInfo.getUserName());
        hikariConfig.setPassword(connectInfo.getPassword());
        hikariConfig.setMaximumPoolSize(20);
        hikariConfig.setConnectionTimeout(30000);

        HikariDataSource dataSource = new HikariDataSource(hikariConfig);

        return dataSource;
    }

    @Override
    public void closeDataBasePool(DataSource dataSource) {
        HikariDataSource hikariDataSource = (HikariDataSource) dataSource;
        if (hikariDataSource != null && !hikariDataSource.isClosed()) {
            hikariDataSource.close();
        }
    }
}
