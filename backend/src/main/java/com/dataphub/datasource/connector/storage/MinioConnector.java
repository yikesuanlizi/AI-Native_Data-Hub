package com.dataphub.datasource.connector.storage;

import org.springframework.stereotype.Component;

/**
 * MinIO Connector（S3 兼容协议）
 *
 * @author DataHub
 */
@Component
public class MinioConnector extends AbstractStorageConnector {

    @Override
    public String getSourceType() {
        return "minio";
    }

    @Override
    protected int getDefaultPort() {
        return 9000;
    }
}
