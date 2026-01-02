package org.example.mysqlagent.services;

import org.example.mysqlagent.data.DDLSqlData;
import org.example.mysqlagent.data.SelectSqlData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import org.springframework.core.NestedExceptionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Configuration
public class SqlTool {
    private static final Logger logger = LoggerFactory.getLogger(SqlTool.class);

    @Autowired
    private SqlExecuteService sqlExecuteService;

    public record SqlToolRequest(@ToolParam(description = "用户实际需要执行的查询SQL语句") String selectSql) {
    }
    public record DDLSqlToolRequest(@ToolParam(description = "用户实际需要执行的查询SQL语句") String selectSql) {
    }

    /**
     * 通过 @Bean + Function<...> 注册为可被模型调用的函数
     * 并与具体业务实现类进行解耦
     * @return 执行结果
     */
    @Bean
    @Description("根据输入的查询sql语句，查询需要的数据")
    public Function<SqlToolRequest, SelectSqlData> executeSelectSql() {
        return request -> {
            try {
                SelectSqlData selectSqlData = new SelectSqlData();
                selectSqlData.setDataList(sqlExecuteService.selectSqlExecute(request.selectSql));
                return selectSqlData;
            }
            catch (Exception e) {
                logger.warn("Execute sql error: {}", NestedExceptionUtils.getMostSpecificCause(e).getMessage());
                SelectSqlData selectSqlData = new SelectSqlData();
                selectSqlData.setErrorMsg("Execute sql error: %s".formatted(NestedExceptionUtils.getMostSpecificCause(e).getMessage()));
                return selectSqlData;
            }
        };
    }

    /**
     * 通过 @Bean + Function<...> 注册为可被模型调用的函数
     * 并与具体业务实现类进行解耦
     * @return 执行结果
     */
    @Bean
    @Description("根据输入的修改数据类型的sql语句，操作数据")
    public Function<DDLSqlToolRequest, DDLSqlData> executeDDLSql() {
        return request -> {
            try {
                DDLSqlData ddlSqlData = new DDLSqlData();
                ddlSqlData.setAffectRows(sqlExecuteService.ddlSqlExecute(request.selectSql));
                return ddlSqlData;
            }
            catch (Exception e) {
                logger.warn("Execute ddl sql error: {}", NestedExceptionUtils.getMostSpecificCause(e).getMessage());
                DDLSqlData ddlSqlData = new DDLSqlData();
                ddlSqlData.setErrorMsg("Execute ddl sql error: %s".formatted(NestedExceptionUtils.getMostSpecificCause(e).getMessage()));
                return ddlSqlData;
            }
        };
    }
}
