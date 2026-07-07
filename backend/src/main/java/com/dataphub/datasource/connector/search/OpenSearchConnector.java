package com.dataphub.datasource.connector.search;

import org.springframework.stereotype.Component;

/**
 * OpenSearch Connector（与 Elasticsearch 协议兼容）
 *
 * @author DataHub
 */
@Component
public class OpenSearchConnector extends AbstractSearchConnector {

    @Override
    public String getSourceType() {
        return "opensearch";
    }

    @Override
    protected int getDefaultPort() {
        return 9200;
    }
}
