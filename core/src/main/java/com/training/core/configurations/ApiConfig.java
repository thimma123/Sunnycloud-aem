package com.training.core.configurations;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "Practice - API Configuration",
        description = "External API configuration"
)
public @interface ApiConfig {

    @AttributeDefinition(
            name = "API URL",
            description = "External product API URL"
    )
    String apiUrl() default "https://dummyjson.com/products/1";

    @AttributeDefinition(
            name = "Connection Timeout",
            description = "API connection timeout in milliseconds"
    )
    int connectionTimeout() default 5000;

    @AttributeDefinition(
            name = "API Enabled",
            description = "Enable or disable external API integration"
    )
    boolean apiEnabled() default true;
}
