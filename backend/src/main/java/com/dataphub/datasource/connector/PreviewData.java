package com.dataphub.datasource.connector;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据预览结果
 *
 * @author DataHub
 */
@Data
public class PreviewData {

    private List<String> columns;
    private List<Map<String, Object>> rows;
    private int total;
}
