package com.anttu.data.dict.database.datasource.config;

import com.anttu.data.dict.database.datasource.DynamicDataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 *
 * @ClassName：DataSourceConfig
 * @Description：初始数据源
 * @author：Anttu
 * @Date：25/11/2022 15:10
 */
// 事务管理注解
@Configuration
@EnableTransactionManagement
@ConditionalOnProperty(prefix = "data-dict.legacy", name = "enabled", havingValue = "true")
public class DataSourceConfig {
    /**
     * 注入数据库信息
     */
    @Value("${spring.datasource.dataType}")
    private String dataType;
    @Value("${spring.datasource.driverClassName}")
    private String driverClassName;
    @Value("${spring.datasource.url}")
    private String url;
    @Value("${spring.datasource.username}")
    private String userName;
    @Value("${spring.datasource.password}")
    private String password;

    @Autowired
    private DynamicDataSource dynamicDataSource;

    /**
     * 创建DynamicDataSource的bean，初始数据源是必须的
     */
//    @Bean(name = "dynamicDataSource")
    public DynamicDataSource dataSource() {
        // 配置默认数据源
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setDriverClassName(driverClassName);
        hikariConfig.setJdbcUrl(url);
        hikariConfig.setUsername(userName);
        hikariConfig.setPassword(password);
        hikariConfig.setMaximumPoolSize(20);

        HikariDataSource hikariDataSource = new HikariDataSource(hikariConfig);
        hikariDataSource.setPoolName("default");

        DynamicDataSource dynamicDataSource = new DynamicDataSource();
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put("defaultDataSource", hikariDataSource);
        dynamicDataSource.setTargetDataSources(targetDataSources);
        // 将该数据源设置成默认数据源
        dynamicDataSource.setDefaultTargetDataSource(hikariDataSource);
        return dynamicDataSource;
    }

    /**
     * sqlSessionFactory
     */
    private SqlSessionFactory sqlSessionFactory;

    /**
     * 双验证单例模式
     */
    private static volatile DataSourceConfig dataSourceConfig;

    /**
     * 构造并对sqlSessionFactory进行一次实例化
     * @throws Exception
     */
    public DataSourceConfig() throws Exception {
        System.out.println("DataConfig init");
        setSessionFactory();
    }

    /**
     * 提供双重锁单例,保证sqlSessionFactory只创建一次
     * @return
     * @throws Exception
     */
    public static DataSourceConfig getInstanceSingle() throws Exception {
        if (dataSourceConfig == null) {
            synchronized (DataSourceConfig.class) {
                if (dataSourceConfig == null) {
                    dataSourceConfig = new DataSourceConfig();
                }
            }
        }
        return dataSourceConfig;
    }

    /**
     * 获取sqlSessionFactory的方法
     */
    public SqlSessionFactory getSqlSessionFactory() throws Exception {
        return sqlSessionFactory;
    }

    /**
     * 配置sqlSessionFactory的方法
     * @throws Exception
     */
    public void setSessionFactory() throws Exception {
//        // 创建基础hikari数据源
//        DataSourceBuilder<HikariDataSource> hikariDataSourceBuilder = DataSourceBuilder.create().type(HikariDataSource.class);
//        HikariDataSource hikariDataSource = hikariDataSourceBuilder.driverClassName(driver).url(url).username(username).password(password).build();
//
//        //配置Hikari连接池
//        hikariDataSource.setAutoCommit(true);//update自动提交设置
//        hikariDataSource.setConnectionTestQuery("select 1");//连接查询语句设置
//        hikariDataSource.setConnectionTimeout(3000);//连接超时时间设置
//        hikariDataSource.setIdleTimeout(3000);//连接空闲生命周期设置
//        hikariDataSource.setIsolateInternalQueries(false);//执行查询启动设置
//        hikariDataSource.setMaximumPoolSize(3000);//连接池允许的最大连接数量
//        hikariDataSource.setMaxLifetime(1800000);//检查空余连接优化连接池设置时间,单位毫秒
//        hikariDataSource.setMinimumIdle(10);//连接池保持最小空余连接数量
//        hikariDataSource.setPoolName("hikariPool");//连接池名称

//        dynamicDataSource.
        DataSource dataSource = dynamicDataSource.getResolvedDefaultDataSource();
        // 创建sessionFactory
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);// 注入Hikari数据源
        // 扫描mapper.xml
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath:mapper/**/*Mapper.xml");
        factoryBean.setMapperLocations(resources);
        // 读取config
//        factoryBean.setConfigLocation(new DefaultResourceLoader().getResource("classpath:mybatis-config.xml"));
        sqlSessionFactory = factoryBean.getObject();
        System.out.println("setSessionFactory init");
    }
}
