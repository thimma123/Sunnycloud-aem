package com.training.core.services.impl;

import com.training.core.services.SampleService;
import org.osgi.service.component.annotations.Component;

@Component(service = SampleService.class, immediate = true)
public class SampleServiceImpl implements SampleService{

    @Override
    public String getMessage() {
        return "Hello from Sample Service!";
    }

    @Override
    public String getWelcomeMessage(String name) {
        return "Welcome to AEM, " + name;
    }

}