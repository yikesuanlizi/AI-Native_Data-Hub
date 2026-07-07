package com.dataphub.datasource.connector.search;

import org.springframework.stereotype.Component;

/**
 * Elasticsearch Connector
 *
 * @author DataHub
 */
@Component
public class ElasticsearchConnector extends AbstractSearchConnector {

    @Override
    public String getSourceType() {
        return "elasticsearch";
    }

    @Override
    protected int getDefaultPort() {
        return 9200;
    }
}
