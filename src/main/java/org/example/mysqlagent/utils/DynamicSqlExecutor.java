package org.example.mysqlagent.utils;

import java.sql.*;
import java.util.*;

public class DynamicSqlExecutor {

    /**
     * 执行任意 SQL 并返回结果（通用）
     *
     * @param connection 已建立的数据库连接
     * @param sql 用户输入的 SQL 语句
     * @return SqlResult 包含：是否查询、结果集（List<Map>）、影响行数、错误信息等
     */
    public static SqlResult executeSql(Connection connection, String sql) {
        SqlResult result = new SqlResult();

        try (Statement stmt = connection.createStatement()) {
            boolean hasResultSet = stmt.execute(sql);

            if (hasResultSet) {
                // 是查询语句
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    // 获取所有列名
                    List<String> columns = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        columns.add(metaData.getColumnLabel(i)); // 使用 getColumnLabel 支持别名
                    }

                    // 遍历行
                    List<Map<String, Object>> rows = new ArrayList<>();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>(); // 保持列顺序
                        for (String col : columns) {
                            Object value = rs.getObject(col);
                            row.put(col, value);
                        }
                        rows.add(row);
                    }
                    result.setQuery(true);
                    result.setRows(rows);
                    result.setAffectedRows(-1); // 查询无影响行数
                }
            } else {
                // 是更新/DDL 语句
                int updateCount = stmt.getUpdateCount();
                result.setQuery(false);
                result.setAffectedRows(Math.max(updateCount, 0));
                result.setRows(null);
            }

        } catch (SQLException e) {
            result.setError(e.getMessage());
        }
        return result;
    }

    // 结果封装类
    public static class SqlResult {
        // 是否是查询
        private boolean query;
        // 查询结果（每行是列名->值的Map）
        private List<Map<String, Object>> rows;
        // 影响行数（非查询时有效）
        private int affectedRows;
        // 错误信息
        private String error;            // 错误信息

        // Getters and Setters
        public boolean isQuery() { return query; }
        public void setQuery(boolean query) { this.query = query; }

        public List<Map<String, Object>> getRows() { return rows; }
        public void setRows(List<Map<String, Object>> rows) { this.rows = rows; }

        public int getAffectedRows() { return affectedRows; }
        public void setAffectedRows(int affectedRows) { this.affectedRows = affectedRows; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }

        // 工具方法：打印结果（用于调试）
        public void printResult() {
            if (error != null) {
                System.out.println("错误: " + error);
                return;
            }

            if (query) {
                if (rows == null || rows.isEmpty()) {
                    System.out.println("查询成功，但无数据");
                    return;
                }

                // 打印表头
                System.out.println("查询结果（共 " + rows.size() + " 行）:");
                for (String col : rows.get(0).keySet()) {
                    System.out.printf("%-15s", col);
                }
                System.out.println();

                // 打印每行
                for (Map<String, Object> row : rows) {
                    for (Object value : row.values()) {
                        String str = (value == null) ? "NULL" : value.toString();
                        System.out.printf("%-15s", str.length() > 14 ? str.substring(0, 13) + "…" : str);
                    }
                    System.out.println();
                }
            } else {
                System.out.println("执行成功，影响行数: " + affectedRows);
            }
        }
    }
}