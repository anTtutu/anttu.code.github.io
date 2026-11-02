package com.anttu.data.dict.database.connect.domain;

import lombok.Data;

/**
 * 描述
 *
 * @ClassName：ConnectInfo
 * @Description：数据库连接参数对象
 * @author：Anttu
 * @Date：25/11/2022 10:12
 */
@Data
public class ConnectInfo {
    /** 数据库驱动 driver **/
    private String driver;

    /** 数据库url **/
    private String url;

    /** 数据库port **/
    private String port;

    /** 数据库database name **/
    private String databaseName;

    /** 数据库user name **/
    private String userName;

    /** 数据库password **/
    private String password;
}
