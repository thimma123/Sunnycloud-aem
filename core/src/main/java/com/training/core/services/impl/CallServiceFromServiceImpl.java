package com.training.core.services.impl;

import com.training.core.services.CallServiceFromService;
import com.training.core.services.SampleService;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(service = CallServiceFromService.class, immediate = true)

public class CallServiceFromServiceImpl implements CallServiceFromService {

    @Reference
    SampleService sampleService;
    @Override
    public String getDataFromService() {
        return  "Data From Sample Service : " + sampleService.getName() +" :::: " + sampleService.getCity();
    }
}
