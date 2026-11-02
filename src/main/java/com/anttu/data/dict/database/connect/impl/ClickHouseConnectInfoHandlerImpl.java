package com.anttu.data.dict.database.connect.impl;

import com.anttu.data.dict.anno.ConnectInfoType;
import com.anttu.data.dict.database.connect.ConnectInfoHandler;
import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @ClassName：ClickHouseConnectInfoHandlerImpl
 * @Description：clickhouse 数据库连接信息服务handler 实现类
 * @author：Anttu
 * @Date：25/11/2022 11:38
 */
@Component
@ConnectInfoType(DataBaseType = DataDictConstant.DataBaseType.CLICKHOUSE)
public class ClickHouseConnectInfoHandlerImpl implements ConnectInfoHandler {

    @Value("${database.jdbc.clickhouse}")
    private String jdbcUrl;
    @Value("${database.driver.clickhouse}")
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
