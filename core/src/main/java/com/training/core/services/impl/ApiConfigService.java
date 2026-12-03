package com.training.core.services.impl;

import com.training.core.configurations.ApiConfig;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = ApiConfigService.class)
@Designate(ocd = ApiConfig.class)
public class ApiConfigService {

    private static final Logger LOG = LoggerFactory.getLogger(ApiConfigService.class);

    private volatile ApiConfig config;

    @Activate
    @Modified
    protected void activate(ApiConfig config) {

        this.config = config;

        LOG.info("API Configuration Loaded");
        LOG.info("API URL: {}", config.apiUrl());
        LOG.info("Connection Timeout: {}", config.connectionTimeout());
        LOG.info("API Enabled: {}", config.apiEnabled());
    }

    public ApiConfig getConfig() {
        return config;
    }
}
