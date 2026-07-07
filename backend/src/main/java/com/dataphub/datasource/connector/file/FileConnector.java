package com.dataphub.datasource.connector.file;

import com.dataphub.datasource.connector.DataSourceCategory;
import org.springframework.stereotype.Component;

/**
 * 文件数据源 Connector
 * <p>
 * 支持 CSV / JSON 等本地文件，文件路径存在 url 或 databaseName 字段。
 *
 * @author DataHub
 */
@Component
public class FileConnector extends AbstractFileSystemConnector {

    @Override
    public String getSourceType() {
        return "file";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.FILE;
    }
}
