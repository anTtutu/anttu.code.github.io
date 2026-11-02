package com.anttu.data.dict.database.dbpool.handler.impl;

import com.alibaba.druid.pool.DruidDataSource;
import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.database.dbpool.handler.DBPoolHandler;
import com.anttu.data.dict.anno.DBPoolType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Optional;

/**
 * 描述
 *
 * @ClassName：DruidHandlerImpl
 * @Description：druid连接池服务处理handler 实现类
 * @author：Anttu
 * @Date：24/11/2022 17:58
 */
@Component
@DBPoolType(DBPoolType = DataDictConstant.DataBasePoolType.DRUID)
public class DruidHandlerImpl implements DBPoolHandler {

    @Value("${database.jdbc.mysql}")
    String mysqlJdbc;
    @Value("${database.driver.mysql}")
    String mysqlDriver;

    @Value("${database.jdbc.oracle}")
    String oracleJdbc;
    @Value("${database.driver.oracle}")
    String oracleDriver;

    @Value("${database.jdbc.sqlServer}")
    String sqlServerJdbc;
    @Value("${database.driver.sqlServer}")
    String sqlServerDriver;

    @Value("${database.jdbc.postgresql}")
    String postgresqlJdbc;
    @Value("${database.driver.postgresql}")
    String postgresqlDriver;

    @Value("${database.jdbc.clickhouse}")
    String clickhouseJdbc;
    @Value("${database.driver.clickhouse}")
    String clickhouseDriver;

    @Value("${database.jdbc.sqlite}")
    String sqliteJdbc;
    @Value("${database.driver.sqlite}")
    String sqliteDriver;

    @Override
    public DataSource createDataBasePool(ConnectInfo connectInfo) throws Exception {
        if (!Optional.ofNullable(connectInfo).isPresent()) {
            throw new Exception("connect info is null.");
        }

        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName(connectInfo.getDriver());
        dataSource.setUrl(connectInfo.getUrl());
        dataSource.setUsername(connectInfo.getUserName());
        dataSource.setPassword(connectInfo.getPassword());
        dataSource.setInitialSize(20);
        dataSource.setMinIdle(10);
        dataSource.setMaxWait(60 * 1000);
        dataSource.setMaxActive(20);
        dataSource.setTestWhileIdle(true);
        //dataSource.setValidationQuery("SELECT 'x'");
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        dataSource.setMaxPoolPreparedStatementPerConnectionSize(10);

        return dataSource;
    }

    @Override
    public void closeDataBasePool(DataSource dataSource) {
        DruidDataSource druidDataSource = (DruidDataSource)dataSource;
        if (druidDataSource != null && !druidDataSource.isClosed()) {
            druidDataSource.close();
        }
    }
}
