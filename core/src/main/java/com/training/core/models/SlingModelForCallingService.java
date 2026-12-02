package com.training.core.models;

import com.training.core.services.CallServiceFromService;
import com.training.core.services.SampleService;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Filter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class SlingModelForCallingService {

    private String serviceData;

    @OSGiService(filter = "(component.name=com.training.core.services.impl.SampleServiceImpl)")
    SampleService sampleService;
    @OSGiService
    CallServiceFromService callServiceFromService;
    public String getServiceData() {
        return sampleService.getName().concat(sampleService.getCity());
    }
}
