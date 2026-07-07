package com.dataphub.datasource.connector.stream;

import org.springframework.stereotype.Component;

/**
 * WebSocket Connector
 *
 * @author DataHub
 */
@Component
public class WebSocketConnector extends AbstractStreamConnector {

    @Override
    public String getSourceType() {
        return "websocket";
    }

    @Override
    protected int getDefaultPort() {
        return 80;
    }
}
