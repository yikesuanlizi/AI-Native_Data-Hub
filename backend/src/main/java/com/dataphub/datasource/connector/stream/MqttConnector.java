package com.dataphub.datasource.connector.stream;

import org.springframework.stereotype.Component;

/**
 * MQTT Connector
 *
 * @author DataHub
 */
@Component
public class MqttConnector extends AbstractStreamConnector {

    @Override
    public String getSourceType() {
        return "mqtt";
    }

    @Override
    protected int getDefaultPort() {
        return 1883;
    }
}
