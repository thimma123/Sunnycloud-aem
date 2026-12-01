
package com.training.core.models;

import com.training.core.services.SampleService;
import lombok.Getter;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ScratchImageWithTextModel {

    @Getter
    @ValueMapValue(name = "title")
    private String name;

    @Getter
    @ValueMapValue
    private String richtext;

    @Getter
    @ValueMapValue
    private String path;

    @Getter
    @ValueMapValue
    private String toplefttext;

    @Getter
    @ValueMapValue
    private String bottomlefttext;

    @Getter
    @ValueMapValue
    private String centeredtext;

    @Getter
    @ValueMapValue
    private String toprighttext;

    @Getter
    @ValueMapValue
    private String bottomrighttext;

    @OSGiService
    private SampleService sampleService;
}
