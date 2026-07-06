package com.dataphub.sqlstudio.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class SqlExecuteResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private String sqlType;
    private String message;
    private Long affectedRows;
    private Long executeTime;
    private List<String> columns;
    private List<Map<String, Object>> rows;
    private String errorMessage;

}
