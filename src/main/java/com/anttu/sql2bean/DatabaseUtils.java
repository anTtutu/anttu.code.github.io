package com.anttu.sql2bean;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库工具类
 *
 * @Description：
 * @author：Anttu
 * @Date：23/1/2026 13:52
 */
public class DatabaseUtils {
    private String dbType;
    private String url;
    private String username;
    private String password;

    public DatabaseUtils(String dbType, String url, String username, String password) {
        this.dbType = dbType;
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public List<String> getCreateTableStatements() throws SQLException {
        List<String> createTableStatements = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SHOW TABLES")) {

            while (resultSet.next()) {
                String tableName = resultSet.getString(1);
                createTableStatements.add(getCreateTableStatement(connection, tableName));
            }
        }
        return createTableStatements;
    }

    private String getCreateTableStatement(Connection connection, String tableName) throws SQLException {
        String createTableStatement = "";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SHOW CREATE TABLE " + tableName)) {
            if (resultSet.next()) {
                createTableStatement = resultSet.getString(1); // 取出建表语句
            }
        }
        return createTableStatement;
    }
}
