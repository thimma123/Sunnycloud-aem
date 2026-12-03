package com.training.core.services.impl;

import com.training.core.configurations.ApiConfig;
import com.training.core.services.ApiConfigService;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = ApiConfigService.class)
@Designate(ocd = ApiConfig.class)
public class ApiConfigServiceImpl implements ApiConfigService {

    private static final Logger LOG = LoggerFactory.getLogger(ApiConfigServiceImpl.class);

    private volatile ApiConfig config;

    @Activate
    @Modified
    protected void activate(ApiConfig config) {
        this.config = config;
        LOG.info("Updated ApiConfig -> apiUrl={}, connectionTimeout={}, apiEnabled={}",
                config.apiUrl(), config.connectionTimeout(), config.apiEnabled());
    }

    @Override
    public ApiConfig getConfig() {
        return config;
    }
}