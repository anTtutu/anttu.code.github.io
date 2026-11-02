package com.anttu.data.dict.database.handler.impl;

import com.anttu.data.dict.database.connect.ConnectInfoHandler;
import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.constant.DataDictConstant;
import com.anttu.data.dict.database.handler.DataDictHandler;
import com.anttu.data.dict.anno.DataDictType;
import com.anttu.data.dict.database.datasource.DynamicDataSource;
import com.anttu.data.dict.database.dbpool.handler.DBPoolHandler;
import com.anttu.data.dict.mapper.DataDictMapper;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.sql.DataSource;

/**
 * 描述
 *
 * @ClassName：MysqlDataDictHandlerImpl
 * @Description：mysql数据字典处理服务 handler 实现类
 * @author：Anttu
 * @Date：24/11/2022 16:53
 */
@Component
@DataDictType(DataBaseType = DataDictConstant.DataBaseType.MYSQL)
@ConditionalOnProperty(prefix = "data-dict.legacy", name = "enabled", havingValue = "true")
public class MysqlDataDictHandlerImpl implements DataDictHandler {

    @Resource
    private ConnectInfoHandler connectInfoHandler;

    @Resource
    private DBPoolHandler dbPoolHandler;

    @Resource
    private DynamicDataSource dynamicDataSource;

    @Resource
    private DataDictMapper dataDictMapper;

    @Override
    public void queryDataDict(DataBaseInfoVo dataBaseInfoVo) throws Exception {
        // 获取数据库连接信息
        ConnectInfo connectInfo = connectInfoHandler.getConnect(dataBaseInfoVo);
        // 获取数据库连接池对象
        DataSource dataSource = dbPoolHandler.createDataBasePool(connectInfo);


//        jdbcTemplate.queryForList(dataDictMapper.mysqlTableQuery());
        dataDictMapper.mysqlTableQuery();
        dynamicDataSource.createDataSource(dataBaseInfoVo);
    }
}
