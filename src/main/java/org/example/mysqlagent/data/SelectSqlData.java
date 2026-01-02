package org.example.mysqlagent.data;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class SelectSqlData {
    public List<Map<String, Object>> dataList;

    public String errorMsg;
}
