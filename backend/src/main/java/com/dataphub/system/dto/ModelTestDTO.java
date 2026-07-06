package com.dataphub.system.dto;

import lombok.Data;

@Data
public class ModelTestDTO {
    private String provider;
    private String apiKey;
    private String baseUrl;
    private String modelName;
}
