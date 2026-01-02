package org.example.mysqlagent.services;

import org.example.mysqlagent.data.DbType;
import org.example.mysqlagent.utils.DynamicDbConnector;
import org.example.mysqlagent.utils.DynamicSqlExecutor;
import org.springframework.data.jdbc.support.JdbcUtil;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Properties;


@Service
public class SqlExecuteService {

    public List<Map<String, Object>> selectSqlExecute(String sql) throws IOException, SQLException, ClassNotFoundException {
        Properties props = new Properties();
        props.load(JdbcUtil.class.getClassLoader().getResourceAsStream("db.properties"));
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        String host = props.getProperty("db.host");
        int port = Integer.parseInt(props.getProperty("db.port"));
        String database = props.getProperty("db.database");
        Connection connection = DynamicDbConnector.getConnection(DbType.MYSQL, host, port, database, username, password);
        DynamicSqlExecutor.SqlResult sqlResult = DynamicSqlExecutor.executeSql(connection, sql);
        System.out.println(sqlResult.getRows());
        return sqlResult.getRows();
    }


    public int ddlSqlExecute(String sql) throws IOException, SQLException, ClassNotFoundException {
        Properties props = new Properties();
        props.load(JdbcUtil.class.getClassLoader().getResourceAsStream("db.properties"));
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");
        String host = props.getProperty("db.host");
        int port = Integer.parseInt(props.getProperty("db.port"));
        String database = props.getProperty("db.database");
        Connection connection = DynamicDbConnector.getConnection(DbType.MYSQL, host, port, database, username, password);
        DynamicSqlExecutor.SqlResult sqlResult = DynamicSqlExecutor.executeSql(connection, sql);
        System.out.println(sqlResult.getRows());
        return sqlResult.getAffectedRows();
    }

}
