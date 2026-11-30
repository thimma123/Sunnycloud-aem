package com.training.core.models;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import lombok.Getter;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class CarouselModel {

    private static final Logger LOG = LoggerFactory.getLogger(CarouselModel.class);

    @Self
    private Resource resource;

    @ChildResource(name = "multiButtons")
    private Resource multiButtons;

    @Getter
    private List<String> slides;

    @PostConstruct
    protected void init() {

        slides = new ArrayList<>();
        if (multiButtons == null) {
            LOG.error("Multifield resource not found");
            return;
        }
        for (Resource item : multiButtons.getChildren()) {
            String image = item.getValueMap().get("imagePath", String.class);
            if (image != null && !image.isEmpty()) {
                slides.add(image);
            }
        }
        LOG.info("Total carousel images: {}", slides.size());
    }
}