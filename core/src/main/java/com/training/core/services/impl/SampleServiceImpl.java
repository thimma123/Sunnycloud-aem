package com.training.core.services.impl;

import com.training.core.services.SampleService;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.propertytypes.ServiceRanking;

@Component(service = SampleService.class, immediate = true)
//@ServiceRanking(value = 1000)
public class SampleServiceImpl implements SampleService{

    @Override
    public String getName() {
        return "Hello from Sample Service1";
    }

    @Override
    public String getCity() {
        return "Welcome to Bangalore";
    }

}