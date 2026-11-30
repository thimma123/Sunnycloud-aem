package com.training.core.models;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(adaptables = Resource.class,defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class CarouselModel {
    private static final Logger logger = LoggerFactory.getLogger(CarouselModel.class);

    @Self
    private Resource resource;

    @ValueMapValue(name = "images")
    private String[] images;

    private List<String> carouselImages;

    @PostConstruct
    protected void init() {
        logger.info("Initializing CarouselModel");
        carouselImages = new ArrayList<>();
        if (images != null && images.length > 0) {
            for (String image : images) {
                if (image != null && !image.isEmpty()) {
                    carouselImages.add(image);
                }
            }
            logger.info("Total carousel images: {}",
                    carouselImages.size());

        } else {
            logger.warn("No carousel images found");
        }
    }

    public List<String> getCarouselImages() {
        return carouselImages;
    }
}
