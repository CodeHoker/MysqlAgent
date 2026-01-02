package org.example.mysqlagent.utils;

import org.example.mysqlagent.data.DbType;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DynamicDbConnector {

    public static Connection getConnection(DbType dbType, String host, int port,
                                           String database, String username, String password)
            throws SQLException, ClassNotFoundException {
        String url = buildJdbcUrl(dbType, host, port, database);
        String driverClass = getDriverClass(dbType);
        Class.forName(driverClass);

        return DriverManager.getConnection(url, username, password);
    }

    private static String buildJdbcUrl(DbType dbType, String host, int port, String database) {
        return switch (dbType) {
            case MYSQL ->
                    String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                            host, port, database);
            case POSTGRESQL -> String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
            case ORACLE ->
                // Oracle 通常用 SID 或 Service Name；这里简化为 SID
                    String.format("jdbc:oracle:thin:@%s:%d:%s", host, port, database);
            case SQLSERVER -> String.format("jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=false",
                    host, port, database);
            default -> throw new IllegalArgumentException("不支持的数据库类型: " + dbType);
        };
    }

    private static String getDriverClass(DbType dbType) {
        return switch (dbType) {
            case MYSQL -> "com.mysql.cj.jdbc.Driver";
            case POSTGRESQL -> "org.postgresql.Driver";
            case ORACLE -> "oracle.jdbc.OracleDriver";
            case SQLSERVER -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            default -> throw new IllegalArgumentException("未知数据库类型: " + dbType);
        };
    }
}