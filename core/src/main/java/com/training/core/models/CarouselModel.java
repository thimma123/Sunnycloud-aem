package com.training.core.models;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CarouselModel {

    private static final Logger LOG =
            LoggerFactory.getLogger(CarouselModel.class);

    @Self
    private Resource resource;

    private List<String> slides;

    @PostConstruct
    protected void init() {

        slides = new ArrayList<>();

        ResourceResolver resolver = resource.getResourceResolver();

        String multifieldPath =
                "/conf/sunnycloud/settings/wcm/templates/page-content/structure/jcr:content/root/slingcarousel/multiButtons";

        Resource multifieldResource =
                resolver.getResource(multifieldPath);

        if (multifieldResource == null) {
            LOG.error("Carousel multifield resource not found");
            return;
        }

        for (Resource item : multifieldResource.getChildren()) {

            ValueMap properties = item.getValueMap();

            String imagePath =
                    properties.get("imagePath", String.class);

            if (imagePath != null && !imagePath.isEmpty()) {
                slides.add(imagePath);
            }
        }

        LOG.info("Total carousel images: {}", slides.size());
    }

    public List<String> getSlides() {
        return slides;
    }
}
