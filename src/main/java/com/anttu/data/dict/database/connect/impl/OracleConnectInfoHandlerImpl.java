package com.anttu.data.dict.database.connect.impl;

import com.anttu.data.dict.database.connect.ConnectInfoHandler;
import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @ClassName：OracleConnectInfoHandlerImpl
 * @Description：oracle 数据库连接信息服务 handler实现类
 * @author：Anttu
 * @Date：25/11/2022 10:17
 */
@Component
public class OracleConnectInfoHandlerImpl implements ConnectInfoHandler {

    @Value("${database.jdbc.oracle}")
    private String jdbcUrl;
    @Value("${database.driver.oracle}")
    private String driver;

    @Override
    public ConnectInfo getConnect(DataBaseInfoVo dataBaseInfoVo) {
        ConnectInfo connectInfo = new ConnectInfo();
        connectInfo.setDriver(driver);
        connectInfo.setUrl(String.format(jdbcUrl, dataBaseInfoVo.getUrl(), dataBaseInfoVo.getPort(), dataBaseInfoVo.getDatabaseName()));
        connectInfo.setPort(dataBaseInfoVo.getPort());
        connectInfo.setDatabaseName(dataBaseInfoVo.getDatabaseName());
        connectInfo.setUserName(dataBaseInfoVo.getUserName());
        connectInfo.setPassword(dataBaseInfoVo.getPassword());
        return connectInfo;
    }
}
