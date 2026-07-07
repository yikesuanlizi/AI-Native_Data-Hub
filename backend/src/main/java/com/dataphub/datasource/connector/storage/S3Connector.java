package com.dataphub.datasource.connector.storage;

import org.springframework.stereotype.Component;

/**
 * AWS S3 Connector（S3 协议）
 *
 * @author DataHub
 */
@Component
public class S3Connector extends AbstractStorageConnector {

    @Override
    public String getSourceType() {
        return "s3";
    }

    @Override
    protected int getDefaultPort() {
        return 443;
    }

    @Override
    protected boolean useHttps() {
        return true;
    }
}
