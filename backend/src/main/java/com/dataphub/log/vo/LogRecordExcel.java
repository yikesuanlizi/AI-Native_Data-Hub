package com.dataphub.log.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志记录 Excel 导出 VO（Phase 7.5）
 *
 * @author DataHub
 */
@Data
public class LogRecordExcel {

    @ExcelProperty("日志ID")
    @ColumnWidth(20)
    private Long id;

    @ExcelProperty("日志类型")
    @ColumnWidth(12)
    private String logType;

    @ExcelProperty("模块名")
    @ColumnWidth(20)
    private String moduleName;

    @ExcelProperty("操作名")
    @ColumnWidth(28)
    private String actionName;

    @ExcelProperty("用户名")
    @ColumnWidth(16)
    private String username;

    @ExcelProperty("请求方法")
    @ColumnWidth(10)
    private String requestMethod;

    @ExcelProperty("请求URL")
    @ColumnWidth(40)
    private String requestUrl;

    @ExcelProperty("状态码")
    @ColumnWidth(10)
    private Integer responseStatus;

    @ExcelProperty("耗时(ms)")
    @ColumnWidth(12)
    private Long costMs;

    @ExcelProperty("IP地址")
    @ColumnWidth(16)
    private String ip;

    @ExcelProperty("错误信息")
    @ColumnWidth(50)
    private String errorMessage;

    @ExcelProperty("日志时间")
    @ColumnWidth(20)
    private LocalDateTime logTime;

}
