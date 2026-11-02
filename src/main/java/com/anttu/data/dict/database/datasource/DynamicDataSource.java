package com.anttu.data.dict.database.datasource;

import com.anttu.data.dict.database.connect.ConnectInfoHandler;
import com.anttu.data.dict.database.connect.domain.ConnectInfo;
import com.anttu.data.dict.vo.DataBaseInfoVo;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 *
 * @ClassName：DynamicDataSource
 * @Description：mybatis 的动态数据源，为了支持页面传递的连接参数创建 datasource 后执行 mybatis 的 sql
 * @author：Anttu
 * @Date：25/11/2022 15:00
 */
@Component
@ConditionalOnProperty(prefix = "data-dict.legacy", name = "enabled", havingValue = "true")
public class DynamicDataSource extends AbstractRoutingDataSource {

    @Resource
    private ConnectInfoHandler connectInfoHandler;

    @Resource
    private SqlSessionFactory sqlSessionFactory;

    /**
     * 线程本地存储，线程私有区域，当前线程只能操作当前线程的局部变量
     */
    private static final ThreadLocal<String> contextHolder = new ThreadLocal<>();
    /**
     * 存储数据源的集合
      */
    private Map<Object, Object> dynamicTargetDataSources = new HashMap<>();

    @Override
    protected Object determineCurrentLookupKey() {
        if (StringUtils.isEmpty(getDataSource())) {
            return "default";
        }
        return getDataSource();
    }

    /**
     * 设置默认数据源
     */
    @Override
    public void setDefaultTargetDataSource(Object defaultTargetDataSource) {
        super.setDefaultTargetDataSource(defaultTargetDataSource);
    }

    /**
     * 设置数据源
     */
    @Override
    public void setTargetDataSources(Map<Object, Object> targetDataSources) {
        super.setTargetDataSources(targetDataSources);
    }

    /**
     * 切换数据源,更改ThreadLocal中的局部变量
     */
    public static void setDataSource(String dataSource) {
        contextHolder.set(dataSource);
    }

    /**
     * 获取数据源
     */
    public static String getDataSource() {
        return contextHolder.get();
    }

    /**
     * 删除数据源
     */
    public static void removeDataSource() {
        contextHolder.remove();
    }

    public Connection createDataSource(DataBaseInfoVo dataBaseInfoVo) throws SQLException {

        ConnectInfo connectInfo = connectInfoHandler.getConnect(dataBaseInfoVo);

        // 测试连接
//        testConnection(driveName, url, dataSourceVo.getUserName(), dataSourceVo.getPassword());

        // 连接数据库
        HikariConfig hikariConfig = new HikariConfig();
        // 连接池公共参数
        hikariConfig.setAutoCommit(true);//update自动提交设置
        hikariConfig.setConnectionTestQuery("select 1");//连接查询语句设置
        hikariConfig.setConnectionTimeout(3000);//连接超时时间设置
        hikariConfig.setIdleTimeout(3000);//连接空闲生命周期设置
        hikariConfig.setIsolateInternalQueries(false);//执行查询启动设置
        hikariConfig.setMaximumPoolSize(300);//连接池允许的最大连接数量
        hikariConfig.setMaxLifetime(1800000);//检查空余连接优化连接池设置时间,单位毫秒
        hikariConfig.setMinimumIdle(10); //连接池保持最小空余连接数量
        // 数据库连接参数
        hikariConfig.setDriverClassName(connectInfo.getDriver());
        hikariConfig.setJdbcUrl(connectInfo.getUrl());
        hikariConfig.setUsername(connectInfo.getUserName());
        hikariConfig.setPassword(connectInfo.getPassword());
        // 连接池名称,通过 database name 来区分，类型已经无法区分了
        hikariConfig.setPoolName(connectInfo.getDatabaseName());

        HikariDataSource hikariDataSource = new HikariDataSource(hikariConfig);

//        SqlSession sqlSession = sqlSessionFactory.openSession(hikariDataSource);

       return hikariDataSource.getConnection();
    }
}
